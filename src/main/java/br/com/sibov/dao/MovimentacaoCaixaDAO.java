package br.com.sibov.dao;

import br.com.sibov.connection.ConexaoSQL;
import br.com.sibov.model.MovimentacaoCaixa;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class MovimentacaoCaixaDAO implements IGenericsDAO <MovimentacaoCaixa, Integer> {

    @Override
    public void inserir(MovimentacaoCaixa mov) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO movimentacao_caixa (idInvestidor, tipoMovimentacao, valor, dataMovimentacao, saldo) VALUES (?, ?, ?, ?, ?)";


        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, mov.getIdInvestidor());
            stmt.setString(2,mov.getTipoMovimentacao());
            stmt.setDouble(3, mov.getValor());
            stmt.setDate(4, java.sql.Date.valueOf(mov.getDataMovimentacao()));
            stmt.setDouble(5, mov.getSaldo());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                mov.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public void alterar(MovimentacaoCaixa mov) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE movimentacao_caixa SET tipoMovimentacao = ?, valor = ?, dataMovimentacao = ? WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, mov.getTipoMovimentacao());
            stmt.setDouble(2, mov.getValor());
            stmt.setDate(3, java.sql.Date.valueOf(mov.getDataMovimentacao()));
            stmt.setInt(4, mov.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void deletar(Integer ID) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM movimentacao_caixa WHERE id = ?";

        try (Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, ID);

            stmt.executeUpdate();
        }
    }

    @Override
    public MovimentacaoCaixa buscar(Integer id) throws SQLException, ClassNotFoundException {
       String sql = "SELECT * FROM movimentacao_caixa WHERE id = ?";

       try (Connection con = ConexaoSQL.getConexao();
       PreparedStatement stmt = con.prepareStatement(sql,  Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

           if (rs.next()) {
               MovimentacaoCaixa mov = new MovimentacaoCaixa();
               mov.setId(rs.getInt("id"));
               mov.setIdInvestidor(rs.getInt("idInvestidor"));
               mov.setTipoMovimentacao(rs.getString("tipoMovimentacao"));
               mov.setValor(rs.getDouble("valor"));
               mov.setDataMovimentacao(rs.getDate("dataMovimentacao").toLocalDate());
               mov.setSaldo(rs.getDouble("saldo"));
               return mov;
           }
       }
       return null;
    }

    @Override
    public ArrayList<MovimentacaoCaixa> buscarTodos() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM movimentacao_caixa";

        ArrayList<MovimentacaoCaixa> movimentacoes = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
        PreparedStatement stmt = con.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                MovimentacaoCaixa mov = new MovimentacaoCaixa();
                mov.setId(rs.getInt("id"));
                mov.setIdInvestidor(rs.getInt("idInvestidor"));
                mov.setTipoMovimentacao(rs.getString("tipoMovimentacao"));
                mov.setValor(rs.getDouble("valor"));
                mov.setDataMovimentacao(rs.getDate("dataMovimentacao").toLocalDate());
                mov.setSaldo(rs.getDouble("saldo"));
                movimentacoes.add(mov);
            }
        }
        return movimentacoes;
    }

    public ArrayList<MovimentacaoCaixa> buscarPorInvestidor(int idInvestidor) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM MOVIMENTACAO_CAIXA WHERE idInvestidor = ?";
        ArrayList<MovimentacaoCaixa> movimentos = new ArrayList<>();

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idInvestidor);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                MovimentacaoCaixa mov = new MovimentacaoCaixa();
                mov.setId(rs.getInt("id"));
                mov.setIdInvestidor(rs.getInt("idInvestidor"));
                mov.setTipoMovimentacao(rs.getString("tipoMovimentacao"));
                mov.setValor(rs.getDouble("valor"));
                mov.setDataMovimentacao(rs.getDate("dataMovimentacao").toLocalDate());
                mov.setSaldo(rs.getDouble("saldo"));
                movimentos.add(mov);
            }
        }
        return movimentos;
    }

    public double obterSaldoAnterior(int idInvestidor) throws SQLException, ClassNotFoundException {
        String sql = "SELECT tipoMovimentacao, valor FROM movimentacao_caixa WHERE idInvestidor = ?";
        double saldo = 0.0;

        try (Connection con = ConexaoSQL.getConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idInvestidor);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String tipo = rs.getString("tipoMovimentacao").toUpperCase();
                double valor = rs.getDouble("valor");

                if (tipo.equals("DEPOSITO") || tipo.equals("PROVENTO") || tipo.equals("VENDA")) {
                    saldo += valor;
                } else if (tipo.equals("COMPRA") || tipo.equals("RETIRADA")) {
                    saldo -= valor;
                } else {
                    System.out.println("Tipo de movimentação desconhecido: " + tipo);
                }
            }
        }
        return saldo;
    }
}
