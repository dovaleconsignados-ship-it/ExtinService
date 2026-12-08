package br.com.extinservice.view;

import br.com.extinservice.dao.ExtintorDAO;
import br.com.extinservice.model.Extintor;
import br.com.extinservice.util.Datas;
import br.com.extinservice.util.Mensagens;
import br.com.extinservice.util.Sessao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Aba de extintores: cadastro, edicao, exclusao e situacao da validade (RF002 / RF005). */
public class ExtintoresPanel extends JPanel {

    private final JTextField txtBusca = new JTextField(20);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nº de série", "Tipo", "Capacidade", "Fabricante", "Cliente", "Validade", "Situação"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Extintor> extintores = new ArrayList<>();

    public ExtintoresPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Buscar (nº de série ou cliente):"));
        topo.add(txtBusca);
        JButton btnBuscar = new JButton("Buscar");
        topo.add(btnBuscar);

        JPanel base = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        base.add(btnNovo);
        base.add(btnEditar);
        base.add(btnExcluir);
        btnExcluir.setEnabled(Sessao.ehGerente());

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(base, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> carregar());
        txtBusca.addActionListener(e -> carregar());
        btnNovo.addActionListener(e -> {
            ExtintorDialog d = new ExtintorDialog(this, null);
            d.setVisible(true);
            if (d.salvou()) {
                carregar();
            }
        });
        btnEditar.addActionListener(e -> {
            Extintor x = selecionado();
            if (x == null) {
                return;
            }
            ExtintorDialog d = new ExtintorDialog(this, x);
            d.setVisible(true);
            if (d.salvou()) {
                carregar();
            }
        });
        btnExcluir.addActionListener(e -> excluir());

        carregar();
    }

    private Extintor selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Selecione um extintor na tabela primeiro.");
            return null;
        }
        return extintores.get(linha);
    }

    private void excluir() {
        Extintor x = selecionado();
        if (x == null || !Mensagens.confirmar(this, "Excluir o extintor " + x.numeroSerie() + "?")) {
            return;
        }
        try {
            new ExtintorDAO().excluir(x.id());
            carregar();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }

    public void carregar() {
        try {
            extintores = new ExtintorDAO().listar(txtBusca.getText());
            modelo.setRowCount(0);
            LocalDate hoje = LocalDate.now();
            for (Extintor x : extintores) {
                String situacao;
                if (x.dataValidade().isBefore(hoje)) {
                    situacao = "VENCIDO";
                } else if (!x.dataValidade().isAfter(hoje.plusDays(30))) {
                    situacao = "A VENCER";
                } else {
                    situacao = "EM DIA";
                }
                modelo.addRow(new Object[]{x.id(), x.numeroSerie(), x.tipo(), x.capacidade(),
                    x.fabricante(), x.clienteNome(), Datas.formatar(x.dataValidade()), situacao});
            }
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
