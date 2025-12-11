package br.com.sibov.view;

import br.com.sibov.model.Usuario;
import javax.swing.*;

/**
 * Tela principal do sistema.
 * Exibe diferentes opções dependendo do tipo de usuário.
 */
public class TelaPrincipal extends JFrame {

    private final Usuario usuarioLogado;

    public TelaPrincipal() {
        JOptionPane.showMessageDialog(null, "Abra pelo login!");
        dispose();
        this.usuarioLogado = null;
    }

    public TelaPrincipal(Usuario usuario) {
        this.usuarioLogado = usuario;
        initComponents();
        configurarTelaPorTipo();
        configurarBotoes();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void configurarTelaPorTipo() {
        if (usuarioLogado != null) {

            jLabel3.setText("Bem-vindo, " + usuarioLogado.getNome());

            boolean isAdmin = "ADMINISTRADOR".equals(usuarioLogado.getTipo().toString());
            btnCarteira.setVisible(!isAdmin);
            btnComprarVender.setVisible(!isAdmin);

            btnRelatorioAdm.setVisible(isAdmin);
        }
    }

    private void configurarBotoes() {
        btnCarteira.addActionListener(e -> abrirTela(new TelaCarteira1(usuarioLogado)));
        btnComprarVender.addActionListener(e -> abrirTela(new TelaCompraVenda(usuarioLogado)));
        btnExtrato.addActionListener(e -> abrirTela(new TelaRelatorios(usuarioLogado)));
        btnAtivos.addActionListener(e -> abrirTela(new TelaAtivos(usuarioLogado)));
        btnRelatorioAdm.addActionListener(e -> abrirTela(new TelaRelatorioAdm(usuarioLogado)));
        btnSair.addActionListener(e -> {
            dispose();
            new TelaLogin().setVisible(true);
        });
    }

    private void abrirTela(JFrame tela) {
        tela.setVisible(true);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btnCarteira = new javax.swing.JButton();
        btnAtivos = new javax.swing.JButton();
        btnComprarVender = new javax.swing.JButton();
        btnExtrato = new javax.swing.JButton();
        btnRelatorioAdm = new javax.swing.JButton();
        btnSair = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(650, 650);

        jPanel1.setBackground(new java.awt.Color(0, 51, 102));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 26));
        jLabel1.setForeground(java.awt.Color.WHITE);
        jLabel1.setText("Bolsa de Valores");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 16));
        jLabel2.setForeground(java.awt.Color.WHITE);
        jLabel2.setText("Sistema de Gerenciamento de Ações ");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14));
        jLabel3.setForeground(java.awt.Color.WHITE);
        jLabel3.setText("Bem-vindo, Usuário");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel2)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel1)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 315, Short.MAX_VALUE)
                                                .addComponent(jLabel3)))
                                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel1)
                                        .addComponent(jLabel3))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel2)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(225, 229, 235));
        jPanel2.setBackground(new java.awt.Color(225, 229, 235));
        jPanel2.setLayout(new java.awt.GridLayout(6, 1, 5, 5));

        criarBotao(btnCarteira, "Carteira");
        criarBotao(btnAtivos, "Ativos");
        criarBotao(btnComprarVender, "Caixa");
        criarBotao(btnExtrato, "Extrato");
        criarBotao(btnRelatorioAdm, "Relatório");
        criarBotao(btnSair, "Sair");

        jPanel3.add(jPanel2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }

    private void criarBotao(JButton botao, String texto) {
        botao.setFont(new java.awt.Font("Segoe UI", 0, 16));
        botao.setForeground(new java.awt.Color(0, 51, 102));
        botao.setText(texto);
        botao.setBorderPainted(false);
        botao.setContentAreaFilled(false);
        botao.setFocusPainted(false);
        jPanel2.add(botao);
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }

    // Variables declaration
    private javax.swing.JButton btnAtivos;
    private javax.swing.JButton btnCarteira;
    private javax.swing.JButton btnComprarVender;
    private javax.swing.JButton btnExtrato;
    private javax.swing.JButton btnRelatorioAdm;
    private javax.swing.JButton btnSair;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
}
