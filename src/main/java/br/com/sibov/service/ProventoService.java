package br.com.sibov.service;

import br.com.sibov.dao.ProventoDAO;
import br.com.sibov.model.Carteira;
import br.com.sibov.model.PosicaoAtivo;
import br.com.sibov.model.Provento;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ProventoService {
    private final ProventoDAO proventoDAO = new ProventoDAO();
    private final CaixaService caixaService = new CaixaService();
    private final CarteiraService carteiraService = new CarteiraService();

    public void cadastrarProvento(Provento provento) throws Exception {
        if (provento.getValorPorCota() <= 0) {
            throw new IllegalArgumentException("Valor do provento deve ser positivo");
        }
        if (provento.getDataPagamento() == null || provento.getDataPagamento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Data do provento deve ser posterior à data atual");
        }
        if (provento.getAtivo() == null) {
            throw new IllegalArgumentException("Ativo inválido para o provento");
        }
        proventoDAO.inserir(provento);
    }

    public void processarProvento(Provento provento) throws Exception {

        if (provento == null || provento.getAtivo() == null) {
            throw new IllegalArgumentException("Provento inválido");
        }

        if (!"PENDENTE".equalsIgnoreCase(provento.getStatus())) {
            throw new IllegalStateException("Provento já foi processado");
        }

        List<Carteira> carteiras = carteiraService.listarCarteiras();

        for (Carteira carteira : carteiras) {

            List<PosicaoAtivo> posicoes = carteiraService.listarPosicaoCarteira(carteira.getIdInvestidor());

            for (PosicaoAtivo pos : posicoes) {

                if (pos.getIdAtivo() == provento.getAtivo().getId() &&
                        pos.getQuantidade() > 0) {

                    double valor = pos.getQuantidade() * provento.getValorPorCota();

                    caixaService.depositar(
                            carteira.getIdInvestidor(),
                            valor,
                            "PROVENTO"
                    );
                }

            }
        }
        atualizarStatus(provento.getId(), "PROCESSADO");
        provento.setStatus("PROCESSADO");
    }


    public void estornarProvento(Provento provento) throws Exception {
        if (provento == null) {
            throw new IllegalArgumentException("Provento inválido");
        }

        if (!"PROCESSADO".equalsIgnoreCase(provento.getStatus())) {
            throw new IllegalStateException("Somente proventos processados podem ser estornados.");
        }

        List<Carteira> carteiras = carteiraService.listarCarteiras();

        for (Carteira carteira : carteiras) {

            List<PosicaoAtivo> posicoes = carteiraService.listarPosicaoCarteira(carteira.getIdInvestidor());

            for (PosicaoAtivo pos : posicoes) {

                if (pos.getIdAtivo() == provento.getAtivo().getId() &&
                        pos.getQuantidade() > 0) {

                    double valor = pos.getQuantidade() * provento.getValorPorCota();

                    caixaService.retirar(
                            carteira.getIdInvestidor(),
                            valor,
                            "ESTORNO_PROVENTO"
                    );
                }
            }
        }

        atualizarStatus(provento.getId(), "ESTORNADO");
        provento.setStatus("ESTORNADO");
    }


    public Provento buscarProvento(int id) throws Exception {
        return proventoDAO.buscar(id);
    }

    public ArrayList<Provento> listarTodosProventos() throws Exception {
        return proventoDAO.buscarTodos();
    }



    public void atualizarStatus(int id, String status) throws Exception {
        proventoDAO.atualizarStatus(id, status);
    }
}
