package br.com.sibov.model;

import java.time.LocalDate;

public class Operacao {
    private int id;
    private Ativo ativo;
    private LocalDate data;
    private int quantidade;
    private double precoUnitario;
    private double taxa;
    private String tipo;
    private int idCarteira;


    public Operacao(int id, Ativo ativo, LocalDate data, int quantidade, double precoUnitario,
                    double taxa, String tipo, int idCarteira) {
        this.id = id;
        this.ativo = ativo;
        this.data = data;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.taxa = taxa;
        this.tipo = tipo;
        this.idCarteira = idCarteira;
    }

    public Operacao() {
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

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public double getTaxa() {
        return taxa;
    }

    public void setTaxa(double taxa) {
        this.taxa = taxa;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getIdCarteira() {
        return idCarteira;
    }

    public void setIdCarteira(int idCarteira) {
        this.idCarteira = idCarteira;
    }
}
