/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.sibov.view;

import br.com.sibov.model.Ativo;
import br.com.sibov.model.Carteira;
import br.com.sibov.model.PosicaoAtivo;
import br.com.sibov.model.Usuario;
import br.com.sibov.service.*;

import javax.swing.*;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author Usuário
 */
public class TelaCompraVenda extends javax.swing.JFrame {
    private final OperacaoService operacaoService = new OperacaoService();
    private final CarteiraService carteiraService = new CarteiraService();
    private final CaixaService caixaService = new CaixaService();
    private final AtivoService ativoService = new AtivoService();

    private final Usuario usuarioLogado;
    private Carteira carteira;
    /**
     * Creates new form TelaCompraVenda
     */
    public TelaCompraVenda(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        initComponents();
        inicializarTela();
    }

    private void inicializarTela() {

        txtPrecoAtual.setText("0");
        txtQuantidade.setText("1");
        txtTotal.setText("0");
        txtQtdAtivos.setText("0");


        try {
            carteira = carteiraService.buscarCarteiraInvestidor(usuarioLogado.getId());

            cbAtivos.removeAllItems();

            List<Ativo> todosAtivos = ativoService.listarAtivos();

            List<PosicaoAtivo> posicaoCarteira = carteira != null
                    ? carteiraService.listarPosicaoCarteira(usuarioLogado.getId())
                    : List.of();

            for(Ativo ativo : todosAtivos) {
                cbAtivos.addItem(ativo.getId() + " _ " + ativo.getTicker() + " _ " + ativo.getPrecoAtual() );
            }

            jTextField1.setText(String.valueOf(caixaService.consultarSaldo(usuarioLogado.getId())));

;        }catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao inicializar a tela: "+ e.getMessage());
        }

