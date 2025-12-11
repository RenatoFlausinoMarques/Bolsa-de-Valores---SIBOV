package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.Carteira;

import java.sql.*;
import java.util.ArrayList;

public class CarteiraDAO implements IGenericsDAO<Carteira, Integer> {

    @Override
    public void inserir(Carteira obj) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO carteira (idInvestidor) VALUES (?)";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setInt(1, obj.getIdInvestidor());
            pst.executeUpdate();

            ResultSet rs = pst.getGeneratedKeys();
            if (rs.next()) {
                obj.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public void alterar(Carteira obj) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE carteira SET idInvestidor = ? WHERE id = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, obj.getIdInvestidor());
            pst.setInt(2, obj.getId());
            pst.executeUpdate();
        }
    }

    @Override
    public void deletar(Integer id) throws SQLException, ClassNotFoundException {
        // EXCLUSÃO LÓGICA
        String sql = "UPDATE carteira SET status = 'INATIVO' WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }

    @Override
    public Carteira buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM carteira WHERE id = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (!rs.next()) {
                return null;
            }

            Carteira c = new Carteira();
            c.setId(rs.getInt("id"));
            c.setIdInvestidor(rs.getInt("idInvestidor"));
            return c;
        }
    }

    @Override
    public ArrayList<Carteira> buscarTodos() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM carteira WHERE status = 'ATIVO'";

        ArrayList<Carteira> carteiras = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement pst = con.prepareStatement(sql)) {

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Carteira c = new Carteira();
                c.setId(rs.getInt("id"));
                c.setIdInvestidor(rs.getInt("idInvestidor"));
                carteiras.add(c);
            }
        }

        return carteiras;
    }

    public Carteira buscarCarteiraPorInvestidor(int idInvestidor) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM carteira WHERE idInvestidor = ? AND status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, idInvestidor);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                Carteira c = new Carteira();
                c.setId(rs.getInt("id"));
                c.setIdInvestidor(rs.getInt("idInvestidor"));
                return c;
            }
        }
        return null;
    }
}
