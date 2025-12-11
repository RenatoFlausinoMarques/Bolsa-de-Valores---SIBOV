package br.com.sibov.model;

public class PosicaoAtivo {
    private int idAtivo;
    private int quantidade;
    private double precoMedio;
    private double totalInvestido;
    private double valorMercado;
    private double plNaoRealizado;


    public int getIdAtivo() {
        return idAtivo;
    }

    public void setIdAtivo(int idAtivo) {
        this.idAtivo = idAtivo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getPrecoMedio() {
        return precoMedio;
    }

    public void setPrecoMedio(double precoMedio) {
        this.precoMedio = precoMedio;
    }

    public double getTotalInvestido() {
        return quantidade * precoMedio;
    }

    public void setTotalInvestido(double totalInvestido) {
        this.totalInvestido = totalInvestido;
    }

    public double getValorMercado() {
        return valorMercado;
    }

    public void setValorMercado(double valorMercado) {
        this.valorMercado = valorMercado;
    }

    public double getPlNaoRealizado() {
        return plNaoRealizado;
    }

    public void setPlNaoRealizado(double plNaoRealizado) {
        this.plNaoRealizado = plNaoRealizado;
    }
}
