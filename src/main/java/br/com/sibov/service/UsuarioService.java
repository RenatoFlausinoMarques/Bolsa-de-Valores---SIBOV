package br.com.sibov.service;

import br.com.sibov.dao.AdministradorDAO;
import br.com.sibov.dao.InvestidorDAO;
import br.com.sibov.model.Administrador;
import br.com.sibov.model.Investidor;
import br.com.sibov.model.Usuario;

import java.util.List;

public class UsuarioService {
    private final InvestidorDAO investidorDAO = new InvestidorDAO();
    private final AdministradorDAO administradorDAO = new AdministradorDAO();

    public Usuario loginInvestidor(String email, String senha) throws Exception {
        Investidor inv = (Investidor) investidorDAO.logar(email, senha);
        if(inv==null){
            throw new Exception("Email ou senha inválidos!");
        }
        return inv;
    }

    public Administrador loginAdministrador(String email, String senha) throws Exception {
        Administrador adm = (Administrador) administradorDAO.logar(email, senha);
        if(adm == null) {
            throw new Exception("Email ou senha inválidos!");
        }
        return adm;
    }
}
