package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.Acao;
import br.com.sibov.model.TipoAtivo;

import java.sql.*;
import java.util.ArrayList;

public class AcaoDAO implements IGenericsDAO<Acao, Integer> {

    @Override
    public void inserir(Acao acao) throws SQLException, ClassNotFoundException {
        String sqlAtivo = "INSERT INTO Ativo(ticker, setor, precoAtual, crescimentoPercentual, tipo, status) VALUES (?, ?, ?, ?, ?, 'ATIVO')";
        String sqlAcao = "INSERT INTO Acao(id, empresa) VALUES (?, ?)";

        try (Connection con = ConexaoSQL.getConexao()) {
            con.setAutoCommit(false);


            try (PreparedStatement stmt = con.prepareStatement(sqlAtivo, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, acao.getTicker());
                stmt.setString(2, acao.getSetor());
                stmt.setDouble(3, acao.getPrecoAtual());
                stmt.setDouble(4, acao.getCrescimentoPercentual());
                stmt.setString(5, TipoAtivo.ACAO.toString());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    acao.setId(rs.getInt(1));
                }
            }


            try (PreparedStatement stmt = con.prepareStatement(sqlAcao)) {
                stmt.setInt(1, acao.getId());
                stmt.setString(2, acao.getEmpresa());
                stmt.executeUpdate();
            }

            con.commit();
        }
    }

    @Override
    public void alterar(Acao acao) throws SQLException, ClassNotFoundException {
        String sqlAtivo = "UPDATE Ativo SET ticker = ?, setor = ?, precoAtual = ?, crescimentoPercentual = ? WHERE id = ? AND tipo = ? AND status = 'ATIVO'";
        String sqlAcao = "UPDATE Acao SET empresa = ? WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao()) {
            con.setAutoCommit(false);

            try (PreparedStatement stmt = con.prepareStatement(sqlAtivo)) {
                stmt.setString(1, acao.getTicker());
                stmt.setString(2, acao.getSetor());
                stmt.setDouble(3, acao.getPrecoAtual());
                stmt.setDouble(4, acao.getCrescimentoPercentual());
                stmt.setInt(5, acao.getId());
                stmt.setString(6, TipoAtivo.ACAO.toString());
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = con.prepareStatement(sqlAcao)) {
                stmt.setString(1, acao.getEmpresa());
                stmt.setInt(2, acao.getId());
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
            stmt.setString(2, TipoAtivo.ACAO.toString());
            stmt.executeUpdate();
        }
    }

    @Override
    public Acao buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT a.*, ac.empresa FROM Ativo a JOIN Acao ac ON a.id = ac.id WHERE a.id = ? AND a.tipo = ? AND a.status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, TipoAtivo.ACAO.toString());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Acao acao = new Acao();
                acao.setId(rs.getInt("id"));
                acao.setTicker(rs.getString("ticker"));
                acao.setSetor(rs.getString("setor"));
                acao.setPrecoAtual(rs.getDouble("precoAtual"));
                acao.setCrescimentoPercentual(rs.getDouble("crescimentoPercentual"));
                acao.setEmpresa(rs.getString("empresa"));
                return acao;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Acao> buscarTodos() throws SQLException, ClassNotFoundException {
        ArrayList<Acao> acoes = new ArrayList<>();
        String sql = "SELECT a.*, ac.empresa FROM Ativo a JOIN Acao ac ON a.id = ac.id WHERE a.tipo = ? AND a.status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, TipoAtivo.ACAO.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Acao acao = new Acao();
                acao.setId(rs.getInt("id"));
                acao.setTicker(rs.getString("ticker"));
                acao.setSetor(rs.getString("setor"));
                acao.setPrecoAtual(rs.getDouble("precoAtual"));
                acao.setCrescimentoPercentual(rs.getDouble("crescimentoPercentual"));
                acao.setEmpresa(rs.getString("empresa"));
                acoes.add(acao);
            }
        }
        return acoes;
    }

    public Acao buscarPorTicker(String ticker) throws SQLException, ClassNotFoundException {
        String sql = "SELECT a.*, ac.empresa FROM Ativo a " +
                "JOIN Acao ac ON a.id = ac.id " +
                "WHERE a.ticker = ? AND a.tipo = ? AND a.status = 'ATIVO'";

        try (Connection con = ConexaoSQL.getConexao();PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, ticker);
            stmt.setString(2, TipoAtivo.ACAO.toString());

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Acao acao = new Acao();
                acao.setId(rs.getInt("id"));
                acao.setTicker(rs.getString("ticker"));
                acao.setSetor(rs.getString("setor"));
                acao.setPrecoAtual(rs.getDouble("precoAtual"));
                acao.setCrescimentoPercentual(rs.getDouble("crescimentoPercentual"));
                acao.setEmpresa(rs.getString("empresa"));
                return acao;
            }
        }
        return null;
    }

    public void deletarPorTicker(String ticker) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE Ativo SET status = 'INATIVO' WHERE ticker = ? AND tipo = ?";

        try (Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, ticker);
            stmt.setString(2, TipoAtivo.ACAO.toString());
            stmt.executeUpdate();
        }
    }
}
