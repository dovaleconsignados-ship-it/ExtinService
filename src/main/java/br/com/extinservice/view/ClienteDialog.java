package br.com.extinservice.view;

import br.com.extinservice.dao.ClienteDAO;
import br.com.extinservice.model.Cliente;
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

/** Formulario de cliente: serve pra cadastrar e pra editar. */
public class ClienteDialog extends JDialog {

    private final Cliente original; // null = cadastro novo
    private boolean salvou = false;

    private final JTextField txtNome = new JTextField(25);
    private final JComboBox<String> cbTipo = new JComboBox<>(
            new String[]{"RESIDENCIA", "COMERCIO", "CONDOMINIO", "ESCOLA", "INDUSTRIA"});
    private final JTextField txtDocumento = new JTextField(25);
    private final JTextField txtTelefone = new JTextField(25);
    private final JTextField txtEmail = new JTextField(25);
    private final JTextField txtEndereco = new JTextField(25);
    private final JTextField txtCidade = new JTextField(25);

    public ClienteDialog(Component pai, Cliente cliente) {
        super(SwingUtilities.getWindowAncestor(pai), cliente == null ? "Novo cliente" : "Editar cliente",
                ModalityType.APPLICATION_MODAL);
        this.original = cliente;

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] rotulos = {"Nome *", "Tipo *", "CPF/CNPJ *", "Telefone", "E-mail", "Endereço", "Cidade"};
        Component[] campos = {txtNome, cbTipo, txtDocumento, txtTelefone, txtEmail, txtEndereco, txtCidade};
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

        if (cliente != null) {
            txtNome.setText(cliente.nome());
            cbTipo.setSelectedItem(cliente.tipo());
            txtDocumento.setText(cliente.documento());
            txtTelefone.setText(cliente.telefone());
            txtEmail.setText(cliente.email());
            txtEndereco.setText(cliente.endereco());
            txtCidade.setText(cliente.cidade());
        }

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(pai);
    }

    public boolean salvou() { return salvou; }

    private void salvar() {
        String nome = txtNome.getText().trim();
        String doc = txtDocumento.getText().trim();
        String email = txtEmail.getText().trim();

        if (nome.isEmpty() || doc.isEmpty()) {
            Mensagens.aviso(this, "Nome e CPF/CNPJ são obrigatórios.");
            return;
        }
        if (doc.replaceAll("\\D", "").length() != 11 && doc.replaceAll("\\D", "").length() != 14) {
            Mensagens.aviso(this, "O documento precisa ter 11 dígitos (CPF) ou 14 dígitos (CNPJ).");
            return;
        }
        if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            Mensagens.aviso(this, "E-mail em formato inválido.");
            return;
        }

        int id = original == null ? 0 : original.id();
        Cliente c = new Cliente(id, nome, (String) cbTipo.getSelectedItem(), doc,
                txtTelefone.getText().trim(), email, txtEndereco.getText().trim(),
                txtCidade.getText().trim());
        try {
            ClienteDAO dao = new ClienteDAO();
            if (original == null) {
                dao.inserir(c);
            } else {
                dao.atualizar(c);
            }
            salvou = true;
            dispose();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
