package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.Ativo;
import br.com.sibov.model.Operacao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OperacaoDAO implements IGenericsDAO<Operacao, Integer> {

    private final FIIDAO fiiDAO = new FIIDAO();
    private final AcaoDAO acaoDAO = new AcaoDAO();


    @Override
    public void inserir(Operacao ope) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO Operacao " +
                "(idCarteira, idAtivo, dataOperacao, quantidade, precoUnitario, taxa, tipo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, ope.getIdCarteira());
            stmt.setInt(2, ope.getAtivo().getId());
            stmt.setTimestamp(3, Timestamp.valueOf(ope.getData().atStartOfDay()));
            stmt.setInt(4, ope.getQuantidade());
            stmt.setDouble(5, ope.getPrecoUnitario());
            stmt.setDouble(6, ope.getTaxa());
            stmt.setString(7, ope.getTipo());

            stmt.executeUpdate();


            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                ope.setId(rs.getInt(1));
            }
        }
    }


    @Override
    public void alterar(Operacao ope) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE Operacao SET " +
                "idCarteira = ?, " +
                "idAtivo = ?, " +
                "dataOperacao = ?, " +
                "quantidade = ?, " +
                "precoUnitario = ?, " +
                "taxa = ?, " +
                "tipo = ? " +
                "WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, ope.getIdCarteira());
            stmt.setInt(2, ope.getAtivo().getId());
            stmt.setTimestamp(3, Timestamp.valueOf(ope.getData().atStartOfDay()));
            stmt.setInt(4, ope.getQuantidade());
            stmt.setDouble(5, ope.getPrecoUnitario());
            stmt.setDouble(6, ope.getTaxa());
            stmt.setString(7, ope.getTipo());
            stmt.setInt(8, ope.getId());

            stmt.executeUpdate();
        }
    }


    @Override
    public void deletar(Integer id) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM Operacao WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }


    @Override
    public Operacao buscar(Integer id) throws SQLException, ClassNotFoundException {
        String sql =
                "SELECT o.*, a.tipo AS tipoAtivo " +
                        "FROM Operacao o " +
                        "JOIN Ativo a ON a.id = o.idAtivo " +
                        "WHERE o.id = ?";

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                String tipoAtivo = rs.getString("tipoAtivo");
                Ativo ativo;


                if (tipoAtivo.equalsIgnoreCase("FII")) {
                    ativo = fiiDAO.buscar(rs.getInt("idAtivo"));
                } else {
                    ativo = acaoDAO.buscar(rs.getInt("idAtivo"));
                }

                Operacao op = new Operacao();
                op.setId(rs.getInt("id"));
                op.setAtivo(ativo);
                op.setData(rs.getTimestamp("dataOperacao").toLocalDateTime().toLocalDate());
                op.setQuantidade(rs.getInt("quantidade"));
                op.setPrecoUnitario(rs.getDouble("precoUnitario"));
                op.setTaxa(rs.getDouble("taxa"));
                op.setTipo(rs.getString("tipo"));
                op.setIdCarteira(rs.getInt("idCarteira"));

                return op;
            }
        }

        return null;
    }


    @Override
    public ArrayList<Operacao> buscarTodos() throws SQLException, ClassNotFoundException {

        String sql =
                "SELECT o.*, a.tipo AS tipoAtivo " +
                        "FROM Operacao o " +
                        "JOIN Ativo a ON a.id = o.idAtivo " +
                        "ORDER BY o.dataOperacao DESC";

        ArrayList<Operacao> operacoes = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                String tipoAtivo = rs.getString("tipoAtivo");
                Ativo ativo;

                if (tipoAtivo.equalsIgnoreCase("FII")) {
                    ativo = fiiDAO.buscar(rs.getInt("idAtivo"));
                } else {
                    ativo = acaoDAO.buscar(rs.getInt("idAtivo"));
                }

                Operacao op = new Operacao();
                op.setId(rs.getInt("id"));
                op.setAtivo(ativo);
                op.setData(rs.getTimestamp("dataOperacao").toLocalDateTime().toLocalDate());
                op.setQuantidade(rs.getInt("quantidade"));
                op.setPrecoUnitario(rs.getDouble("precoUnitario"));
                op.setTaxa(rs.getDouble("taxa"));
                op.setTipo(rs.getString("tipo"));
                op.setIdCarteira(rs.getInt("idCarteira"));

                operacoes.add(op);
            }
        }

        return operacoes;
    }


    public List<Operacao> buscarPorCarteira(int idCarteira) throws SQLException, ClassNotFoundException {
        String sql = "SELECT o.*, a.tipo AS tipoAtivo " +
                "FROM Operacao o " +
                "JOIN Ativo a ON a.id = o.idAtivo " +
                "WHERE o.idCarteira = ? " +
                "ORDER BY o.dataOperacao DESC";

        List<Operacao> operacoes = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idCarteira);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String tipoAtivo = rs.getString("tipoAtivo");
                Ativo ativo;

                if (tipoAtivo.equalsIgnoreCase("FII")) {
                    ativo = fiiDAO.buscar(rs.getInt("idAtivo"));
                } else {
                    ativo = acaoDAO.buscar(rs.getInt("idAtivo"));
                }

                Operacao op = new Operacao();
                op.setId(rs.getInt("id"));
                op.setAtivo(ativo);
                op.setData(rs.getTimestamp("dataOperacao").toLocalDateTime().toLocalDate());
                op.setQuantidade(rs.getInt("quantidade"));
                op.setPrecoUnitario(rs.getDouble("precoUnitario"));
                op.setTaxa(rs.getDouble("taxa"));
                op.setTipo(rs.getString("tipo"));
                op.setIdCarteira(rs.getInt("idCarteira"));

                operacoes.add(op);
            }
        }
        return operacoes;
    }

    public ArrayList<Operacao> buscarPorInvestidor(int idInvestidor) throws SQLException, ClassNotFoundException {
        String sql = "SELECT o.* FROM OPERACAO o " +
                "JOIN CARTEIRA c ON o.idCarteira = c.id " +
                "WHERE c.idInvestidor = ?";
        ArrayList<Operacao> operacoes = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idInvestidor);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Operacao op = new Operacao();
                op.setId(rs.getInt("id"));
                op.setIdCarteira(rs.getInt("idCarteira"));
                op.setQuantidade(rs.getInt("quantidade"));
                op.setPrecoUnitario(rs.getDouble("precoUnitario"));
                op.setTaxa(rs.getDouble("taxa"));
                op.setTipo(rs.getString("tipo"));
                operacoes.add(op);
            }
        }
        return operacoes;
    }

}
