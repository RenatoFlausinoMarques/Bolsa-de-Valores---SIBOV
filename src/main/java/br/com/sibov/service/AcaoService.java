package br.com.sibov.service;

import br.com.sibov.dao.AcaoDAO;
import br.com.sibov.model.Acao;

import java.sql.SQLException;
import java.util.ArrayList;

public class AcaoService {
    private final AcaoDAO acaoDAO = new AcaoDAO();

    public void cadastrarAcao(Acao acao) throws SQLException, ClassNotFoundException {
        acaoDAO.inserir(acao);
    }

    public void atualizarAcao(Acao acao) throws Exception {
        if(acao == null || acao.getId() <= 0 ) {
            throw new Exception("ID inválido para atualização");
        }
        acaoDAO.alterar(acao);
    }

    public void desativarAcao(int id) throws Exception {
        Acao existente = acaoDAO.buscar(id);

        if(existente == null){
            throw new Exception("Ação não encontrada");
        }
        acaoDAO.deletar(id);
    }

    public Acao buscarAcao(int id) throws SQLException, ClassNotFoundException {
       return  acaoDAO.buscar(id);
    }

    public ArrayList<Acao> listarAcao() throws SQLException, ClassNotFoundException {
        return acaoDAO.buscarTodos();
    }

    public Acao buscarPorTicker(String ticker) throws SQLException, ClassNotFoundException {
        return acaoDAO.buscarPorTicker(ticker);
    }

    public void deletarAcao(String ticker) throws SQLException, ClassNotFoundException {
        acaoDAO.deletarPorTicker(ticker);
    }

    public ArrayList<Acao> listarTodasAcoes() throws SQLException, ClassNotFoundException {
        return acaoDAO.buscarTodos();
    }
}
