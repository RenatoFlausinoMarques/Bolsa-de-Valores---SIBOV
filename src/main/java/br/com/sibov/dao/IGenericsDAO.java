package br.com.sibov.dao;

import java.sql.SQLException;
import java.util.ArrayList;

public interface IGenericsDAO<O, V> {
    public void inserir(O obj) throws SQLException, ClassNotFoundException;
    public void alterar(O obj) throws SQLException, ClassNotFoundException;
    public void deletar(V ID) throws SQLException, ClassNotFoundException;
    public O buscar(V id) throws SQLException, ClassNotFoundException;
    public ArrayList<O> buscarTodos() throws SQLException, ClassNotFoundException;
}