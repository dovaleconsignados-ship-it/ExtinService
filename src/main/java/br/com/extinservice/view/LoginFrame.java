package br.com.extinservice.view;

import br.com.extinservice.dao.UsuarioDAO;
import br.com.extinservice.model.Usuario;
import br.com.extinservice.util.Mensagens;
import br.com.extinservice.util.Sessao;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Tela de login (RF010). */
public class LoginFrame extends JFrame {

    private final JTextField txtLogin = new JTextField(16);
    private final JPasswordField txtSenha = new JPasswordField(16);

    public LoginFrame() {
        super("ExtinService - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("ExtinService", JLabel.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(titulo, g);

        g.gridwidth = 1;
        g.gridy = 1; g.gridx = 0; p.add(new JLabel("Usuário:"), g);
        g.gridx = 1; p.add(txtLogin, g);
        g.gridy = 2; g.gridx = 0; p.add(new JLabel("Senha:"), g);
        g.gridx = 1; p.add(txtSenha, g);

        JButton btnEntrar = new JButton("Entrar");
        g.gridy = 3; g.gridx = 0; g.gridwidth = 2;
        p.add(btnEntrar, g);

        btnEntrar.addActionListener(e -> entrar());
        txtSenha.addActionListener(e -> entrar()); // Enter no campo de senha tambem entra
        getRootPane().setDefaultButton(btnEntrar);

        setContentPane(p);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void entrar() {
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());
        if (login.isEmpty() || senha.isEmpty()) {
            Mensagens.aviso(this, "Preencha usuário e senha.");
            return;
        }
        try {
            Usuario u = new UsuarioDAO().autenticar(login, senha);
            if (u == null) {
                Mensagens.aviso(this, "Usuário ou senha incorretos.");
                txtSenha.setText("");
                return;
            }
            Sessao.iniciar(u);
            new DashboardFrame().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
