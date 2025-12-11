package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ProventoDAO implements IGenericsDAO<Provento, Integer> {

    @Override
    public void inserir(Provento prov) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO PROVENTO (idAtivo, tipo, valorPorCota, dataPagamento, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, prov.getAtivo().getId());
            stmt.setString(2, prov.getTipo());
            stmt.setDouble(3, prov.getValorPorCota());
            stmt.setDate(4, java.sql.Date.valueOf(prov.getDataPagamento()));
            stmt.setString(5, prov.getStatus() == null ? "PENDENTE" : prov.getStatus());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                prov.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public void alterar(Provento prov) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE PROVENTO SET idAtivo = ?, tipo = ?, valorPorCota = ?, dataPagamento = ?, status = ? WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, prov.getAtivo().getId());
            stmt.setString(2, prov.getTipo());
            stmt.setDouble(3, prov.getValorPorCota());
            stmt.setDate(4, java.sql.Date.valueOf(prov.getDataPagamento()));
            stmt.setString(5, prov.getStatus());
            stmt.setInt(6, prov.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void deletar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM PROVENTO WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Provento buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = """
        SELECT p.*, a.tipo AS tipoAtivo, a.id AS idAtivo, a.ticker
        FROM PROVENTO p
        JOIN ATIVO a ON p.idAtivo = a.id
        WHERE p.id = ?;
    """;

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Provento prov = new Provento();
                prov.setId(rs.getInt("id"));
                prov.setTipo(rs.getString("tipo"));
                prov.setValorPorCota(rs.getDouble("valorPorCota"));
                prov.setDataPagamento(rs.getDate("dataPagamento").toLocalDate());
                prov.setStatus(rs.getString("status"));

                String tipoAtivo = rs.getString("tipoAtivo");

                Ativo ativo;
                if ("FII".equalsIgnoreCase(tipoAtivo)) {
                    ativo = new FII();
                } else {
                    ativo = new Acao();
                }

                ativo.setId(rs.getInt("idAtivo"));
                ativo.setTicker(rs.getString("ticker"));

                prov.setAtivo(ativo);

                return prov;
            }
        }

        return null;
    }



    @Override
    public ArrayList<Provento> buscarTodos() throws SQLException, ClassNotFoundException {
        String sql = """
        SELECT p.*, a.tipo AS tipoAtivo, a.id AS idAtivo, a.ticker
        FROM PROVENTO p
        JOIN ATIVO a ON p.idAtivo = a.id
        ORDER BY p.dataPagamento DESC;
    """;

        ArrayList<Provento> lista = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Provento prov = new Provento();
                prov.setId(rs.getInt("id"));
                prov.setTipo(rs.getString("tipo"));
                prov.setValorPorCota(rs.getDouble("valorPorCota"));
                prov.setDataPagamento(rs.getDate("dataPagamento").toLocalDate());
                prov.setStatus(rs.getString("status"));

                String tipoAtivo = rs.getString("tipoAtivo");
                Ativo ativo;

                if ("FII".equalsIgnoreCase(tipoAtivo)) {
                    ativo = new FII();
                } else {
                    ativo = new Acao();
                }

                ativo.setId(rs.getInt("idAtivo"));
                ativo.setTicker(rs.getString("ticker"));
                prov.setAtivo(ativo);

                lista.add(prov);
            }
        }

        return lista;
    }


    public ArrayList<Provento> buscarPorInvestidor(int idInvestidor) throws SQLException, ClassNotFoundException {
        String sql = """
        SELECT p.*, a.tipo AS tipoAtivo, a.id AS idAtivo
        FROM PROVENTO p
        JOIN ATIVO a ON p.idAtivo = a.id
        JOIN CARTEIRA c ON c.idInvestidor = ?
        """;

        ArrayList<Provento> proventos = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idInvestidor);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Provento prov = new Provento();
                prov.setId(rs.getInt("id"));

                String tipoAtivo = rs.getString("tipoAtivo");
                Ativo ativo;
                if ("FII".equals(tipoAtivo)) {
                    ativo = new FII();
                } else {
                    ativo = new Acao();
                }
                ativo.setId(rs.getInt("idAtivo"));
                prov.setAtivo(ativo);

                prov.setTipo(rs.getString("tipo"));
                prov.setValorPorCota(rs.getDouble("valorPorCota"));
                prov.setDataPagamento(rs.getDate("dataPagamento").toLocalDate());

                proventos.add(prov);
            }
        }

        return proventos;
    }

    public void atualizarStatus(int id, String status) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE PROVENTO SET status = ? WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }
}
