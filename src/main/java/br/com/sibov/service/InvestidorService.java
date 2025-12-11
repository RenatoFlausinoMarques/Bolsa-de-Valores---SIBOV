package br.com.sibov.service;

import br.com.sibov.dao.CaixaDAO;
import br.com.sibov.dao.CarteiraDAO;
import br.com.sibov.dao.InvestidorDAO;
import br.com.sibov.model.Caixa;
import br.com.sibov.model.Carteira;
import br.com.sibov.model.Investidor;
import br.com.sibov.model.Usuario;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InvestidorService {
    private final InvestidorDAO investidorDAO = new InvestidorDAO();
    private final CarteiraDAO carteiraDAO = new CarteiraDAO();
    private final CaixaDAO caixaDAO = new CaixaDAO();


    public void criarInvestidor(Investidor investidor, double saldoInicial) throws SQLException, ClassNotFoundException {

        investidorDAO.inserir(investidor);
        Carteira c = new Carteira();
        c.setIdInvestidor(investidor.getId());
        carteiraDAO.inserir(c);
        investidor.setCarteira(c);


        Caixa caixa = new Caixa();
        caixa.setIdInvestidor(investidor.getId());

        if (saldoInicial > 0) {
            caixa.adicionarSaldo(saldoInicial);
        }

        caixaDAO.inserir(caixa);
        investidor.setCaixa(caixa);
    }

    public Investidor buscarInvestidor(Integer id) throws SQLException, ClassNotFoundException {
        return investidorDAO.buscar(id);
    }

    public ArrayList<Investidor> listarTodosInvestidores() throws SQLException, ClassNotFoundException {
        return investidorDAO.buscarTodos();
    }

    public void desativarInvestidor(Integer idInvestidor) throws SQLException, ClassNotFoundException {
        investidorDAO.deletar(idInvestidor);

        Carteira carteira = carteiraDAO.buscarCarteiraPorInvestidor(idInvestidor);
        if (carteira != null) {
            carteiraDAO.deletar(carteira.getId());
        }

        Caixa caixa = caixaDAO.buscarCaixaPorInvestidor(idInvestidor);
        if (caixa != null) {
            caixaDAO.deletar(caixa.getId());
        }
    }
}
