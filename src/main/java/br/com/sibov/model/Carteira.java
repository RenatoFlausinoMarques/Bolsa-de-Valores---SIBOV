package br.com.sibov.model;

import java.util.ArrayList;
import java.util.List;

public class Carteira {
    private int id;
    private int idInvestidor;
    private List<Operacao> operacoes;
    private List<PosicaoAtivo> ativos; // agora é PosicaoAtivo

    public Carteira(int id, int idInvestidor) {
        this.id = id;
        this.idInvestidor = idInvestidor;
        this.operacoes = new ArrayList<>();
        this.ativos = new ArrayList<>();
    }


    public Carteira() {
        this.operacoes = new ArrayList<>();
        this.ativos = new ArrayList<>();
    }


    public int getIdInvestidor() {
        return idInvestidor;
    }

    public void setIdInvestidor(int idInvestidor) {
        this.idInvestidor = idInvestidor;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<Operacao> getOperacoes() {
        return operacoes;
    }

    public void setOperacoes(List<Operacao> operacoes) {
        this.operacoes = operacoes;
    }

    public List<PosicaoAtivo> getAtivos() {
        return ativos;
    }

    public void setAtivos(List<PosicaoAtivo> ativos) {
        this.ativos = ativos;
    }


    public void adicionarOperacao(Operacao operacao) {
        operacoes.add(operacao);
    }


    public void adicionarAtivo(PosicaoAtivo ativo) {
        ativos.add(ativo);
    }
}
