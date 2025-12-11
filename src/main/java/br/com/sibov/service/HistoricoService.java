package br.com.sibov.service;

import br.com.sibov.dao.MovimentacaoCaixaDAO;
import br.com.sibov.dao.OperacaoDAO;
import br.com.sibov.dao.ProventoDAO;
import br.com.sibov.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class HistoricoService {

    private final OperacaoDAO operacaoDAO = new OperacaoDAO();
    private final ProventoDAO proventoDAO = new ProventoDAO();
    private final MovimentacaoCaixaDAO movimentacaoDAO = new MovimentacaoCaixaDAO();

    public static class Evento {
        public LocalDate data;
        public String tipo;
        public int idAtivo;
        public int quantidade;
        public double precoUnitario;
        public double total;
        public double saldo;
        public String usuario;

        public Evento(LocalDate data, String tipo, int idAtivo, int quantidade,
                      double precoUnitario, double total, double saldo, String usuario) {
            this.data = data;
            this.tipo = tipo;
            this.idAtivo = idAtivo;
            this.quantidade = quantidade;
            this.precoUnitario = precoUnitario;
            this.total = total;
            this.saldo = saldo;
            this.usuario = usuario;
        }
    }

    public List<Evento> gerarHistoricoInvestidor(int idInvestidor, String nomeUsuario) throws Exception {
        return gerarHistoricoInvestidor(idInvestidor, null, null, null, null, nomeUsuario);
    }

    public List<Evento> gerarHistoricoInvestidor(int idInvestidor,
                                                 LocalDate dataInicio,
                                                 LocalDate dataFim,
                                                 String tipoFiltro,
                                                 Integer idAtivo,
                                                 String nomeUsuario) throws Exception {

        List<Evento> eventos = new ArrayList<>();
        double saldo = 0.0;

        List<MovimentacaoCaixa> movimentos = movimentacaoDAO.buscarPorInvestidor(idInvestidor);
        List<Operacao> operacoes = operacaoDAO.buscarPorInvestidor(idInvestidor);
        List<Provento> proventos = proventoDAO.buscarPorInvestidor(idInvestidor);


        for (MovimentacaoCaixa m : movimentos) {
            saldo = atualizarSaldoCaixa(saldo, m.getTipoMovimentacao(), m.getValor());
            eventos.add(criarEventoCaixa(m, saldo, nomeUsuario));
        }


        for (Operacao op : operacoes) {
            saldo = atualizarSaldoOperacao(saldo, op);
            eventos.add(criarEventoOperacao(op, saldo, nomeUsuario));
        }

        for (Provento p : proventos) {
            saldo += p.getValorPorCota();
            eventos.add(criarEventoProvento(p, saldo, nomeUsuario));
        }

        eventos.sort(Comparator.comparing((Evento e) -> e.data, Comparator.nullsLast(Comparator.naturalOrder())));


        return eventos.stream()
                .filter(e -> (dataInicio == null || (e.data != null && !e.data.isBefore(dataInicio))))
                .filter(e -> (dataFim == null || (e.data != null && !e.data.isAfter(dataFim))))
                .filter(e -> (tipoFiltro == null || tipoFiltro.equalsIgnoreCase(e.tipo)))
                .filter(e -> (idAtivo == null || e.idAtivo == idAtivo))
                .collect(Collectors.toList());
    }


    private double atualizarSaldoCaixa(double saldo, String tipoMovimentacao, double valor) {
        switch(tipoMovimentacao.toUpperCase()) {
            case "APORTE":
            case "DEPOSITO":
            case "VENDA":
                return saldo + valor;
            case "COMPRA":
            case "RETIRADA":
            case "ESTORNO_PROVENTO":
                return saldo - valor;
            default:
                return saldo;
        }
    }


    private double atualizarSaldoOperacao(double saldo, Operacao op) {
        int quantidade = op.getQuantidade();
        double precoUnitario = op.getPrecoUnitario();
        double total = quantidade * precoUnitario + op.getTaxa();
        String tipo = op.getTipo() != null ? op.getTipo().toUpperCase() : "DESCONHECIDO";

        if ("COMPRA".equals(tipo)) return saldo - total;
        if ("VENDA".equals(tipo) || "ESTORNO".equals(tipo)) return saldo + total;
        return saldo;
    }

    private Evento criarEventoCaixa(MovimentacaoCaixa m, double saldo, String usuario) {
        String tipo = m.getTipoMovimentacao() != null ? m.getTipoMovimentacao().toUpperCase() : "DESCONHECIDO";

        if (tipo.equals("DEPOSITO")) tipo = "APORTE";
        if (tipo.equals("ESTORNO_PROVENTO")) tipo = "ESTORNO";

        return new Evento(
                m.getDataMovimentacao(),
                tipo,
                0,
                0,
                0,
                m.getValor(),
                saldo,
                usuario
        );
    }

    private Evento criarEventoOperacao(Operacao op, double saldo, String usuario) {
        int ativoId = (op.getAtivo() != null) ? op.getAtivo().getId() : 0;
        int quantidade = op.getQuantidade();
        double precoUnitario = op.getPrecoUnitario();
        double total = quantidade * precoUnitario + op.getTaxa();
        String tipo = op.getTipo() != null ? op.getTipo().toUpperCase() : "DESCONHECIDO";

        return new Evento(
                op.getData(),
                tipo,
                ativoId,
                quantidade,
                precoUnitario,
                total,
                saldo,
                usuario
        );
    }

    private Evento criarEventoProvento(Provento p, double saldo, String usuario) {
        int ativoId = (p.getAtivo() != null) ? p.getAtivo().getId() : 0;
        return new Evento(
                p.getDataPagamento(),
                "PROVENTO",
                ativoId,
                0,
                0,
                p.getValorPorCota(),
                saldo,
                usuario
        );
    }
}
