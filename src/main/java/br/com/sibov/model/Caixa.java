package br.com.sibov.model;

import java.util.ArrayList;
import java.util.List;

public class Caixa {
    private int id;
    private int idInvestidor;
    private double saldo;
    private List<MovimentacaoCaixa> movimentacoes;

    public Caixa(int id, int idInvestidor, double saldo) {
        this.id = id;
        this.idInvestidor = idInvestidor;
        this.saldo = saldo;
        this.movimentacoes = new ArrayList<>();
    }

    public Caixa() {
        this.movimentacoes = new ArrayList<>();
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

    public double getSaldo() {
        return saldo;
    }

    public List<MovimentacaoCaixa> getMovimentacoes() {
        return movimentacoes;
    }

    public void adicionarSaldo(double valor) {
        this.saldo += valor;
    }

    public void removerSaldo(double valor) {
        this.saldo -= valor;
    }

    public void adicionarMovimentacao(MovimentacaoCaixa movimentacao) {
        movimentacoes.add(movimentacao);
    }
}
