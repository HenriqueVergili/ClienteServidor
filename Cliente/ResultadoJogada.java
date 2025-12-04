public class ResultadoJogada extends Comunicado
{
    private boolean aceita;
    private String mensagem;

    public ResultadoJogada(boolean aceita, String mensagem)
    {
        this.aceita = aceita;
        this.mensagem = mensagem;
    }

    public boolean isAceita()
    {
        return this.aceita;
    }

    public String getMensagem()
    {
        return this.mensagem;
    }
}
