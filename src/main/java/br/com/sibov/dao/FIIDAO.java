package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.FII;
import br.com.sibov.model.TipoAtivo;

import java.sql.*;
import java.util.ArrayList;

public class FIIDAO implements IGenericsDAO<FII, Integer> {

    @Override
    public void inserir(FII fii) throws SQLException, ClassNotFoundException {
        String sqlAtivo = "INSERT INTO Ativo(ticker, setor, precoAtual, crescimentoPercentual, tipo, status) VALUES (?, ?, ?, ?, ?, 'ATIVO')";
        String sqlFii = "INSERT INTO FII(id, tipoFundo) VALUES (?, ?)";

        try (Connection con = ConexaoSQL.getConexao()) {
            con.setAutoCommit(false);


            try (PreparedStatement stmt = con.prepareStatement(sqlAtivo, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, fii.getTicker());
                stmt.setString(2, fii.getSetor());
                stmt.setDouble(3, fii.getPrecoAtual());
                stmt.setDouble(4, fii.getCrescimentoPercentual());
                stmt.setString(5, TipoAtivo.FII.toString());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    fii.setId(rs.getInt(1));
                }
            }


            try (PreparedStatement stmt = con.prepareStatement(sqlFii)) {
                stmt.setInt(1, fii.getId());
                stmt.setString(2, fii.getTipoFundo());
                stmt.executeUpdate();
            }

            con.commit();
        }
    }

    @Override
    public void alterar(FII fii) throws SQLException, ClassNotFoundException {
        String sqlAtivo = "UPDATE Ativo SET ticker = ?, setor = ?, precoAtual = ?, crescimentoPercentual = ? WHERE id = ? AND tipo = ? AND status = 'ATIVO'";
        String sqlFii = "UPDATE FII SET tipoFundo = ? WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao()) {
            con.setAutoCommit(false);

            try (PreparedStatement stmt = con.prepareStatement(sqlAtivo)) {
                stmt.setString(1, fii.getTicker());
                stmt.setString(2, fii.getSetor());
                stmt.setDouble(3, fii.getPrecoAtual());
                stmt.setDouble(4, fii.getCrescimentoPercentual());
                stmt.setInt(5, fii.getId());
                stmt.setString(6, TipoAtivo.FII.toString());
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = con.prepareStatement(sqlFii)) {
                stmt.setString(1, fii.getTipoFundo());
                stmt.setInt(2, fii.getId());
                stmt.executeUpdate();
            }

            con.commit();
        }
    }

    @Override
    public void deletar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE Ativo SET status = 'INATIVO' WHERE id = ? AND tipo = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, TipoAtivo.FII.toString());
            stmt.executeUpdate();
        }
    }

    @Override
    public FII buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT a.*, f.tipoFundo FROM Ativo a JOIN FII f ON a.id = f.id WHERE a.id = ? AND a.tipo = ? AND a.status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, TipoAtivo.FII.toString());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                FII fii = new FII();
                fii.setId(rs.getInt("id"));
                fii.setTicker(rs.getString("ticker"));
                fii.setSetor(rs.getString("setor"));
                fii.setPrecoAtual(rs.getDouble("precoAtual"));
                fii.setCrescimentoPercentual(rs.getDouble("crescimentoPercentual"));
                fii.setTipoFundo(rs.getString("tipoFundo"));
                return fii;
            }
        }
        return null;
    }

    @Override
    public ArrayList<FII> buscarTodos() throws SQLException, ClassNotFoundException {
        ArrayList<FII> lista = new ArrayList<>();
        String sql = "SELECT a.*, f.tipoFundo FROM Ativo a JOIN FII f ON a.id = f.id WHERE a.tipo = ? AND a.status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, TipoAtivo.FII.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                FII fii = new FII();
                fii.setId(rs.getInt("id"));
                fii.setTicker(rs.getString("ticker"));
                fii.setSetor(rs.getString("setor"));
                fii.setPrecoAtual(rs.getDouble("precoAtual"));
                fii.setCrescimentoPercentual(rs.getDouble("crescimentoPercentual"));
                fii.setTipoFundo(rs.getString("tipoFundo"));
                lista.add(fii);
            }
        }
        return lista;
    }

    public FII buscarPorTicker(String ticker) throws SQLException, ClassNotFoundException {

        String sql = "SELECT a.*, f.tipoFundo FROM Ativo a " +
                "JOIN FII f ON a.id = f.id " +
                "WHERE a.ticker = ? AND a.tipo = ? AND a.status = 'ATIVO'";


        try(Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, ticker);
            stmt.setString(2, TipoAtivo.FII.toString());

            ResultSet rs = stmt.executeQuery();


            if (rs.next()) {
                FII fii = new FII();
                fii.setId(rs.getInt("id"));
                fii.setTicker(rs.getString("ticker"));
                fii.setTipoFundo(rs.getString("tipoFundo"));
                fii.setSetor(rs.getString("setor"));
                fii.setPrecoAtual(rs.getDouble("precoAtual"));
                fii.setCrescimentoPercentual(rs.getDouble("crescimentoPercentual"));
                return fii;
            }
        }

        return null;
    }

    public void deletarPorTicker(String ticker) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE Ativo SET status = 'INATIVO' WHERE ticker = ? AND tipo = ?";

        try(Connection con = ConexaoSQL.getConexao();
            PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, ticker);
            stmt.setString(2, TipoAtivo.FII.toString());
            stmt.executeUpdate();
        }
    }
}
