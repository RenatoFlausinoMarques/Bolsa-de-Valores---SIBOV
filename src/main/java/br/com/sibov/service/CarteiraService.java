package br.com.sibov.service;

import br.com.sibov.dao.CarteiraDAO;
import br.com.sibov.dao.OperacaoDAO;
import br.com.sibov.model.Carteira;
import br.com.sibov.model.Operacao;
import br.com.sibov.model.PosicaoAtivo;
import br.com.sibov.model.Provento;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarteiraService {
    private final CarteiraDAO carteiraDAO = new CarteiraDAO();
    private final OperacaoService operacaoService = new OperacaoService();
    private final OperacaoDAO operacaoDAO = new OperacaoDAO();

    public Carteira buscarCarteiraInvestidor(int idInvestidor) throws SQLException, ClassNotFoundException {
        return carteiraDAO.buscarCarteiraPorInvestidor(idInvestidor);
    }

    public Carteira criarCarteira(int idInvestidor) throws Exception {
        Carteira c = new Carteira();
        c.setIdInvestidor(idInvestidor);
        carteiraDAO.inserir(c);
        return c;
    }

    public void atualizarCarteira(Carteira carteira) throws SQLException, ClassNotFoundException {
        carteiraDAO.alterar(carteira);
    }

    public ArrayList<Carteira> listarCarteiras() throws SQLException, ClassNotFoundException {
        return carteiraDAO.buscarTodos();
    }


    public List<PosicaoAtivo> listarPosicaoCarteira(int idInvestidor) throws Exception {
        Carteira carteira = carteiraDAO.buscarCarteiraPorInvestidor(idInvestidor);
        if (carteira == null) {
            throw new IllegalStateException("Carteira não encontrada");
        }

        List<Operacao> operacoes = operacaoDAO.buscarPorCarteira(carteira.getId());
        Map<Integer, PosicaoAtivo> posicoesMap = new HashMap<>();

        for (Operacao op : operacoes) {
            int idAtivo = op.getAtivo().getId();
            PosicaoAtivo pos = posicoesMap.getOrDefault(idAtivo, new PosicaoAtivo());
            pos.setIdAtivo(idAtivo);

            if (pos.getQuantidade() == 0) {
                pos.setQuantidade(0);
                pos.setTotalInvestido(0);
                pos.setPrecoMedio(0);
            }

            if ("COMPRA".equalsIgnoreCase(op.getTipo())) {
                double custoOperacao = op.getQuantidade() * op.getPrecoUnitario() + op.getTaxa();
                int novaQtd = pos.getQuantidade() + op.getQuantidade();
                double novoTotalInvestido = pos.getTotalInvestido() + custoOperacao;

                pos.setQuantidade(novaQtd);
                pos.setTotalInvestido(novoTotalInvestido);
                pos.setPrecoMedio(novoTotalInvestido / novaQtd);

            } else if ("VENDA".equalsIgnoreCase(op.getTipo())) {
                int novaQtd = pos.getQuantidade() - op.getQuantidade();
                novaQtd = Math.max(novaQtd, 0);

                double precoMedioAtual = pos.getPrecoMedio();
                double novoTotalInvestido = novaQtd * precoMedioAtual;

                pos.setQuantidade(novaQtd);
                pos.setTotalInvestido(novoTotalInvestido);
                pos.setPrecoMedio(novaQtd > 0 ? precoMedioAtual : 0);
            }

            pos.setValorMercado(pos.getQuantidade() * op.getAtivo().getPrecoAtual());
            pos.setPlNaoRealizado(pos.getValorMercado() - pos.getTotalInvestido());

            posicoesMap.put(idAtivo, pos);
        }

        return new ArrayList<>(posicoesMap.values());
    }

    public boolean possuiPosicoes(String ticker) throws Exception {

        List<Carteira> carteiras = carteiraDAO.buscarTodos();

        for (Carteira carteira : carteiras) {

            List<Operacao> operacoes = operacaoDAO.buscarPorCarteira(carteira.getId());

            for (Operacao op : operacoes) {

                if (op.getAtivo() != null &&
                        op.getAtivo().getTicker().equalsIgnoreCase(ticker)) {

                    return true;
                }
            }
        }
        return false;
    }

    public int buscarQuantidadeAtivo(int idUsuario, int idAtivo) throws Exception {
        List<PosicaoAtivo> posicoes = listarPosicaoCarteira(idUsuario);

        for (PosicaoAtivo pos : posicoes) {
            if (pos.getIdAtivo() == idAtivo) {
                return pos.getQuantidade();
            }
        }
        return 0;
    }

    public void aplicarProvento(int idInvestidor, Provento provento) throws Exception {
        if (provento == null || provento.getAtivo() == null) {
            throw new IllegalArgumentException("Provento ou ativo inválido");
        }

        Carteira carteira = buscarCarteiraInvestidor(idInvestidor);
        if (carteira == null) {
            throw new IllegalStateException("Carteira do investidor não encontrada");
        }

        List<PosicaoAtivo> posicoes = listarPosicaoCarteira(idInvestidor);

        PosicaoAtivo pos = null;
        for (PosicaoAtivo p : posicoes) {
            if (p.getIdAtivo() == provento.getAtivo().getId()) {
                pos = p;
                break;
            }
        }

        if (pos == null || pos.getQuantidade() <= 0) {
            throw new IllegalStateException("Investidor não possui o ativo para receber provento");
        }

        double valorCredito = pos.getQuantidade() * provento.getValorPorCota();

        CaixaService caixaService = new CaixaService();
        caixaService.depositar(idInvestidor, valorCredito, "PROVENTO");
    }

}