package br.com.sibov.service;

import br.com.sibov.dao.CaixaDAO;
import br.com.sibov.dao.MovimentacaoCaixaDAO;
import br.com.sibov.model.Caixa;
import br.com.sibov.model.MovimentacaoCaixa;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class CaixaService {
    private final CaixaDAO caixaDAO = new CaixaDAO();
    private final MovimentacaoCaixaService movimentacaoCaixaService = new MovimentacaoCaixaService();


    public Caixa buscarCaixaInvestidor(int idInvestidor) throws SQLException, ClassNotFoundException {
        return caixaDAO.buscarCaixaPorInvestidor(idInvestidor);
    }

    public void depositar(int idInvestidor, double valor, String tipoMovimentacao) throws Exception {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor do depósito deve ser maior que zero.");
        }

        Caixa caixa = buscarCaixaInvestidor(idInvestidor);
        if (caixa == null) {
            throw new IllegalStateException("Caixa não encontrado para investidor: " + idInvestidor);
        }

        caixa.adicionarSaldo(valor);
        caixaDAO.alterar(caixa);

        movimentacaoCaixaService.registrarMovimentacaoCaixa(idInvestidor, tipoMovimentacao, valor);
    }

    public void depositar(int idInvestidor, double valor) throws Exception {
        depositar(idInvestidor, valor, "DEPOSITO");
    }


    public void sacar(int idInvestidor, double valor) throws Exception {
        if(valor <= 0) {
            throw new IllegalArgumentException("Valor do saque deve ser maior que zero.");
        }

        Caixa caixa = buscarCaixaInvestidor(idInvestidor);
        if(caixa == null) {
            throw new IllegalStateException("Caixa não encontrado para investidor: " + idInvestidor);
        }

        if(caixa.getSaldo() < valor){
            throw new IllegalStateException("Saldo insuficiente.");
        }

        caixa.removerSaldo(valor);
        caixaDAO.alterar(caixa);

        movimentacaoCaixaService.registrarMovimentacaoCaixa(idInvestidor, "RETIRADA", valor);
    }

    public double consultarSaldo(int idInvestidor) throws SQLException, ClassNotFoundException {
        Caixa caixa = buscarCaixaInvestidor(idInvestidor);
        if(caixa == null) {
            return 0.0;
        }
        return caixa.getSaldo();
    }

    public ArrayList<Caixa> listarTodosCaixas() throws SQLException, ClassNotFoundException {
        return caixaDAO.buscarTodos();
    }

    public void retirar(int idInvestidor, double valor, String tipoMovimentacao) throws Exception {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor a retirar deve ser maior que zero.");
        }

        Caixa caixa = buscarCaixaInvestidor(idInvestidor);
        if (caixa == null) {
            throw new IllegalStateException("Caixa não encontrado para investidor: " + idInvestidor);
        }

        caixa.removerSaldo(valor);
        caixaDAO.alterar(caixa);

        movimentacaoCaixaService.registrarMovimentacaoCaixa(idInvestidor, tipoMovimentacao, -valor);
    }
}
