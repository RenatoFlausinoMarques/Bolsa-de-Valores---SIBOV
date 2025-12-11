package br.com.sibov.service;

import br.com.sibov.dao.*;
import br.com.sibov.model.Ativo;
import br.com.sibov.model.Caixa;
import br.com.sibov.model.Carteira;
import br.com.sibov.model.Operacao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class OperacaoService {

    private final OperacaoDAO operacaoDAO = new OperacaoDAO();
    private final CarteiraDAO carteiraDAO = new CarteiraDAO();
    private final CaixaDAO caixaDAO = new CaixaDAO();
    private final AcaoDAO acaoDAO = new AcaoDAO();
    private final FIIDAO fiiDAO = new FIIDAO();
    private final CaixaService caixaService = new CaixaService();
    private final MovimentacaoCaixaService movimentacaoCaixaService = new MovimentacaoCaixaService();


    private Carteira buscarCarteira(int idInvestidor) throws Exception {
        Carteira carteira = carteiraDAO.buscarCarteiraPorInvestidor(idInvestidor);
        if (carteira == null) throw new IllegalStateException("Carteira não encontrada");
        return carteira;
    }

    private Caixa buscarCaixa(int idInvestidor) throws Exception {
        Caixa caixa = caixaDAO.buscarCaixaPorInvestidor(idInvestidor);
        if (caixa == null) throw new IllegalStateException("Caixa não encontrado");
        return caixa;
    }

    private Ativo buscarAtivo(int idAtivo) throws Exception {
        Ativo ativo = fiiDAO.buscar(idAtivo);
        if (ativo == null) ativo = acaoDAO.buscar(idAtivo);
        if (ativo == null) throw new IllegalStateException("Ativo não encontrado: " + idAtivo);
        return ativo;
    }

    private void validarParametros(double precoUnitario, int quantidade) {
        if (quantidade <= 0 || precoUnitario <= 0)
            throw new IllegalArgumentException("Quantidade e preço devem ser positivos");
    }


    private int calcularQuantidadeDisponivel(Carteira carteira, int idAtivo) throws Exception {
        int qtd = 0;
        List<Operacao> todas = operacaoDAO.buscarPorCarteira(carteira.getId());
        for (Operacao op : todas) {
            if (op.getAtivo() == null) continue;
            if (op.getAtivo().getId() != idAtivo) continue;

            String tipo = op.getTipo();
            if ("COMPRA".equalsIgnoreCase(tipo)) qtd += op.getQuantidade();
            else if ("VENDA".equalsIgnoreCase(tipo)) qtd -= op.getQuantidade();
        }
        return qtd;
    }

    public double calcularPrecoMedio(Carteira carteira, int idAtivo) throws Exception {
        double totalInvestido = 0.0;
        int quantidade = 0;

        List<Operacao> todas = operacaoDAO.buscarPorCarteira(carteira.getId());

        for (Operacao op : todas) {
            if (op.getAtivo() == null || op.getAtivo().getId() != idAtivo) continue;

            String tipo = op.getTipo();
            int qtd = op.getQuantidade();
            double preco = op.getPrecoUnitario();
            double taxa = op.getTaxa();

            if ("COMPRA".equalsIgnoreCase(tipo)) {
                totalInvestido += qtd * preco + taxa;
                quantidade += qtd;

            } else if ("VENDA".equalsIgnoreCase(tipo)) {
                if (quantidade <= 0) {
                    continue;
                }

                int qtdVendida = Math.min(qtd, quantidade);
                double precoMedioAtual = totalInvestido / quantidade;

                totalInvestido -= precoMedioAtual * qtdVendida;
                quantidade -= qtdVendida;

                totalInvestido = Math.max(totalInvestido, 0);
                quantidade = Math.max(quantidade, 0);
            }

        }
        return quantidade > 0 ? totalInvestido / quantidade : 0;
    }


    private void registrarOperacao(Carteira carteira, Ativo ativo,
                                   int quantidade, double precoUnitario, double taxa, String tipo) throws Exception {

        Operacao op = new Operacao();
        op.setAtivo(ativo);
        op.setData(LocalDate.now());
        op.setQuantidade(quantidade);
        op.setPrecoUnitario(precoUnitario);
        op.setTaxa(taxa);
        op.setTipo(tipo);
        op.setIdCarteira(carteira.getId());

        operacaoDAO.inserir(op);
    }


    public void comprarAtivo(int idInvestidor, int idAtivo,
                             int quantidade, double precoUnitario, double taxa) throws Exception {

        validarParametros(precoUnitario, quantidade);

        Carteira carteira = buscarCarteira(idInvestidor);
        Caixa caixa = buscarCaixa(idInvestidor);
        Ativo ativo = buscarAtivo(idAtivo);

        double custo = quantidade * precoUnitario + taxa;
        if (caixa.getSaldo() < custo) throw new IllegalStateException("Saldo insuficiente");

        caixa.removerSaldo(custo);
        caixaDAO.alterar(caixa);
        movimentacaoCaixaService.registrarMovimentacaoCaixa(idInvestidor,"COMPRA", -custo);

        registrarOperacao(carteira, ativo, quantidade, precoUnitario, taxa, "COMPRA");
    }

    public void venderAtivo(int idInvestidor, int idAtivo,
                            int quantidade, double precoUnitario, double taxa) throws Exception {

        validarParametros(precoUnitario, quantidade);

        Carteira carteira = buscarCarteira(idInvestidor);
        Caixa caixa = buscarCaixa(idInvestidor);
        Ativo ativo = buscarAtivo(idAtivo);

        int disponivel = calcularQuantidadeDisponivel(carteira, idAtivo);
        if (quantidade > disponivel) throw new IllegalStateException("Quantidade insuficiente");

        double valorVenda = quantidade * precoUnitario - taxa;

        caixa.adicionarSaldo(valorVenda);
        caixaDAO.alterar(caixa);
        movimentacaoCaixaService.registrarMovimentacaoCaixa(idInvestidor, "VENDA", valorVenda);


        registrarOperacao(carteira, ativo, quantidade, precoUnitario, taxa, "VENDA");
    }

    public void estornarOperacao(int idOperacao, int idAdministrador) throws Exception {
        Operacao op = operacaoDAO.buscar(idOperacao);
        if (op == null) throw new IllegalStateException("Operação não encontrada");
        if ("ESTORNO".equalsIgnoreCase(op.getTipo())) throw new IllegalStateException("Operação já estornada");

        Carteira carteira = buscarCarteira(op.getIdCarteira());
        Caixa caixa = buscarCaixa(carteira.getIdInvestidor());


        double valorOperacao = op.getQuantidade() * op.getPrecoUnitario()
                + ("COMPRA".equalsIgnoreCase(op.getTipo()) ? op.getTaxa() : -op.getTaxa());


        if ("COMPRA".equalsIgnoreCase(op.getTipo())) {
            caixa.adicionarSaldo(valorOperacao);
        } else if ("VENDA".equalsIgnoreCase(op.getTipo())) {
            if (caixa.getSaldo() < valorOperacao) throw new IllegalStateException("Saldo insuficiente para estorno");
            caixa.removerSaldo(valorOperacao);
        } else {
            throw new IllegalStateException("Tipo de operação não suportado para estorno");
        }

        caixaDAO.alterar(caixa);
        movimentacaoCaixaService.registrarMovimentacaoCaixa(carteira.getIdInvestidor(), "ESTORNO", valorOperacao);

        String inverso = "COMPRA".equalsIgnoreCase(op.getTipo()) ? "VENDA" : "COMPRA";
        registrarOperacao(carteira, op.getAtivo(), op.getQuantidade(), op.getPrecoUnitario(), op.getTaxa(), inverso);

        registrarOperacao(carteira, op.getAtivo(), op.getQuantidade(), op.getPrecoUnitario(), op.getTaxa(), "ESTORNO");
    }

    public List<Operacao> listarOperacoesPorInvestidor(int idInvestidor) throws Exception {
        Carteira carteira = buscarCarteira(idInvestidor);
        return operacaoDAO.buscarPorCarteira(carteira.getId());
    }

    public List<Operacao> listarOperacoesFiltradas(int idInvestidor, String filtro) throws Exception {

        Carteira carteira = buscarCarteira(idInvestidor);
        List<Operacao> todas = operacaoDAO.buscarPorCarteira(carteira.getId());

        if(filtro == null || filtro.isEmpty() || filtro.equals("TODAS")){
            return todas;
        }

        List<Operacao> filtradas = new ArrayList<>();
        for(Operacao op : todas){
            if(op.getTipo().equalsIgnoreCase(filtro)){
                filtradas.add(op);
            }
        }
        return filtradas;
    }
}
