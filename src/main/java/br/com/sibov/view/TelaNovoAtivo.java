/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.sibov.view;

import br.com.sibov.model.Acao;
import br.com.sibov.model.Ativo;
import br.com.sibov.model.FII;
import br.com.sibov.model.TipoAtivo;
import br.com.sibov.service.AcaoService;
import br.com.sibov.service.AtivoService;
import br.com.sibov.service.FIIService;

import javax.swing.*;

import static br.com.sibov.model.TipoAtivo.ACAO;
import static br.com.sibov.model.TipoAtivo.FII;

/**
 *
 * @author Usuário
 */
public class TelaNovoAtivo extends javax.swing.JFrame {

    private TelaAtivos telaAtivos;
    private TipoAtivo tipoAtivo;
    private Ativo ativoExistente;


    /**
     * Creates new form TelaNovoAtivo
     */
    public TelaNovoAtivo(TelaAtivos telaAtivos, Ativo ativoExistente) {
        this.telaAtivos = telaAtivos;
        initComponents();
        setSize(650, 650);
        setResizable(false);
        setLocationRelativeTo(null);

        if (ativoExistente != null) {

            this.ativoExistente = ativoExistente;
            txtTicker.setText(ativoExistente.getTicker());
            txtTicker.setEditable(false);
            txtSetor.setText(ativoExistente.getSetor());
            txtPrecoAtual.setText(String.valueOf(ativoExistente.getPrecoAtual()));
            txtCrescimento.setText(String.valueOf(ativoExistente.getCrescimentoPercentual()));

            if (ativoExistente instanceof Acao) {
                this.tipoAtivo = TipoAtivo.ACAO;
                txtEmpresa.setText(((Acao) ativoExistente).getEmpresa());
            } else if (ativoExistente instanceof FII) {
                this.tipoAtivo = TipoAtivo.FII;
                txtEmpresa.setText(((FII) ativoExistente).getTipoFundo());
            } else {
                JOptionPane.showMessageDialog(this, "Tipo de ativo desconhecido!");
                this.dispose();
                return;
            }

        } else {
            txtTicker.setText("");
            txtEmpresa.setText("");
            txtSetor.setText("");
            txtPrecoAtual.setText("");
            txtCrescimento.setText("");
        }

        btnSalvarNovoAtivo.addActionListener(e -> salvarAtivo());
        btnCancelarNovoAtivo.addActionListener(e -> this.dispose());
    }



    public TelaNovoAtivo(TelaAtivos telaAtivos, TipoAtivo tipoAtivo) {
        this(telaAtivos, (Ativo) null);
        this.tipoAtivo = tipoAtivo;
    }

