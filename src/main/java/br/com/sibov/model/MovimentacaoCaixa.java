package br.com.sibov.model;

import java.time.LocalDate;

public class MovimentacaoCaixa {
    private int id;
    private int idInvestidor;
    private String tipoMovimentacao;
    private double valor;
    private LocalDate dataMovimentacao;
    private int idCaixa;
    double saldo;

    public MovimentacaoCaixa(int id, int idInvestidor, String tipoMovimentacao, double valor, LocalDate dataMovimentacao, int idCaixa, double saldo) {
        this.id = id;
        this.idInvestidor = idInvestidor;
        this.tipoMovimentacao = tipoMovimentacao;
        this.valor = valor;
        this.dataMovimentacao = LocalDate.now();
        this.idCaixa = idCaixa;
        this.saldo = saldo;
    }

    public MovimentacaoCaixa() {
    }

    public double getSaldo(){
        return saldo;
    }

    public void setSaldo(double saldo){
        this.saldo = saldo;
    }

    public int getIdCaixa() {
        return idCaixa;
    }

    public void setIdCaixa(int idCaixa) {
        this.idCaixa = idCaixa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdInvestidor() {
        return idInvestidor;
    }

    public void setIdInvestidor(int idInvestidor) {
        this.idInvestidor = idInvestidor;
    }

    public String getTipoMovimentacao() {
        return tipoMovimentacao;
    }

    public void setTipoMovimentacao(String tipoMovimentacao) {
        this.tipoMovimentacao = tipoMovimentacao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public LocalDate getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDate dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }
}
