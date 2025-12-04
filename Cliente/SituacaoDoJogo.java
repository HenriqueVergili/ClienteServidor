public class SituacaoDoJogo extends Comunicado
{
    private char[][] tabuleiro;
    private String status; 

    public SituacaoDoJogo (char[][] tabuleiro, String status)
    {
        this.tabuleiro = tabuleiro;
        this.status = status;
    }

    public char[][] getTabuleiro ()
    {
        return this.tabuleiro;
    }

    public String getStatus() 
    {
        return this.status;
    }
}