package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.Caixa;

import java.sql.*;
import java.util.ArrayList;

public class CaixaDAO implements IGenericsDAO<Caixa, Integer> {

    @Override
    public void inserir(Caixa caixa) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO CAIXA (idInvestidor, saldo) VALUES (?, ?)";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, caixa.getIdInvestidor());
            stmt.setDouble(2, caixa.getSaldo());
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                caixa.setId(rs.getInt(1));
            }
        }
    }


    @Override
    public void alterar(Caixa caixa) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE CAIXA SET saldo = ? WHERE idInvestidor = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDouble(1, caixa.getSaldo());
            stmt.setInt(2, caixa.getIdInvestidor());
            stmt.executeUpdate();
        }
    }


    @Override
    public void deletar(Integer idInvestidor) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE CAIXA SET status = 'INATIVO' WHERE idInvestidor = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idInvestidor);
            stmt.executeUpdate();
        }
    }


    @Override
    public Caixa buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM CAIXA WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Caixa caixa = new Caixa();
                caixa.setId(rs.getInt("id"));
                caixa.setIdInvestidor(rs.getInt("idInvestidor"));
                caixa.adicionarSaldo(rs.getDouble("saldo"));
                return caixa;
            }
        }

        return null;
    }


    @Override
    public ArrayList<Caixa> buscarTodos() throws SQLException, ClassNotFoundException {
        ArrayList<Caixa> lista = new ArrayList<>();
        String sql = "SELECT * FROM CAIXA";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Caixa caixa = new Caixa();
                caixa.setId(rs.getInt("id"));
                caixa.setIdInvestidor(rs.getInt("idInvestidor"));
                caixa.adicionarSaldo(rs.getDouble("saldo"));
                lista.add(caixa);
            }
        }
        return lista;
    }
    public Caixa buscarCaixaPorInvestidor(int idInvestidor) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM CAIXA WHERE idInvestidor = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idInvestidor);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Caixa caixa = new Caixa();
                caixa.setId(rs.getInt("id"));
                caixa.setIdInvestidor(rs.getInt("idInvestidor"));
                caixa.adicionarSaldo(rs.getDouble("saldo"));
                return caixa;
            }
        }

        return null;
    }
}