    private void salvarAtivo() {
        try {

            String ticker = txtTicker.getText().trim();
            String empresaOuFundo = txtEmpresa.getText().trim();
            String setor = txtSetor.getText().trim();
            double precoAtual = Double.parseDouble(txtPrecoAtual.getText().trim());
            double crescimento = Double.parseDouble(txtCrescimento.getText().trim());

            Ativo ativo;

            if (ativoExistente != null) {

                ativo = ativoExistente;
                ativo.setSetor(setor);
                ativo.setPrecoAtual(precoAtual);
                ativo.setCrescimentoPercentual(crescimento);

                if (ativo instanceof Acao acao) {
                    acao.setEmpresa(empresaOuFundo);
                } else if (ativo instanceof FII fii) {
                    fii.setTipoFundo(empresaOuFundo);
                }

            } else {

                if (tipoAtivo == TipoAtivo.ACAO) {
                    Acao acao = new Acao();
                    acao.setTicker(ticker);
                    acao.setEmpresa(empresaOuFundo);
                    acao.setSetor(setor);
                    acao.setPrecoAtual(precoAtual);
                    acao.setCrescimentoPercentual(crescimento);
                    ativo = acao;
                } else if (tipoAtivo == TipoAtivo.FII) {
                    FII fii = new FII();
                    fii.setTicker(ticker);
                    fii.setTipoFundo(empresaOuFundo);
                    fii.setSetor(setor);
                    fii.setPrecoAtual(precoAtual);
                    fii.setCrescimentoPercentual(crescimento);
                    ativo = fii;
                } else {
                    JOptionPane.showMessageDialog(this, "Tipo de ativo inválido!");
                    return;
                }
            }


            AtivoService ativoService = new AtivoService();

            if (ativoExistente != null) {
                ativoService.atualizarAtivo(ativo);
                JOptionPane.showMessageDialog(this, "Ativo atualizado com sucesso!");
            } else {
                if (ativo instanceof Acao) {
                    new AcaoService().cadastrarAcao((Acao) ativo);
                } else if (ativo instanceof FII) {
                    new FIIService().cadastrarFII((FII) ativo);
                }
                JOptionPane.showMessageDialog(this, "Ativo cadastrado com sucesso!");
            }

            telaAtivos.carregarTabelaAtivos();
            this.dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Digite valores numéricos válidos para preço e crescimento!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar ativo: " + e.getMessage());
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
        txtTicker = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtEmpresa = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtSetor = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtPrecoAtual = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtCrescimento = new javax.swing.JTextField();
        btnSalvarNovoAtivo = new javax.swing.JButton();
        btnCancelarNovoAtivo = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(650, 650));
        setMinimumSize(new java.awt.Dimension(650, 650));
        setPreferredSize(new java.awt.Dimension(650, 650));

        jPanel1.setBackground(new java.awt.Color(0, 51, 102));
        jPanel1.setAlignmentX(0.0F);
        jPanel1.setAlignmentY(0.0F);
        jPanel1.setMaximumSize(new java.awt.Dimension(650, 60));
        jPanel1.setMinimumSize(new java.awt.Dimension(650, 60));
        jPanel1.setPreferredSize(new java.awt.Dimension(650, 60));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("NOVO ATIVO");
        jLabel1.setAlignmentX(20.0F);
        jLabel1.setAlignmentY(18.0F);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(283, 283, 283)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        jPanel2.setAlignmentX(250.0F);
        jPanel2.setAlignmentY(100.0F);
        jPanel2.setPreferredSize(new java.awt.Dimension(600, 400));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 51, 102));
        jLabel2.setText("Ticker");
        jLabel2.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);

        txtTicker.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTicker.setForeground(new java.awt.Color(0, 51, 102));
        txtTicker.setText("...");
        txtTicker.setMaximumSize(new java.awt.Dimension(200, 28));
        txtTicker.setMinimumSize(new java.awt.Dimension(200, 28));
        txtTicker.setPreferredSize(new java.awt.Dimension(200, 28));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 51, 102));
        jLabel3.setText("Empresa");

        txtEmpresa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmpresa.setForeground(new java.awt.Color(0, 51, 102));
        txtEmpresa.setText("...");
        txtEmpresa.setMaximumSize(new java.awt.Dimension(200, 28));
        txtEmpresa.setMinimumSize(new java.awt.Dimension(200, 28));
        txtEmpresa.setPreferredSize(new java.awt.Dimension(200, 28));
        txtEmpresa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEmpresaActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 51, 102));
        jLabel4.setText("Setor");

        txtSetor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSetor.setForeground(new java.awt.Color(0, 51, 102));
        txtSetor.setText("...");
        txtSetor.setMaximumSize(new java.awt.Dimension(200, 28));
        txtSetor.setMinimumSize(new java.awt.Dimension(200, 28));
        txtSetor.setPreferredSize(new java.awt.Dimension(200, 28));
        txtSetor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSetorActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 51, 102));
        jLabel5.setText("Preço Atual");

        txtPrecoAtual.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPrecoAtual.setForeground(new java.awt.Color(0, 51, 102));
        txtPrecoAtual.setText("...");
        txtPrecoAtual.setMaximumSize(new java.awt.Dimension(200, 28));
        txtPrecoAtual.setMinimumSize(new java.awt.Dimension(200, 28));
        txtPrecoAtual.setPreferredSize(new java.awt.Dimension(200, 28));
        txtPrecoAtual.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPrecoAtualActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 51, 102));
        jLabel6.setText("Crescimento (%)");

        txtCrescimento.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCrescimento.setForeground(new java.awt.Color(0, 51, 102));
        txtCrescimento.setText("...");
        txtCrescimento.setMaximumSize(new java.awt.Dimension(200, 28));
        txtCrescimento.setMinimumSize(new java.awt.Dimension(200, 28));
        txtCrescimento.setPreferredSize(new java.awt.Dimension(200, 28));
        txtCrescimento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCrescimentoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(txtTicker, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txtEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(txtSetor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(txtPrecoAtual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(txtCrescimento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(392, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtTicker, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtSetor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtPrecoAtual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtCrescimento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(44, Short.MAX_VALUE))
        );

        btnSalvarNovoAtivo.setBackground(new java.awt.Color(0, 51, 102));
        btnSalvarNovoAtivo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSalvarNovoAtivo.setForeground(new java.awt.Color(255, 255, 255));
        btnSalvarNovoAtivo.setText("Salvar");
        btnSalvarNovoAtivo.setBorderPainted(false);
        btnSalvarNovoAtivo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSalvarNovoAtivo.setFocusPainted(false);
        btnSalvarNovoAtivo.setMaximumSize(new java.awt.Dimension(100, 35));
        btnSalvarNovoAtivo.setMinimumSize(new java.awt.Dimension(100, 35));
        btnSalvarNovoAtivo.setPreferredSize(new java.awt.Dimension(100, 35));

        btnCancelarNovoAtivo.setBackground(new java.awt.Color(255, 51, 51));
        btnCancelarNovoAtivo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCancelarNovoAtivo.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarNovoAtivo.setText("Cancelar");
        btnCancelarNovoAtivo.setBorderPainted(false);
        btnCancelarNovoAtivo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelarNovoAtivo.setFocusPainted(false);
        btnCancelarNovoAtivo.setMaximumSize(new java.awt.Dimension(100, 35));
        btnCancelarNovoAtivo.setMinimumSize(new java.awt.Dimension(100, 35));
        btnCancelarNovoAtivo.setPreferredSize(new java.awt.Dimension(100, 35));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSalvarNovoAtivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCancelarNovoAtivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSalvarNovoAtivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelarNovoAtivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtEmpresaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmpresaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEmpresaActionPerformed

    private void txtSetorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSetorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSetorActionPerformed

    private void txtPrecoAtualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecoAtualActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecoAtualActionPerformed

    private void txtCrescimentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCrescimentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCrescimentoActionPerformed

    /**
     * @param args the command line arguments
     */


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelarNovoAtivo;
    private javax.swing.JButton btnSalvarNovoAtivo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField txtCrescimento;
    private javax.swing.JTextField txtEmpresa;
    private javax.swing.JTextField txtPrecoAtual;
    private javax.swing.JTextField txtSetor;
    private javax.swing.JTextField txtTicker;
    // End of variables declaration//GEN-END:variables
}
