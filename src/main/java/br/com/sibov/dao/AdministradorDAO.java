package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.Administrador;
import br.com.sibov.model.TipoUsuario;
import br.com.sibov.model.Usuario;

import java.sql.*;
import java.util.ArrayList;

public class AdministradorDAO implements IGenericsDAO<Administrador, Integer>, LoginUsuarioDAO {

    @Override
    public void inserir(Administrador adm) throws SQLException, ClassNotFoundException {
        String sqlUsuario = "INSERT INTO Usuario(nome, email, senha, tipo, status) VALUES (?, ?, MD5(?), ?, 'ATIVO')";
        String sqlAdm = "INSERT INTO Administrador(id) VALUES (?)";

        try (Connection con = ConexaoSQL.getConexao()) {

            con.setAutoCommit(false);


            try (PreparedStatement stmt = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, adm.getNome());
                stmt.setString(2, adm.getEmail());
                stmt.setString(3, adm.getSenha());
                stmt.setString(4, TipoUsuario.ADMINISTRADOR.toString());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    adm.setId(rs.getInt(1));
                }
            }


            try (PreparedStatement stmtAdm = con.prepareStatement(sqlAdm)) {
                stmtAdm.setInt(1, adm.getId());
                stmtAdm.executeUpdate();
            }

            con.commit();
        }
    }


    @Override
    public void alterar(Administrador adm) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE Usuario SET nome = ?, email = ?, senha = MD5(?) WHERE id = ? AND tipo = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, adm.getNome());
            stmt.setString(2, adm.getEmail());
            stmt.setString(3, adm.getSenha());
            stmt.setInt(4, adm.getId());
            stmt.setString(5, TipoUsuario.ADMINISTRADOR.toString());
            stmt.executeUpdate();
        }
    }


    @Override
    public void deletar(Integer id) throws SQLException, ClassNotFoundException {

        String sql = "UPDATE Usuario SET status = 'INATIVO' WHERE id = ? AND tipo = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setString(2, TipoUsuario.ADMINISTRADOR.toString());
            stmt.executeUpdate();
        }
    }


    @Override
    public Administrador buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM Usuario WHERE id = ? AND tipo = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setString(2, TipoUsuario.ADMINISTRADOR.toString());

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Administrador adm = new Administrador();
                adm.setId(rs.getInt("id"));
                adm.setNome(rs.getString("nome"));
                adm.setEmail(rs.getString("email"));

                return adm;
            }
        }

        return null;
    }


    @Override
    public ArrayList<Administrador> buscarTodos() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM Usuario WHERE tipo = ? AND status = 'ATIVO'";

        ArrayList<Administrador> administradores = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, TipoUsuario.ADMINISTRADOR.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Administrador adm = new Administrador();
                adm.setId(rs.getInt("id"));
                adm.setNome(rs.getString("nome"));
                adm.setEmail(rs.getString("email"));

                administradores.add(adm);
            }
        }

        return administradores;
    }

    @Override
    public Usuario logar(String email, String senha) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM Usuario WHERE email = ? AND senha = MD5(?) AND tipo = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, senha);
            stmt.setString(3, TipoUsuario.ADMINISTRADOR.toString());

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Administrador adm = new Administrador();
                adm.setId(rs.getInt("id"));
                adm.setNome(rs.getString("nome"));
                adm.setEmail(rs.getString("email"));
                adm.setTipo(TipoUsuario.ADMINISTRADOR);
                return adm;
            }
        }
        return null;
    }
}
