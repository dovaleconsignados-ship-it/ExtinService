package br.com.extinservice.view;

import br.com.extinservice.dao.ClienteDAO;
import br.com.extinservice.dao.ExtintorDAO;
import br.com.extinservice.model.Cliente;
import br.com.extinservice.model.Extintor;
import br.com.extinservice.util.Datas;
import br.com.extinservice.util.Mensagens;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Formulario de extintor (cadastro e edicao). */
public class ExtintorDialog extends JDialog {

    private final Extintor original; // null = novo
    private boolean salvou = false;

    private final JTextField txtSerie = new JTextField(20);
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"PQS", "CO2", "AGUA", "ESPUMA"});
    private final JTextField txtCapacidade = new JTextField(20);
    private final JTextField txtFabricante = new JTextField(20);
    private final JTextField txtValidade = new JTextField(20);
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();

    public ExtintorDialog(Component pai, Extintor extintor) {
        super(SwingUtilities.getWindowAncestor(pai), extintor == null ? "Novo extintor" : "Editar extintor",
                ModalityType.APPLICATION_MODAL);
        this.original = extintor;

        try {
            for (Cliente c : new ClienteDAO().listar("")) {
                cbCliente.addItem(c);
            }
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] rotulos = {"Nº de série *", "Tipo *", "Capacidade * (ex: 4 kg)", "Fabricante *",
            "Validade * (dd/mm/aaaa)", "Cliente *"};
        Component[] campos = {txtSerie, cbTipo, txtCapacidade, txtFabricante, txtValidade, cbCliente};
        for (int i = 0; i < rotulos.length; i++) {
            g.gridy = i; g.gridx = 0; p.add(new JLabel(rotulos[i]), g);
            g.gridx = 1; p.add(campos[i], g);
        }

        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel();
        botoes.add(btnSalvar);
        botoes.add(btnCancelar);
        g.gridy = rotulos.length; g.gridx = 0; g.gridwidth = 2;
        p.add(botoes, g);

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());

        if (extintor != null) {
            txtSerie.setText(extintor.numeroSerie());
            cbTipo.setSelectedItem(extintor.tipo());
            txtCapacidade.setText(extintor.capacidade());
            txtFabricante.setText(extintor.fabricante());
            txtValidade.setText(Datas.formatar(extintor.dataValidade()));
            for (int i = 0; i < cbCliente.getItemCount(); i++) {
                if (cbCliente.getItemAt(i).id() == extintor.clienteId()) {
                    cbCliente.setSelectedIndex(i);
                }
            }
        }

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(pai);
    }

    public boolean salvou() { return salvou; }

    private void salvar() {
        String serie = txtSerie.getText().trim();
        String capacidade = txtCapacidade.getText().trim();
        String fabricante = txtFabricante.getText().trim();
        LocalDate validade = Datas.ler(txtValidade.getText());
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();

        if (serie.isEmpty() || capacidade.isEmpty() || fabricante.isEmpty()) {
            Mensagens.aviso(this, "Preencha número de série, capacidade e fabricante.");
            return;
        }
        if (validade == null) {
            Mensagens.aviso(this, "Data de validade inválida. Use o formato dd/mm/aaaa.");
            return;
        }
        if (cliente == null) {
            Mensagens.aviso(this, "Cadastre um cliente antes de cadastrar o extintor.");
            return;
        }

        int id = original == null ? 0 : original.id();
        Extintor e = new Extintor(id, serie, (String) cbTipo.getSelectedItem(), capacidade,
                fabricante, validade, cliente.id(), cliente.nome());
        try {
            ExtintorDAO dao = new ExtintorDAO();
            if (original == null) {
                dao.inserir(e);
            } else {
                dao.atualizar(e);
            }
            salvou = true;
            dispose();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
