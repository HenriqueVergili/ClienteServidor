public class PedidoDeJogada extends Comunicado
{
    private int linha;
    private int coluna;
    
    public PedidoDeJogada (int linha, int coluna)
    {
        this.linha  = linha;
        this.coluna = coluna;
    }
    
    public int getLinha ()
    {
        return this.linha;
    }
    
    public int getColuna ()
    {
        return this.coluna;
    }
    
    public String toString ()
    {
        return ("Jogada: [" + this.linha + "," + this.coluna + "]");
    }
}
