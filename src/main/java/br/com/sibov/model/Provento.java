package br.com.sibov.model;

import java.time.LocalDate;

public class Provento {
    private int id;
    private Ativo ativo;
    private String tipo;
    private double valorPorCota;
    private LocalDate dataPagamento;
    private String status;
    private int idAtivo;

    public Provento(int id, Ativo ativo, String tipo, double valorPorCota, LocalDate dataPagamento, String status, int idAtivo) {
        this.id = id;
        this.ativo = ativo;
        this.tipo = tipo;
        this.valorPorCota = valorPorCota;
        this.dataPagamento = dataPagamento;
        this.status = status;
        this.idAtivo = idAtivo;
    }

    public int getIdAtivo() {
        return idAtivo;
    }

    public void setIdAtivo(int idAtivo) {
        this.idAtivo = idAtivo;
    }

    public Provento() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Ativo getAtivo() {
        return ativo;
    }

    public void setAtivo(Ativo ativo) {
        this.ativo = ativo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getValorPorCota() {
        return valorPorCota;
    }

    public void setValorPorCota(double valorPorCota) {
        this.valorPorCota = valorPorCota;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

}
