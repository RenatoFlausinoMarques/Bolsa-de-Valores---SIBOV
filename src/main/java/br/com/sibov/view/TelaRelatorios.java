package br.com.sibov.view;

import br.com.sibov.model.MovimentacaoCaixa;
import br.com.sibov.model.Usuario;
import br.com.sibov.service.MovimentacaoCaixaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TelaRelatorios extends JFrame {

    private final Usuario usuarioLogado;
    private final MovimentacaoCaixaService movimentacaoCaixaService = new MovimentacaoCaixaService();

    private JTable tableHistorico;
    private JComboBox<String> cbOperacao;
    private JButton btnAplicar, btnVoltar;

    public TelaRelatorios(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        initComponents();
        carregarMovimentacoesCaixa(null);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Extrato");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(650, 650);
        setLayout(new BorderLayout());

        JPanel panelTopo = new JPanel();
        panelTopo.setBackground(new Color(0, 51, 102));
        JLabel lblTitulo = new JLabel("EXTRATO");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelTopo.add(lblTitulo);
        add(panelTopo, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(new BorderLayout());
        panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableHistorico = new JTable(new DefaultTableModel(
                new Object[]{"ID", "Nome", "Data", "Tipo", "Valor", "Saldo Atual"}, 0
        ));
        JScrollPane scrollTabela = new JScrollPane(tableHistorico);
        panelCentro.add(scrollTabela, BorderLayout.CENTER);

        JPanel panelFiltros = new JPanel();
        panelFiltros.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        panelFiltros.add(new JLabel("Filtrar por operação:"));

        cbOperacao = new JComboBox<>(new String[]{"Todas", "Compra", "Venda", "Depósito", "Provento", "Saque"});
        panelFiltros.add(cbOperacao);

        btnAplicar = new JButton("Aplicar");
        btnAplicar.setBackground(new Color(0, 51, 102));
        btnAplicar.setForeground(Color.WHITE);
        btnAplicar.addActionListener(e -> aplicarFiltro());
        panelFiltros.add(btnAplicar);

        panelCentro.add(panelFiltros, BorderLayout.SOUTH);

        add(panelCentro, BorderLayout.CENTER);

        btnVoltar = new JButton("Voltar");
        btnVoltar.addActionListener(e -> {
            new TelaPrincipal(usuarioLogado).setVisible(true);
            this.dispose();
        });
        add(btnVoltar, BorderLayout.SOUTH);
    }

    private void aplicarFiltro() {
        try {
            String filtroSelecionado = cbOperacao.getSelectedItem().toString();
            String filtro = switch (filtroSelecionado) {
                case "Venda" -> "VENDA";
                case "Compra" -> "COMPRA";
                case "Depósito" -> "DEPOSITO";
                case "Provento" -> "PROVENTO";
                case "Saque" -> "RETIRADA";
                default -> null;
            };
            carregarMovimentacoesCaixa(filtro);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao aplicar filtro: " + ex.getMessage());
        }
    }

    private void carregarMovimentacoesCaixa(String filtro) {
        try {
            List<MovimentacaoCaixa> todasMovimentacoes =
                    movimentacaoCaixaService.listarMovimentacoes(usuarioLogado.getId(), null);

            List<MovimentacaoCaixa> listaFiltrada = new ArrayList<>();
            for (MovimentacaoCaixa mov : todasMovimentacoes) {
                if (filtro == null || mov.getTipoMovimentacao().equalsIgnoreCase(filtro)) {
                    listaFiltrada.add(mov);
                }
            }

            listaFiltrada.sort((m1, m2) -> m1.getDataMovimentacao().compareTo(m2.getDataMovimentacao()));

            DefaultTableModel modelo = (DefaultTableModel) tableHistorico.getModel();
            modelo.setRowCount(0);
            for (MovimentacaoCaixa mov : listaFiltrada) {
                modelo.addRow(new Object[]{
                        mov.getId(),
                        usuarioLogado.getNome(),
                        mov.getDataMovimentacao(),
                        mov.getTipoMovimentacao(),
                        String.format("R$ %.2f", mov.getValor()),
                        String.format("R$ %.2f", mov.getSaldo())
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar movimentações: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
