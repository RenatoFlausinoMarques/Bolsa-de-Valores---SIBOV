package br.com.sibov.service;

import br.com.sibov.dao.AcaoDAO;
import br.com.sibov.dao.FIIDAO;
import br.com.sibov.model.Acao;
import br.com.sibov.model.Ativo;
import br.com.sibov.model.FII;

import java.util.ArrayList;
import java.util.List;

public class AtivoService {

    private final AcaoService acaoService = new AcaoService();
    private final FIIService fiiService = new FIIService();


    public List<Ativo> listarAtivos() throws Exception {
        List<Ativo> ativos = new ArrayList<>();
        ativos.addAll(acaoService.listarAcao());
        ativos.addAll(fiiService.listarFII());
        return ativos;
    }

    public Ativo buscarPorTicker(String ticker) throws Exception {
        if (ticker == null || ticker.isBlank()) {
            return null;
        }

        ticker = ticker.trim().toUpperCase();

        Acao acao = acaoService.buscarPorTicker(ticker);
        if (acao != null) {
            return acao;
        }

        FII fii = fiiService.buscarPorTicker(ticker);
        if (fii != null) {
            return fii;
        }
        return null;
    }


    public Ativo buscarAtivoPorId(int id) throws Exception {
        Ativo ativo = acaoService.buscarAcao(id);
        if (ativo != null) {
            return ativo;
        }

        ativo = fiiService.buscarFII(id);
        if (ativo != null) {
            return ativo;
        }
        throw new Exception("Nenhum ativo encontrado com o ID: " + id);
    }


    public void cadastrarAtivo(Ativo ativo) throws Exception {
        validarAtivo(ativo);

        if (ativo instanceof Acao acao) {
            acaoService.cadastrarAcao(acao);
        } else if (ativo instanceof FII fii) {
            fiiService.cadastrarFII(fii);
        } else {
            throw new Exception("Tipo de ativo desconhecido para cadastro!");
        }
    }

    public void atualizarAtivo(Ativo ativo) throws Exception {
        validarAtivo(ativo);

        if (ativo instanceof Acao acao) {
            acaoService.atualizarAcao(acao);
        } else if (ativo instanceof FII fii) {
            fiiService.atualizarFII(fii);
        } else {
            throw new Exception("Tipo de ativo desconhecido!");
        }
    }

    private void validarAtivo(Ativo ativo) throws Exception {
        if (ativo == null)
            throw new Exception("Ativo inválido!");

        if (ativo.getTicker() == null || ativo.getTicker().isBlank())
            throw new Exception("Ticker obrigatório!");

        ativo.setTicker(ativo.getTicker().trim().toUpperCase());

        if (ativo.getTicker().length() < 4)
            throw new Exception("Ticker inválido!");
    }

    public void desativarAtivo(String ticker) throws Exception {
        if (ticker == null || ticker.isBlank())
            throw new Exception("Ticker inválido!");

        ticker = ticker.trim().toUpperCase();

        Ativo ativo = buscarPorTicker(ticker);

        if (ativo == null)
            throw new Exception("Ativo não encontrado: " + ticker);

        if (ativo instanceof Acao)
            acaoService.deletarAcao(ticker);
        else
            fiiService.deletarFII(ticker);
    }

    public List<Ativo> recomendarAtivos(int quantidade) throws Exception {
        return listarAtivos().stream()
                .sorted((a, b) -> Double.compare(b.getCrescimentoPercentual(), a.getCrescimentoPercentual()))
                .limit(quantidade)
                .toList();
    }
}

