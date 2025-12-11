package br.com.sibov.view;

import br.com.sibov.model.*;
import br.com.sibov.service.AtivoService;
import br.com.sibov.service.ProventoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TelaProvent extends JFrame {

    private final ProventoService proventoService = new ProventoService();
    private final AtivoService ativoService = new AtivoService();
    private final Usuario usuarioLogado;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TelaProvent(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        initComponents();

        txtId.setText("");
        txtAtivo.setText("");
        txtTipo.setText("");
        txtValor.setText("");
        txtData.setText("");
        txtStatus.setText("");

        atualizarTabela();

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                preencherCamposDaTabela();
            }
        });
    }

    private void atualizarTabela() {
        try {
            ArrayList<Provento> proventos = proventoService.listarTodosProventos();
            DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
            model.setRowCount(0);

            for (Provento p : proventos) {
                model.addRow(new Object[]{
                        p.getId(),
                        p.getAtivo().getTicker(),
                        p.getTipo(),
                        p.getValorPorCota(),
                        p.getDataPagamento(),
                        p.getStatus()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar tabela: " + e.getMessage());
        }
    }

    private void preencherCamposDaTabela() {
        int linha = jTable1.getSelectedRow();
        if (linha >= 0) {
            txtId.setText(jTable1.getValueAt(linha, 0).toString());
            txtAtivo.setText(jTable1.getValueAt(linha, 1).toString());
            txtTipo.setText(jTable1.getValueAt(linha, 2).toString());
            txtValor.setText(jTable1.getValueAt(linha, 3).toString());
            txtData.setText(jTable1.getValueAt(linha, 4).toString());
            txtStatus.setText(jTable1.getValueAt(linha, 5).toString());
        }
    }

    private void cadastrarProvento() {
        try {
            String ticker = txtAtivo.getText().trim();
            Ativo ativo = ativoService.buscarPorTicker(ticker);
            if (ativo == null) {
                JOptionPane.showMessageDialog(this, "Ativo não encontrado: " + ticker);
                return;
            }

            Provento p = new Provento();
            p.setAtivo(ativo);
            p.setTipo(txtTipo.getText().trim());
            p.setValorPorCota(Double.parseDouble(txtValor.getText().trim()));
            p.setDataPagamento(LocalDate.parse(txtData.getText().trim(), dtf));
            p.setStatus("PENDENTE");

            proventoService.cadastrarProvento(p);
            JOptionPane.showMessageDialog(this, "Provento cadastrado com sucesso!");
            atualizarTabela();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor inválido: " + txtValor.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar provento: " + e.getMessage());
        }
    }

    private Provento getProventoSelecionado() throws Exception {
        int linha = jTable1.getSelectedRow();
        if (linha == -1) {
            throw new IllegalArgumentException("Selecione um provento na tabela.");
        }

        int id = (int) jTable1.getValueAt(linha, 0);
        return proventoService.buscarProvento(id);
    }

    private void processarProvento() {
        try {
            Provento p = getProventoSelecionado();

            if (p == null) {
                JOptionPane.showMessageDialog(this, "Nenhum provento selecionado.");
                return;
            }

            if (!"PENDENTE".equalsIgnoreCase(p.getStatus())) {
                JOptionPane.showMessageDialog(this, "Provento já processado ou estornado.");
                return;
            }

            proventoService.processarProvento(p);

            atualizarTabela();

            JOptionPane.showMessageDialog(this, "Provento processado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao processar provento: " + e.getMessage());
        }
    }


    private void estornarProvento() {
        try {
            Provento p = getProventoSelecionado();

            if (!"PROCESSADO".equalsIgnoreCase(p.getStatus())) {
                JOptionPane.showMessageDialog(this, "Somente proventos processados podem ser estornados.");
                return;
            }

            proventoService.estornarProvento(p);

            atualizarTabela();
            JOptionPane.showMessageDialog(this, "Provento estornado com sucesso!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao estornar provento: " + e.getMessage());
        }
    }




    private void voltar() {
        this.dispose();
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new JPanel();
        jPanel2 = new JPanel();
        jLabel1 = new JLabel();
        jLabel2 = new JLabel();
        txtId = new JTextField();
        jLabel3 = new JLabel();
        txtAtivo = new JTextField();
        jLabel4 = new JLabel();
        txtTipo = new JTextField();
        jLabel5 = new JLabel();
        txtValor = new JTextField();
        jLabel6 = new JLabel();
        txtData = new JTextField();
        jLabel7 = new JLabel();
        txtStatus = new JTextField();
        jPanel3 = new JPanel();
        btnProcessar = new JButton();
        btnExtornar = new JButton();
        btnAtualizar = new JButton();
        btnCadastrar = new JButton();
        jScrollPane1 = new JScrollPane();
        jTable1 = new JTable();
        btnVoltar = new JButton();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new Color(255, 255, 255));
        jPanel1.setPreferredSize(new Dimension(650, 650));

        jPanel2.setBackground(new Color(0, 51, 102));
        jPanel2.setPreferredSize(new Dimension(650, 70));

        jLabel1.setFont(new Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setForeground(new Color(255, 255, 255));
        jLabel1.setText("GERENCIAMENTO DE PROVENTOS");

        GroupLayout jPanel2Layout = new GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(154, 154, 154))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        jLabel2.setFont(new Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new Color(0, 51, 102));
        jLabel2.setText("ID:");

        txtId.setText("jTextField1");
        txtId.setEnabled(false);
        txtId.setPreferredSize(new Dimension(120, 25));
        txtId.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                txtIdActionPerformed(evt);
            }
        });

        jLabel3.setFont(new Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setForeground(new Color(0, 51, 102));
        jLabel3.setText("Ativo:");

        txtAtivo.setText("jTextField1");
        txtAtivo.setPreferredSize(new Dimension(120, 25));
        txtAtivo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                txtAtivoActionPerformed(evt);
            }
        });

        jLabel4.setFont(new Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setForeground(new Color(0, 51, 102));
        jLabel4.setText("Tipo:");

        txtTipo.setText("jTextField1");
        txtTipo.setPreferredSize(new Dimension(120, 25));
        txtTipo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                txtTipoActionPerformed(evt);
            }
        });

        jLabel5.setFont(new Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setForeground(new Color(0, 51, 102));
        jLabel5.setText("Valor por Cota:");

        txtValor.setText("jTextField1");
        txtValor.setPreferredSize(new Dimension(120, 25));
        txtValor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                txtValorActionPerformed(evt);
            }
        });

        jLabel6.setFont(new Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setForeground(new Color(0, 51, 102));
        jLabel6.setText("Data Pagamento:");

        txtData.setText("jTextField1");
        txtData.setPreferredSize(new Dimension(120, 25));
        txtData.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                txtDataActionPerformed(evt);
            }
        });

        jLabel7.setFont(new Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setForeground(new Color(0, 51, 102));
        jLabel7.setText("Status:");

        txtStatus.setText("jTextField1");
        txtStatus.setPreferredSize(new Dimension(120, 25));
        txtStatus.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                txtStatusActionPerformed(evt);
            }
        });

        jPanel3.setBackground(new Color(204, 204, 204));
        jPanel3.setPreferredSize(new Dimension(650, 70));

        btnProcessar.setBackground(new Color(0, 102, 51));
        btnProcessar.setFont(new Font("Segoe UI", 1, 14)); // NOI18N
        btnProcessar.setForeground(new Color(255, 255, 255));
        btnProcessar.setText("Processar");
        btnProcessar.setBorderPainted(false);
        btnProcessar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnProcessar.setFocusPainted(false);
        btnProcessar.setPreferredSize(new Dimension(100, 27));
        btnProcessar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnProcessarActionPerformed(evt);
            }
        });

        btnExtornar.setBackground(new Color(204, 0, 0));
        btnExtornar.setFont(new Font("Segoe UI", 1, 14)); // NOI18N
        btnExtornar.setForeground(new Color(255, 255, 255));
        btnExtornar.setText("Extornar");
        btnExtornar.setBorderPainted(false);
        btnExtornar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExtornar.setFocusPainted(false);
        btnExtornar.setPreferredSize(new Dimension(100, 27));
        btnExtornar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnExtornarActionPerformed(evt);
            }
        });

        btnAtualizar.setBackground(new Color(0, 51, 102));
        btnAtualizar.setFont(new Font("Segoe UI", 1, 14)); // NOI18N
        btnAtualizar.setForeground(new Color(255, 255, 255));
        btnAtualizar.setText("Atualizar Lista");
        btnAtualizar.setBorderPainted(false);
        btnAtualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAtualizar.setFocusPainted(false);
        btnAtualizar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnAtualizarActionPerformed(evt);
            }
        });

        btnCadastrar.setBackground(new Color(204, 102, 0));
        btnCadastrar.setFont(new Font("Segoe UI", 1, 14)); // NOI18N
        btnCadastrar.setForeground(new Color(255, 255, 255));
        btnCadastrar.setText("Cadastrar");
        btnCadastrar.setBorderPainted(false);
        btnCadastrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCadastrar.setFocusPainted(false);
        btnCadastrar.setPreferredSize(new Dimension(100, 27));
        btnCadastrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnCadastrarActionPerformed(evt);
            }
        });

        GroupLayout jPanel3Layout = new GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addComponent(btnCadastrar, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnProcessar, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49)
                .addComponent(btnExtornar, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(btnAtualizar)
                .addGap(30, 30, 30))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel3Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btnProcessar, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExtornar, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAtualizar)
                    .addComponent(btnCadastrar, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jScrollPane1.setBackground(new Color(204, 204, 204));
        jScrollPane1.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        jScrollPane1.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        jTable1.setBackground(new Color(204, 204, 204));
        jTable1.setModel(new DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "ATIVO", "TIPO", "VALOR", "DATA", "STATUS"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        btnVoltar.setBackground(new Color(0, 51, 102));
        btnVoltar.setFont(new Font("Segoe UI", 1, 14)); // NOI18N
        btnVoltar.setForeground(new Color(0, 51, 102));
        btnVoltar.setText("Voltar");
        btnVoltar.setBorderPainted(false);
        btnVoltar.setContentAreaFilled(false);
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoltar.setFocusPainted(false);
        btnVoltar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnVoltarActionPerformed(evt);
            }
        });

        GroupLayout jPanel1Layout = new GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtValor, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel2)
                                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtId, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel3)
                                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtAtivo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel4)
                                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtTipo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(425, 425, 425))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtData, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(412, 412, 412))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtStatus, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(477, 477, 477))))
            .addGroup(GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnVoltar)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtId, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtAtivo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtTipo, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtValor, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtData, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtStatus, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, GroupLayout.PREFERRED_SIZE, 236, GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                .addComponent(btnVoltar)
                .addContainerGap())
        );

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(122, 122, 122)
                .addComponent(jPanel1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addContainerGap(748, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(70, 70, 70)
                .addComponent(jPanel1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addContainerGap(167, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtIdActionPerformed(ActionEvent evt) {//GEN-FIRST:event_txtIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdActionPerformed

    private void txtAtivoActionPerformed(ActionEvent evt) {//GEN-FIRST:event_txtAtivoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAtivoActionPerformed

    private void txtTipoActionPerformed(ActionEvent evt) {//GEN-FIRST:event_txtTipoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTipoActionPerformed

    private void txtValorActionPerformed(ActionEvent evt) {//GEN-FIRST:event_txtValorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtValorActionPerformed

    private void txtDataActionPerformed(ActionEvent evt) {//GEN-FIRST:event_txtDataActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDataActionPerformed

    private void txtStatusActionPerformed(ActionEvent evt) {//GEN-FIRST:event_txtStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStatusActionPerformed

    private void btnAtualizarActionPerformed(ActionEvent evt) {//GEN-FIRST:event_btnAtualizarActionPerformed
        // TODO add your handling code here:
        atualizarTabela();
    }//GEN-LAST:event_btnAtualizarActionPerformed

    private void btnVoltarActionPerformed(ActionEvent evt) {//GEN-FIRST:event_btnVoltarActionPerformed
        // TODO add your handling code here:
        voltar();

    }//GEN-LAST:event_btnVoltarActionPerformed

    private void btnProcessarActionPerformed(ActionEvent evt) {//GEN-FIRST:event_btnProcessarActionPerformed
        // TODO add your handling code here:
        processarProvento();

    }//GEN-LAST:event_btnProcessarActionPerformed

    private void btnExtornarActionPerformed(ActionEvent evt) {//GEN-FIRST:event_btnExtornarActionPerformed
        // TODO add your handling code here:
        estornarProvento();
    }//GEN-LAST:event_btnExtornarActionPerformed

    private void btnCadastrarActionPerformed(ActionEvent evt) {//GEN-FIRST:event_btnCadastrarActionPerformed
        // TODO add your handling code here:
        cadastrarProvento();

    }//GEN-LAST:event_btnCadastrarActionPerformed

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnAtualizar;
    private JButton btnCadastrar;
    private JButton btnExtornar;
    private JButton btnProcessar;
    private JButton btnVoltar;
    private JLabel jLabel1;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JLabel jLabel5;
    private JLabel jLabel6;
    private JLabel jLabel7;
    private JPanel jPanel1;
    private JPanel jPanel2;
    private JPanel jPanel3;
    private JScrollPane jScrollPane1;
    private JTable jTable1;
    private JTextField txtAtivo;
    private JTextField txtData;
    private JTextField txtId;
    private JTextField txtStatus;
    private JTextField txtTipo;
    private JTextField txtValor;
    // End of variables declaration//GEN-END:variables
}
