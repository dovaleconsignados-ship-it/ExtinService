package br.com.extinservice.view;

import br.com.extinservice.dao.ClienteDAO;
import br.com.extinservice.dao.ExtintorDAO;
import br.com.extinservice.dao.OrdemServicoDAO;
import br.com.extinservice.model.Cliente;
import br.com.extinservice.model.Extintor;
import br.com.extinservice.model.OrdemServico;
import br.com.extinservice.util.Mensagens;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Formulario para abrir uma nova ordem de servico. */
public class OrdemDialog extends JDialog {

    private boolean salvou = false;

    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JComboBox<Extintor> cbExtintor = new JComboBox<>();
    private final JComboBox<String> cbServico = new JComboBox<>(
            new String[]{"RECARGA", "MANUTENCAO", "INSPECAO", "TESTE_HIDROSTATICO"});
    private final JTextField txtObs = new JTextField(25);

    public OrdemDialog(Component pai) {
        super(SwingUtilities.getWindowAncestor(pai), "Nova ordem de serviço", ModalityType.APPLICATION_MODAL);

        try {
            for (Cliente c : new ClienteDAO().listar("")) {
                cbCliente.addItem(c);
            }
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
        // quando troca o cliente, a lista de extintores muda junto
        cbCliente.addActionListener(e -> carregarExtintores());
        carregarExtintores();

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] rotulos = {"Cliente *", "Extintor *", "Serviço *", "Observações"};
        Component[] campos = {cbCliente, cbExtintor, cbServico, txtObs};
        for (int i = 0; i < rotulos.length; i++) {
            g.gridy = i; g.gridx = 0; p.add(new JLabel(rotulos[i]), g);
            g.gridx = 1; p.add(campos[i], g);
        }

        JButton btnSalvar = new JButton("Abrir OS");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel();
        botoes.add(btnSalvar);
        botoes.add(btnCancelar);
        g.gridy = rotulos.length; g.gridx = 0; g.gridwidth = 2;
        p.add(botoes, g);

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(pai);
    }

    public boolean salvou() { return salvou; }

    private void carregarExtintores() {
        cbExtintor.removeAllItems();
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        if (c == null) {
            return;
        }
        try {
            for (Extintor x : new ExtintorDAO().listarPorCliente(c.id())) {
                cbExtintor.addItem(x);
            }
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }

    private void salvar() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        Extintor x = (Extintor) cbExtintor.getSelectedItem();
        if (c == null || x == null) {
            Mensagens.aviso(this, "Escolha um cliente que tenha pelo menos um extintor cadastrado.");
            return;
        }
        OrdemServico os = new OrdemServico(0, c.id(), c.nome(), x.id(), x.numeroSerie(),
                (String) cbServico.getSelectedItem(), "ABERTA", null, null, false,
                txtObs.getText().trim());
        try {
            new OrdemServicoDAO().inserir(os);
            salvou = true;
            dispose();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
