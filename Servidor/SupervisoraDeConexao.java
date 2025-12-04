import java.io.*;
import java.net.*;
import java.util.*;

public class SupervisoraDeConexao extends Thread
{
    private char[][]            tabuleiro = new char[3][3];
    private char                jogadorServidor = 'O';
    private char                jogadorCliente = 'X';
    private String              status = "JOGANDO";
    private Parceiro            usuario;
    private Socket              conexao;
    private ArrayList<Parceiro> usuarios;

    public SupervisoraDeConexao
    (Socket conexao, ArrayList<Parceiro> usuarios)
    throws Exception
    {
        if (conexao==null)
            throw new Exception ("Conexao ausente");

        if (usuarios==null)
            throw new Exception ("Usuarios ausentes");

        this.conexao  = conexao;
        this.usuarios = usuarios;
        
        // Inicializa o tabuleiro com espaços vazios
        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                this.tabuleiro[i][j] = ' ';
            }
        }
    }

    public void run ()
    {

        ObjectOutputStream transmissor;
        try
        {
            transmissor =
            new ObjectOutputStream(
            this.conexao.getOutputStream());
        }
        catch (Exception erro)
        {
            return;
        }
        
        ObjectInputStream receptor=null;
        try
        {
            receptor=
            new ObjectInputStream(
            this.conexao.getInputStream());
        }
        catch (Exception err0)
        {
            try
            {
                transmissor.close();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread
            
            return;
        }

        try
        {
            this.usuario =
            new Parceiro (this.conexao,
                          receptor,
                          transmissor);
        }
        catch (Exception erro)
        {} // sei que passei os parametros corretos

        try
        {
            synchronized (this.usuarios)
            {
                this.usuarios.add (this.usuario);
            }


            for(;;)
            {
                Comunicado comunicado = this.usuario.envie ();

                if (comunicado==null)
                    return;
                else if (comunicado instanceof PedidoDeJogada)
                {
                    PedidoDeJogada pedidoDeJogada = (PedidoDeJogada) comunicado;
                    int linha = pedidoDeJogada.getLinha();
                    int coluna = pedidoDeJogada.getColuna();
                    
                    // Valida e executa a jogada do cliente
                    // ... (dentro do run da SupervisoraDeConexao) ...

                    // Valida e executa a jogada do cliente ('X')
                    if (linha >= 0 && linha < 3 && coluna >= 0 && coluna < 3 && this.tabuleiro[linha][coluna] == ' ') 
                    {
                        this.tabuleiro[linha][coluna] = this.jogadorCliente;
                        
                        // Verifica se o CLIENTE venceu
                        if (verificarVitoria(this.jogadorCliente)) {
                            this.status = "VOCE_VENCEU"; // Mudamos para ficar claro
                        } else if (verificarEmpate()) {
                            this.status = "EMPATE";
                        } else {
                            // Servidor faz sua jogada ('O')
                            fazerJogadaServidor();
                            
                            // Verifica se o SERVIDOR venceu
                            if (verificarVitoria(this.jogadorServidor)) {
                                this.status = "VOCE_PERDEU"; // Mudamos para ficar claro
                            } else if (verificarEmpate()) {
                                this.status = "EMPATE";
                            }
                        }
                    }
                    // Se a jogada for inválida, o status continua o mesmo
                }
                else if (comunicado instanceof PedidoDeResultado)
                {
                    // CRIAR UMA CÓPIA DA MATRIZ PARA OBLITERAR O CACHE DO JAVA
                    char[][] copiaDoTabuleiro = new char[3][3];
                    for(int i=0; i<3; i++) {
                        for(int j=0; j<3; j++) {
                            copiaDoTabuleiro[i][j] = this.tabuleiro[i][j];
                        }
                    }
                    
                    // Envia a cópia, que é um objeto novo
                    this.usuario.receba(new SituacaoDoJogo(copiaDoTabuleiro, this.status));
                }
                else if (comunicado instanceof PedidoParaSair)
                {
                    synchronized (this.usuarios)
                    {
                        this.usuarios.remove (this.usuario);
                    }
                    this.usuario.adeus();
                }
            }
        }
        catch (Exception erro)
        {
            try
            {
                transmissor.close ();
                receptor   .close ();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread

            return;
        }
    }

    private boolean verificarVitoria(char jogador)
    {
        // Verifica linhas
        for(int i = 0; i < 3; i++){
            if(this.tabuleiro[i][0] == jogador && 
               this.tabuleiro[i][1] == jogador && 
               this.tabuleiro[i][2] == jogador){
                return true;
            }
        }
        
        // Verifica colunas
        for(int j = 0; j < 3; j++){
            if(this.tabuleiro[0][j] == jogador && 
               this.tabuleiro[1][j] == jogador && 
               this.tabuleiro[2][j] == jogador){
                return true;
            }
        }
        
        // Verifica diagonal principal
        if(this.tabuleiro[0][0] == jogador && 
           this.tabuleiro[1][1] == jogador && 
           this.tabuleiro[2][2] == jogador){
            return true;
        }
        
        // Verifica diagonal secundária
        if(this.tabuleiro[0][2] == jogador && 
           this.tabuleiro[1][1] == jogador && 
           this.tabuleiro[2][0] == jogador){
            return true;
        }
        
        return false;
    }

    private boolean verificarEmpate()
    {
        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                if(this.tabuleiro[i][j] == ' '){
                    return false; // Ainda há espaço vazio
                }
            }
        }
        return true; // Tabuleiro cheio
    }

    private void fazerJogadaServidor()
    {
        // --- 1. TENTATIVA DE BLOQUEIO (Prioridade Máxima) ---
        
        // Verifica todas as linhas
        for (int i = 0; i < 3; i++) {
            if (tentarBloquear(i, 0, i, 1, i, 2)) return;
        }
        
        // Verifica todas as colunas
        for (int j = 0; j < 3; j++) {
            if (tentarBloquear(0, j, 1, j, 2, j)) return;
        }
        
        // Verifica as diagonais
        if (tentarBloquear(0, 0, 1, 1, 2, 2)) return; // Principal
        if (tentarBloquear(0, 2, 1, 1, 2, 0)) return; // Secundária

        // --- 2. JOGADA ALEATÓRIA (Se não precisou bloquear) ---
        // (Só roda se o código não retornou no return acima)

        ArrayList<int[]> opcoes = new ArrayList<>();

        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                if(this.tabuleiro[i][j] == ' '){
                    opcoes.add(new int[]{i, j});
                }
            }
        }

        if (opcoes.isEmpty()) return;

        Random sorteio = new Random();
        int indiceSorteado = sorteio.nextInt(opcoes.size());

        int[] jogadaEscolhida = opcoes.get(indiceSorteado);
        this.tabuleiro[jogadaEscolhida[0]][jogadaEscolhida[1]] = this.jogadorServidor;
    }

    // Método auxiliar que verifica se precisa bloquear 3 posições específicas
    private boolean tentarBloquear(int l1, int c1, int l2, int c2, int l3, int c3) 
    {
        int countCliente = 0;
        int countVazio = 0;

        // Checa posição 1
        if (this.tabuleiro[l1][c1] == this.jogadorCliente) countCliente++;
        else if (this.tabuleiro[l1][c1] == ' ') countVazio++;

        // Checa posição 2
        if (this.tabuleiro[l2][c2] == this.jogadorCliente) countCliente++;
        else if (this.tabuleiro[l2][c2] == ' ') countVazio++;

        // Checa posição 3
        if (this.tabuleiro[l3][c3] == this.jogadorCliente) countCliente++;
        else if (this.tabuleiro[l3][c3] == ' ') countVazio++;

        // REGRA DO BLOQUEIO: Se o inimigo tem 2 e tem 1 vazio
        if (countCliente == 2 && countVazio == 1) 
        {
            // Descobre qual é a vazia e joga lá
            if (this.tabuleiro[l1][c1] == ' ') this.tabuleiro[l1][c1] = this.jogadorServidor;
            else if (this.tabuleiro[l2][c2] == ' ') this.tabuleiro[l2][c2] = this.jogadorServidor;
            else if (this.tabuleiro[l3][c3] == ' ') this.tabuleiro[l3][c3] = this.jogadorServidor;
            
            return true; // Avisa que bloqueou com sucesso
        }
        
        return false; // Não precisou bloquear
    }
}
