package br.com.extinservice.view;

import br.com.extinservice.dao.ClienteDAO;
import br.com.extinservice.model.Cliente;
import br.com.extinservice.util.Mensagens;
import br.com.extinservice.util.Sessao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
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

/** Aba de clientes: busca, cadastro, edicao e exclusao (RF001). */
public class ClientesPanel extends JPanel {

    private final JTextField txtBusca = new JTextField(20);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nome", "Tipo", "CPF/CNPJ", "Telefone", "E-mail", "Cidade"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Cliente> clientes = new ArrayList<>(); // mesma ordem das linhas da tabela

    public ClientesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Buscar (nome ou documento):"));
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
        // so o gerente exclui, pra nao apagar cadastro sem querer (RNF006)
        btnExcluir.setEnabled(Sessao.ehGerente());

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(base, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> carregar());
        txtBusca.addActionListener(e -> carregar());
        btnNovo.addActionListener(e -> {
            ClienteDialog d = new ClienteDialog(this, null);
            d.setVisible(true);
            if (d.salvou()) {
                carregar();
            }
        });
        btnEditar.addActionListener(e -> {
            Cliente c = selecionado();
            if (c == null) {
                return;
            }
            ClienteDialog d = new ClienteDialog(this, c);
            d.setVisible(true);
            if (d.salvou()) {
                carregar();
            }
        });
        btnExcluir.addActionListener(e -> excluir());

        carregar();
    }

    private Cliente selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Selecione um cliente na tabela primeiro.");
            return null;
        }
        return clientes.get(linha);
    }

    private void excluir() {
        Cliente c = selecionado();
        if (c == null || !Mensagens.confirmar(this, "Excluir o cliente " + c.nome() + "?")) {
            return;
        }
        try {
            new ClienteDAO().excluir(c.id());
            carregar();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }

    public void carregar() {
        try {
            clientes = new ClienteDAO().listar(txtBusca.getText());
            modelo.setRowCount(0);
            for (Cliente c : clientes) {
                modelo.addRow(new Object[]{c.id(), c.nome(), c.tipo(), c.documento(),
                    c.telefone(), c.email(), c.cidade()});
            }
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
