package br.com.sibov.dao;

import br.com.sibov.model.Usuario;

import java.sql.SQLException;

public interface LoginUsuarioDAO {
   public Usuario logar(String email, String senha) throws SQLException, ClassNotFoundException;
}