        btnComprar.addActionListener(e -> comprar());
        btnVender.addActionListener(e -> {
            if (usuarioPodeVender()) {
                vender();
            }else {
                JOptionPane.showMessageDialog(null, "Você só pode vender ativos que possui na carteira!");
            }
        });
        btnVoltar.addActionListener(e -> this.dispose());
        cbAtivos.addActionListener(e -> atualizarPrecoAtual());
        txtQuantidade.addCaretListener(e ->atualizarTotal());
        btnDepositar.addActionListener(e -> depositar());
        btnSacar.addActionListener(e -> sacar());
    }


    private boolean usuarioPodeVender() {
        if(cbAtivos.getSelectedItem() == null){
            return false;
        }

        String selecionado = cbAtivos.getSelectedItem().toString();
        int idAtivoSelecionado = Integer.parseInt(selecionado.split("_")[0].trim());


        try {
            List<PosicaoAtivo> posicaoCarteira = carteiraService.listarPosicaoCarteira(usuarioLogado.getId());
            for(PosicaoAtivo p : posicaoCarteira) {
                if (p.getIdAtivo() == idAtivoSelecionado && p.getQuantidade() > 0) {
                    return true;
                }
            }
        }catch (Exception e) {
            return false;
        }
        return false;
    }

    private void atualizarPrecoAtual() {
        try {
            if(cbAtivos.getSelectedItem() != null){
                String item = cbAtivos.getSelectedItem().toString();
                int idAtivo = Integer.parseInt(item.split("_")[0].trim());

                Ativo ativo = ativoService.buscarAtivoPorId(idAtivo);
                txtPrecoAtual.setText(String.valueOf(ativo.getPrecoAtual()));

                int qtdCarteira = carteiraService.buscarQuantidadeAtivo(usuarioLogado.getId(), idAtivo);
                txtQtdAtivos.setText(String.valueOf(qtdCarteira));

                atualizarTotal();

            }
        } catch (Exception ex) {
            txtPrecoAtual.setText("0");
            txtTotal.setText("0");
            txtQtdAtivos.setText("0");
        }
    }

    private void atualizarTotal() {
        try {
            double preco = Double.parseDouble(txtPrecoAtual.getText().trim());
            int quantidade = Integer.parseInt(txtQuantidade.getText().trim());
            txtTotal.setText(String.valueOf(preco * quantidade));
        } catch (NumberFormatException ex) {
            txtTotal.setText("0");
        }
    }

    private void comprar() {
        try {
            if (cbAtivos.getSelectedItem() == null) {
                return;
            }
            String  item = cbAtivos.getSelectedItem().toString();
            int idAtivo = Integer.parseInt(item.split("_")[0].trim());
            int quantidade = Integer.parseInt(txtQuantidade.getText());
            double precoUnitario = Double.parseDouble(txtPrecoAtual.getText());
            double taxa = 0;

            if(quantidade <= 0){
                JOptionPane.showMessageDialog(null, "Informe uma quantidade Válida para comprar!");
                return;
            }

            operacaoService.comprarAtivo(usuarioLogado.getId(), idAtivo, quantidade,precoUnitario, taxa);

            JOptionPane.showMessageDialog(null, "Compra realizada com sucesso!");
            jTextField1.setText(String.valueOf(caixaService.consultarSaldo(usuarioLogado.getId())));
            atualizarPrecoAtual();
        }catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Erro ao comprar " + ex.getMessage());
        }
    }

    private void vender() {
        try {
            if (cbAtivos.getSelectedItem() == null) {
                return;
            }
            String  item = cbAtivos.getSelectedItem().toString();
            int idAtivo = Integer.parseInt(item.split("_")[0].trim());
            int quantidade = Integer.parseInt(txtQuantidade.getText());
            double precoUnitario = Double.parseDouble(txtPrecoAtual.getText());
            double taxa = 0;

            if(quantidade <= 0){
                JOptionPane.showMessageDialog(null, "Informe uma quantidade válida para vender!");
                return;
            }

            operacaoService.venderAtivo(usuarioLogado.getId(), idAtivo, quantidade, precoUnitario, taxa);

            JOptionPane.showMessageDialog(null, "Venda realizada com sucesso!");
            jTextField1.setText(String.valueOf(caixaService.consultarSaldo(usuarioLogado.getId())));
            atualizarTotal();
        }catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Erro ao vender " + ex.getMessage());
        }
    }

    public static void abrirTela(Usuario usuario) {
        java.awt.EventQueue.invokeLater(() -> new TelaCompraVenda(usuario).setVisible(true));
    }

    private void depositar() {
        try {
            String valorStr = JOptionPane.showInputDialog("Digite o valor para depositar: ");

            if (valorStr == null) {
                return;
            }

            double valor = Double.parseDouble(valorStr);

            if (valor <= 0) {
                JOptionPane.showMessageDialog(null, "Informe um valor válido!");
                return;
            }

            caixaService.depositar(usuarioLogado.getId(), valor);

            JOptionPane.showMessageDialog(null, "Depósito realizado com sucesso!");

            jTextField1.setText(String.valueOf(caixaService.consultarSaldo(usuarioLogado.getId())));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao depositar: " + e.getMessage());
        }
    }

    private void sacar() {
        try {
            String valorStr = JOptionPane.showInputDialog("Digite o valor para sacar: ");

            if(valorStr == null) {
                return;
            }

            double valor = Double.parseDouble(valorStr);

            if (valor <= 0) {
                JOptionPane.showMessageDialog(null, "Informe um valor válido!");
                return;
            }

            caixaService.sacar(usuarioLogado.getId(), valor);

            JOptionPane.showMessageDialog(null, "Saque realizado com sucesso!");
            jTextField1.setText(String.valueOf(caixaService.consultarSaldo(usuarioLogado.getId())));
        }catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Erro ao sacar " + ex.getMessage());
        }
    }




    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbAtivos = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtPrecoAtual = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtQuantidade = new javax.swing.JTextField();
        btnComprar = new javax.swing.JButton();
        btnVender = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        btnVoltar = new javax.swing.JButton();
        btnSacar = new javax.swing.JButton();
        btnDepositar = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        txtQtdAtivos = new javax.swing.JTextField();
        btnSugestao = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(650, 650));
        setMinimumSize(new java.awt.Dimension(650, 650));

        jPanel1.setBackground(new java.awt.Color(0, 51, 102));
        jPanel1.setMaximumSize(new java.awt.Dimension(650, 60));
        jPanel1.setMinimumSize(new java.awt.Dimension(650, 60));
        jPanel1.setPreferredSize(new java.awt.Dimension(650, 60));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("CAIXA");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 406, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        jPanel2.setMaximumSize(new java.awt.Dimension(600, 520));
        jPanel2.setMinimumSize(new java.awt.Dimension(600, 520));
        jPanel2.setPreferredSize(new java.awt.Dimension(600, 520));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 51, 102));
        jLabel2.setText("Selecione o ativo");

        cbAtivos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbAtivos.setMaximumSize(new java.awt.Dimension(500, 28));
        cbAtivos.setMinimumSize(new java.awt.Dimension(500, 28));
        cbAtivos.setPreferredSize(new java.awt.Dimension(500, 28));
        cbAtivos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbAtivosActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 51, 102));
        jLabel3.setText("Preço atual do ativo:");

        txtPrecoAtual.setText("jTextField1");
        txtPrecoAtual.setEnabled(false);
        txtPrecoAtual.setMaximumSize(new java.awt.Dimension(200, 28));
        txtPrecoAtual.setMinimumSize(new java.awt.Dimension(200, 28));
        txtPrecoAtual.setPreferredSize(new java.awt.Dimension(200, 28));
        txtPrecoAtual.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPrecoAtualActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 51, 102));
        jLabel4.setText("Qtd Ativos:");

        txtQuantidade.setText("...");
        txtQuantidade.setMaximumSize(new java.awt.Dimension(200, 28));
        txtQuantidade.setMinimumSize(new java.awt.Dimension(200, 28));
        txtQuantidade.setPreferredSize(new java.awt.Dimension(200, 28));

        btnComprar.setBackground(new java.awt.Color(10, 90, 46));
        btnComprar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnComprar.setForeground(new java.awt.Color(255, 255, 255));
        btnComprar.setText("Comprar");
        btnComprar.setBorderPainted(false);
        btnComprar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnComprar.setFocusPainted(false);
        btnComprar.setMaximumSize(new java.awt.Dimension(150, 35));
        btnComprar.setMinimumSize(new java.awt.Dimension(150, 35));
        btnComprar.setPreferredSize(new java.awt.Dimension(150, 35));

        btnVender.setBackground(new java.awt.Color(138, 17, 17));
        btnVender.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVender.setForeground(new java.awt.Color(255, 255, 255));
        btnVender.setText("Vender");
        btnVender.setBorderPainted(false);
        btnVender.setFocusPainted(false);
        btnVender.setMaximumSize(new java.awt.Dimension(150, 35));
        btnVender.setMinimumSize(new java.awt.Dimension(150, 35));
        btnVender.setPreferredSize(new java.awt.Dimension(150, 35));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 51, 102));
        jLabel5.setText("Total da Operação:");

        txtTotal.setText("jTextField1");
        txtTotal.setEnabled(false);
        txtTotal.setMaximumSize(new java.awt.Dimension(200, 28));
        txtTotal.setMinimumSize(new java.awt.Dimension(200, 28));
        txtTotal.setPreferredSize(new java.awt.Dimension(200, 28));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 51, 102));
        jLabel6.setText("Saldo Atual:");

        jTextField1.setText("jTextField1");
        jTextField1.setEnabled(false);
        jTextField1.setMaximumSize(new java.awt.Dimension(200, 28));
        jTextField1.setMinimumSize(new java.awt.Dimension(200, 28));
        jTextField1.setPreferredSize(new java.awt.Dimension(200, 28));

        btnVoltar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVoltar.setForeground(new java.awt.Color(0, 51, 102));
        btnVoltar.setText("Voltar");
        btnVoltar.setBorderPainted(false);
        btnVoltar.setContentAreaFilled(false);
        btnVoltar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVoltar.setFocusPainted(false);

        btnSacar.setBackground(new java.awt.Color(0, 51, 204));
        btnSacar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSacar.setForeground(new java.awt.Color(255, 255, 255));
        btnSacar.setText("Sacar");
        btnSacar.setBorderPainted(false);
        btnSacar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSacar.setFocusPainted(false);
        btnSacar.setPreferredSize(new java.awt.Dimension(84, 23));

        btnDepositar.setBackground(new java.awt.Color(0, 153, 153));
        btnDepositar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnDepositar.setForeground(new java.awt.Color(255, 255, 255));
        btnDepositar.setText("Depositar");
        btnDepositar.setBorderPainted(false);
        btnDepositar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDepositar.setFocusPainted(false);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 51, 102));
        jLabel8.setText("Quantidade:");

        txtQtdAtivos.setText("jTextField1");
        txtQtdAtivos.setEnabled(false);
        txtQtdAtivos.setMaximumSize(new java.awt.Dimension(200, 28));
        txtQtdAtivos.setMinimumSize(new java.awt.Dimension(200, 28));
        txtQtdAtivos.setPreferredSize(new java.awt.Dimension(200, 28));
        txtQtdAtivos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtQtdAtivosActionPerformed(evt);
            }
        });

        btnSugestao.setBackground(new java.awt.Color(0, 51, 102));
        btnSugestao.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSugestao.setForeground(new java.awt.Color(255, 255, 255));
        btnSugestao.setText("Sugestão de Ativos");
        btnSugestao.setBorderPainted(false);
        btnSugestao.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSugestao.setFocusPainted(false);
        btnSugestao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSugestaoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addComponent(btnSacar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnDepositar))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(btnComprar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 234, Short.MAX_VALUE)
                        .addComponent(btnVender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(40, 40, 40))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel8))
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtQuantidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addGap(62, 62, 62)
                                        .addComponent(txtQtdAtivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtPrecoAtual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(cbAtivos, 0, 0, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnSugestao))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnVoltar)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(btnSugestao))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbAtivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtPrecoAtual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtQtdAtivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtQuantidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnComprar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(75, 75, 75)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSacar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDepositar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 80, Short.MAX_VALUE)
                .addComponent(btnVoltar)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(21, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 40, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbAtivosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbAtivosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbAtivosActionPerformed

    private void txtPrecoAtualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecoAtualActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecoAtualActionPerformed

    private void txtQtdAtivosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtQtdAtivosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtQtdAtivosActionPerformed

    private void btnSugestaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSugestaoActionPerformed
        // TODO add your handling code here:

        try {
            AtivoService ativoService = new AtivoService();

            int quantidade = 5;
            List<Ativo> recomendados = ativoService.recomendarAtivos(quantidade);

            if (recomendados.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhuma Ativo Encontrado!");
                return;
            }

            StringBuilder sb = new StringBuilder("Recomendações de ativos\n\n");

            for (Ativo a : recomendados) {
                sb.append("Ticker: ").append(a.getTicker()).append("\n")
                        .append("Crescimento: ")
                        .append(String.format("%.2f", a.getCrescimentoPercentual()))
                        .append("%\n")
                        .append("---------------------------\n");
            }

            JOptionPane.showMessageDialog(this, sb.toString(),
                    "Sugestões de Ativos", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao gerar recomendações: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnSugestaoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(TelaCompraVenda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TelaCompraVenda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TelaCompraVenda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TelaCompraVenda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                //new TelaCompraVenda().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnComprar;
    private javax.swing.JButton btnDepositar;
    private javax.swing.JButton btnSacar;
    private javax.swing.JButton btnSugestao;
    private javax.swing.JButton btnVender;
    private javax.swing.JButton btnVoltar;
    private javax.swing.JComboBox<String> cbAtivos;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField txtPrecoAtual;
    private javax.swing.JTextField txtQtdAtivos;
    private javax.swing.JTextField txtQuantidade;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
