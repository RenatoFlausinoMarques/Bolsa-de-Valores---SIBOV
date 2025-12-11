package br.com.sibov.service;

import br.com.sibov.dao.MovimentacaoCaixaDAO;
import br.com.sibov.model.MovimentacaoCaixa;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoCaixaService {

    private final MovimentacaoCaixaDAO movimentacaoCaixaDAO = new MovimentacaoCaixaDAO();

    public void registrarMovimentacaoCaixa(int idInvestidor, String tipo, double valor) throws Exception {
        MovimentacaoCaixa mov = new MovimentacaoCaixa();
        mov.setIdInvestidor(idInvestidor);
        mov.setTipoMovimentacao(tipo);
        mov.setValor(valor);
        mov.setDataMovimentacao(LocalDate.now());

        double saldoAtual = movimentacaoCaixaDAO.obterSaldoAnterior(idInvestidor);

        if (tipo.equals("DEPOSITO") || tipo.equals("PROVENTO") || tipo.equals("VENDA")) {
            saldoAtual += valor;
        } else if (tipo.equals("COMPRA") || tipo.equals("RETIRADA")) {
            saldoAtual -= valor;
        } else if (tipo.equals("ESTORNO_PROVENTO")) {
            saldoAtual -= valor;
        } else {
            throw new IllegalArgumentException("Tipo de movimentação desconhecido: " + tipo);
        }

        mov.setSaldo(saldoAtual);

        movimentacaoCaixaDAO.inserir(mov);
    }


    public List<MovimentacaoCaixa> listarMovimentacoes(int idInvestidor, String filtro) throws Exception {
        ArrayList<MovimentacaoCaixa> todas = movimentacaoCaixaDAO.buscarPorInvestidor(idInvestidor);
        if (filtro == null || filtro.isBlank()) {
            return todas;
        }

        List<MovimentacaoCaixa> filtradas = new ArrayList<>();
        for (MovimentacaoCaixa mov : todas) {
            if (mov.getTipoMovimentacao().equalsIgnoreCase(filtro)) {
                filtradas.add(mov);
            }
        }
        return filtradas;
    }
}

