package br.com.sibov.model;

public class FII extends Ativo {
    private String tipoFundo;

    public FII(int id, String ticker, String setor, String observacoes, double precoAtual, double crescimentoPercentual, String tipoFundo) {
        super(id, ticker, setor,  precoAtual, crescimentoPercentual, TipoAtivo.FII);
        this.tipoFundo = tipoFundo;
    }


    public FII() {
    }

    public String getTipoFundo() {
        return tipoFundo;
    }

    public void setTipoFundo(String tipoFundo) {
        this.tipoFundo = tipoFundo;
    }
}
