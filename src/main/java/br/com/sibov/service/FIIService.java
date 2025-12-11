package br.com.sibov.service;

import br.com.sibov.dao.FIIDAO;
import br.com.sibov.model.FII;

import java.sql.SQLException;
import java.util.ArrayList;

public class FIIService {
    private final FIIDAO FIIDAO = new FIIDAO();

    public void cadastrarFII(FII fii) throws SQLException, ClassNotFoundException {
        FIIDAO.inserir(fii);
    }

    public void atualizarFII(FII fii) throws Exception {
        if(fii == null || fii.getId() <= 0 ) {
            throw new Exception("ID inválido para atualização");
        }
        FIIDAO.alterar(fii);
    }

    public void desativarFII(int id) throws Exception {
        FII existente = FIIDAO.buscar(id);
        if(existente == null){
            throw new Exception("FII não existente");
        }
        FIIDAO.deletar(id);
    }

    public FII buscarFII(int id) throws SQLException, ClassNotFoundException {
        return FIIDAO.buscar(id);
    }

    public ArrayList<FII> listarFII() throws SQLException, ClassNotFoundException {
        return FIIDAO.buscarTodos();
    }

    public FII buscarPorTicker(String ticker) throws SQLException, ClassNotFoundException {
        return FIIDAO.buscarPorTicker(ticker);
    }

    public void deletarFII(String ticker) throws SQLException, ClassNotFoundException {
        FIIDAO.deletarPorTicker(ticker);
    }
}
