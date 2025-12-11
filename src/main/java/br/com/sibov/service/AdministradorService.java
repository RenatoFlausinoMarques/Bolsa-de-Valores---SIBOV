package br.com.sibov.service;

import br.com.sibov.dao.AdministradorDAO;
import br.com.sibov.model.Administrador;
import br.com.sibov.model.Ativo;

import java.util.ArrayList;
import java.util.List;

public class AdministradorService {
    private final AdministradorDAO administradorDAO = new AdministradorDAO();
    private final HistoricoService historicoService = new HistoricoService();
    private final OperacaoService operacaoService = new OperacaoService();
    private final AtivoService ativoService = new AtivoService();

    public void criarAdministrador(Administrador administrador) throws Exception {
        if (administrador.getNome() == null || administrador.getNome().isBlank())
            throw new Exception("Nome obrigatório!");

        if (administrador.getEmail() == null || administrador.getEmail().isBlank())
            throw new Exception("Email obrigatório!");

        administradorDAO.inserir(administrador);
    }

    public void atualizarAdministrador(Administrador administrador) throws Exception {
        administradorDAO.alterar(administrador);
    }

    public void desativarAdministrador(int id) throws Exception {
        administradorDAO.deletar(id);
    }

    public Administrador getAdministrador(int id) throws Exception {
        return administradorDAO.buscar(id);
    }

    public ArrayList<Administrador> getAdministradores() throws Exception {
        return administradorDAO.buscarTodos();
    }

    public void estornarOperacao(int idOperacao, int idAdministrador) throws Exception {
        operacaoService.estornarOperacao(idOperacao, idAdministrador);
    }
    public void atualizarAtivo(Ativo ativo, int idAdministrador) throws Exception {
        if (idAdministrador <= 0)
            throw new Exception("Administrador inválido!");

        ativoService.atualizarAtivo(ativo);
    }
}
