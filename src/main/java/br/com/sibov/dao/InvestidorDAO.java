package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.Investidor;
import br.com.sibov.model.TipoUsuario;
import br.com.sibov.model.Usuario;

import java.sql.*;
import java.util.ArrayList;

public class InvestidorDAO implements IGenericsDAO<Investidor, Integer>, LoginUsuarioDAO {

    @Override
    public void inserir(Investidor inv) throws SQLException, ClassNotFoundException {
        String sqlUsuario = "INSERT INTO Usuario(nome, email, senha, tipo, status) VALUES (?, ?, MD5(?), ?, 'ATIVO')";
        String sqlInv = "INSERT INTO Investidor(id) VALUES (?)";

        try (Connection con = ConexaoSQL.getConexao()) {

            con.setAutoCommit(false);


            try (PreparedStatement stmt = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, inv.getNome());
                stmt.setString(2, inv.getEmail());
                stmt.setString(3, inv.getSenha());
                stmt.setString(4, TipoUsuario.INVESTIDOR.toString());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    inv.setId(rs.getInt(1));
                }
            }


            try (PreparedStatement stmtInv = con.prepareStatement(sqlInv)) {
                stmtInv.setInt(1, inv.getId());
                stmtInv.executeUpdate();
            }

            con.commit();
        }
    }

    @Override
    public void alterar(Investidor inv) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE Usuario SET nome = ?, email = ? WHERE id = ? AND tipo = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, inv.getNome());
            stmt.setString(2, inv.getEmail());
            stmt.setInt(3, inv.getId());
            stmt.setString(4, TipoUsuario.INVESTIDOR.toString());
            stmt.executeUpdate();
        }
    }

    @Override
    public void deletar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE Usuario SET status = 'INATIVO' WHERE id = ? AND tipo = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setString(2, TipoUsuario.INVESTIDOR.toString());
            stmt.executeUpdate();
        }
    }

    @Override
    public Investidor buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM Usuario WHERE id = ? AND tipo = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setString(2, TipoUsuario.INVESTIDOR.toString());

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Investidor inv = new Investidor();
                inv.setId(rs.getInt("id"));
                inv.setNome(rs.getString("nome"));
                inv.setEmail(rs.getString("email"));
                return inv;
            }
        }

        return null;
    }

    @Override
    public ArrayList<Investidor> buscarTodos() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM Usuario WHERE tipo = ? AND status = 'ATIVO'";

        ArrayList<Investidor> investidores = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, TipoUsuario.INVESTIDOR.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Investidor inv = new Investidor();
                inv.setId(rs.getInt("id"));
                inv.setNome(rs.getString("nome"));
                inv.setEmail(rs.getString("email"));
                investidores.add(inv);
            }
        }

        return investidores;
    }

    @Override
    public Usuario logar(String email, String senha) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM Usuario WHERE email = ? AND senha = MD5(?) AND tipo = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, senha);
            stmt.setString(3, TipoUsuario.INVESTIDOR.toString());

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Investidor inv = new Investidor();
                inv.setId(rs.getInt("id"));
                inv.setNome(rs.getString("nome"));
                inv.setEmail(rs.getString("email"));
                inv.setTipo(TipoUsuario.INVESTIDOR);
                return inv;
            }
        }
        return null;
    }
}
