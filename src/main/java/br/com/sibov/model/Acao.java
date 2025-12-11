package br.com.sibov.model;

public class Acao extends Ativo{
    private String empresa;

    public Acao(int id, String ticker, String setor, String observacoes, double precoAtual, double crescimentoPercentual, String empresa) {
        super(id, ticker, setor, precoAtual, crescimentoPercentual, TipoAtivo.ACAO);
        this.empresa = empresa;
    }

    public Acao() {
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
}
