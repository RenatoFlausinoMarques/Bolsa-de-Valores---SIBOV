package br.com.sibov.model;

import java.sql.Timestamp;

public abstract class Ativo {
    private int id;
    private String ticker;
    private String setor;
    private double precoAtual;
    private double crescimentoPercentual;
    private TipoAtivo tipo;


    public Ativo(int id, String ticker, String setor, double precoAtual, double crescimentoPercentual, TipoAtivo tipo) {
        this.id = id;
        this.ticker = ticker;
        this.setor = setor;
        this.precoAtual = precoAtual;
        this.crescimentoPercentual = crescimentoPercentual;
        this.tipo = tipo;
    }

    public Ativo() {
    }


    public TipoAtivo getTipo() {
        return tipo;
    }

    public void setTipo(TipoAtivo tipo) {
        this.tipo = tipo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }





    public double getPrecoAtual() {
        return precoAtual;
    }

    public void setPrecoAtual(double precoAtual) {
        this.precoAtual = precoAtual;
    }

    public double getCrescimentoPercentual() {
        return crescimentoPercentual;
    }

    public void setCrescimentoPercentual(double crescimentoPercentual) {
        this.crescimentoPercentual = crescimentoPercentual;
    }
}
