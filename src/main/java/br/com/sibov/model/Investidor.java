package br.com.sibov.model;

public class Investidor extends Usuario {

    private Carteira carteira;
    private Caixa caixa;

    public Investidor() {
        super();
        this.setTipo(TipoUsuario.INVESTIDOR);
        this.carteira = new Carteira();
        this.caixa = new Caixa();
    }

    public Investidor(int id, String nome, String email, String senha, Carteira carteira, Caixa caixa) {
        super(id, nome, email, senha, TipoUsuario.INVESTIDOR);
        this.carteira = carteira;
        this.caixa = caixa;
    }

    public Carteira getCarteira() {
        return carteira;
    }

    public void setCarteira(Carteira carteira) {
        this.carteira = carteira;
    }

    public Caixa getCaixa() {
        return caixa;
    }

    public void setCaixa(Caixa caixa) {
        this.caixa = caixa;
    }
}
