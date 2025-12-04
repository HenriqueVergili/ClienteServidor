import java.net.*;
import java.io.*;

public class Cliente
{
	public static final String HOST_PADRAO  = "localhost";
	public static final int    PORTA_PADRAO = 3000;

	public static void main (String[] args)
	{
        // --- INÍCIO DA CONFIGURAÇÃO DE CONEXÃO (IGUAL AO ORIGINAL) ---
        if (args.length>2)
        {
            System.err.println ("Uso esperado: java Cliente [HOST [PORTA]]\n");
            return;
        }

        Socket conexao=null;
        try
        {
            String host = Cliente.HOST_PADRAO;
            int    porta= Cliente.PORTA_PADRAO;

            if (args.length>0)
                host = args[0];

            if (args.length==2)
                porta = Integer.parseInt(args[1]);

            conexao = new Socket (host, porta);
        }
        catch (Exception erro)
        {
            System.err.println ("Indique o servidor e a porta corretos!\n");
            return;
        }

        ObjectOutputStream transmissor=null;
        try
        {
            transmissor =
            new ObjectOutputStream(
            conexao.getOutputStream());
        }
        catch (Exception erro)
        {
            System.err.println ("Indique o servidor e a porta corretos!\n");
            return;
        }

        ObjectInputStream receptor=null;
        try
        {
            receptor =
            new ObjectInputStream(
            conexao.getInputStream());
        }
        catch (Exception erro)
        {
            System.err.println ("Indique o servidor e a porta corretos!\n");
            return;
        }

        Parceiro servidor=null;
        try
        {
            servidor =
            new Parceiro (conexao, receptor, transmissor);
        }
        catch (Exception erro)
        {
            System.err.println ("Indique o servidor e a porta corretos!\n");
            return;
        }

        TratadoraDeComunicadoDeDesligamento tratadoraDeComunicadoDeDesligamento = null;
        try
        {
			tratadoraDeComunicadoDeDesligamento = new TratadoraDeComunicadoDeDesligamento (servidor);
		}
		catch (Exception erro)
		{} 
		
        tratadoraDeComunicadoDeDesligamento.start();
        // --- FIM DA CONFIGURAÇÃO DE CONEXÃO ---

        // --- INÍCIO DA LÓGICA DO JOGO DA VELHA ---
        
        boolean jogando = true;
        
        // Loop principal do jogo
        while (jogando)
        {
            try 
            {
                // 1. Pede ao servidor o estado atual do tabuleiro
                // Estamos reusando a classe PedidoDeResultado como um "Pedido de Status"
                servidor.receba(new PedidoDeResultado()); 
                
                // 2. Espera a resposta (que deve ser uma SituacaoDoJogo)
                Comunicado comunicado = null;
                do {
                    comunicado = (Comunicado) servidor.espie();
                } while (!(comunicado instanceof SituacaoDoJogo));
                
                SituacaoDoJogo situacao = (SituacaoDoJogo) servidor.envie();

                // 3. Desenha o tabuleiro na tela
                char[][] tab = situacao.getTabuleiro();
                String status = situacao.getStatus(); // Ex: "JOGANDO", "VITORIA_X", "EMPATE"

                System.out.println("\n--- JOGO DA VELHA ---");
                System.out.println("  0   1   2");
                for(int i=0; i<3; i++){
                    System.out.printf("%d %c | %c | %c \n", i, tab[i][0], tab[i][1], tab[i][2]);
                    if(i<2) System.out.println(" ---+---+---");
                }
                System.out.println("Status: " + status);

                // 4. Verifica se o jogo acabou
                if (!status.equals("JOGANDO")) {
                    System.out.println("\nFIM DE JOGO! O resultado foi: " + status);
                    jogando = false;
                    break; // Sai do loop while
                }

                // 5. Se o jogo continua, pede a jogada do usuário
                System.out.println("\nSua vez de jogar!");
                int linha = -1;
                int coluna = -1;

                // Validação simples de entrada local
                while(true) {
                    try {
                        System.out.print("Digite a LINHA (0-2): ");
                        linha = Teclado.getUmInt();
                        System.out.print("Digite a COLUNA (0-2): ");
                        coluna = Teclado.getUmInt();
                        
                        // 1. Verifica se os números são 0, 1 ou 2
                        if(linha < 0 || linha > 2 || coluna < 0 || coluna > 2) {
                            System.err.println("Erro: Use apenas numeros entre 0 e 2.");
                            continue; // Volta para o começo do while
                        }

                        // 2. Verifica se a posição já está ocupada
                        // (tab é a variável char[][] que recebemos do servidor logo acima)
                        if(tab[linha][coluna] != ' ') {
                            System.err.println("Erro: Essa posicao ja esta ocupada! Escolha outra.");
                            continue; // Volta para o começo do while
                        }

                        // Se passou por tudo, sai do loop e envia
                        break; 

                    } catch (Exception e) {
                        System.err.println("Erro: Digite apenas numeros inteiros.");
                    }
                }

                // 6. Envia a jogada para o servidor
                servidor.receba(new PedidoDeJogada(linha, coluna));
                
                // Pequena pausa para dar tempo do servidor processar (opcional, mas ajuda na UX do console)
                Thread.sleep(200);

            }
            catch (Exception erro)
            {
                System.err.println("Erro durante o jogo: " + erro.getMessage());
                System.err.println("Tente novamente ou reinicie o cliente.");
                // Em caso de erro grave de conexão, pode ser necessário sair
                try { Thread.sleep(1000); } catch(Exception e){}
            }
        }

        // --- ENCERRAMENTO ---
		try
		{
			servidor.receba (new PedidoParaSair ());
		}
		catch (Exception erro)
		{}
		
		System.out.println ("Obrigado por jogar!");
		System.exit(0);
	}
}