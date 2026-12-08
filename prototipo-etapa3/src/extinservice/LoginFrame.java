package extinservice;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

// TELA 1 - LOGIN
// autentica o usuario (por enquanto usuario fixo, sem banco) e se
// der certo abre o Dashboard (Tela 2)
public class LoginFrame extends JFrame {

    private JTextField campoEmail;
    private JPasswordField campoSenha;

    public LoginFrame() {
        montarTela();
    }

    private void montarTela() {
        setTitle("ExtinService v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 480);
        setMinimumSize(new Dimension(420, 440));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(Cores.CINZA_CLARO);
        setContentPane(fundo);

        JPanel conteudo = new JPanel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setOpaque(false);

        // ---- Logo / cabeçalho ----
        JLabel icone = new JLabel("\uD83E\uDDEF", SwingConstants.CENTER); // 🧯
        icone.setFont(icone.getFont().deriveFont(32f));
        icone.setOpaque(true);
        icone.setBackground(Cores.VERMELHO_PRINCIPAL);
        icone.setForeground(Color.WHITE);
        icone.setPreferredSize(new Dimension(56, 56));
        icone.setMaximumSize(new Dimension(56, 56));
        icone.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        JLabel titulo = new JLabel("ExtinService", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(Cores.CARVAO);
        titulo.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Gestão de Ordens de Serviço", SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(Cores.CINZA_MEDIO);
        subtitulo.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        // ---- Cartão de login ----
        JPanel cartao = new JPanel(new GridBagLayout());
        cartao.setBackground(Color.WHITE);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Cores.BORDA, 1),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));
        cartao.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel entrarLabel = new JLabel("Entrar no sistema");
        entrarLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 16, 0);
        cartao.add(entrarLabel, gbc);

        JLabel labelEmail = new JLabel("E-mail do usuário");
        labelEmail.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelEmail.setForeground(Cores.CINZA_MEDIO);
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 2, 0);
        cartao.add(labelEmail, gbc);

        campoEmail = new JTextField();
        campoEmail.setPreferredSize(new Dimension(240, 32));
        campoEmail.setToolTipText("usuario@empresa.com");
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        cartao.add(campoEmail, gbc);

        JLabel labelSenha = new JLabel("Senha");
        labelSenha.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelSenha.setForeground(Cores.CINZA_MEDIO);
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 2, 0);
        cartao.add(labelSenha, gbc);

        campoSenha = new JPasswordField();
        campoSenha.setPreferredSize(new Dimension(240, 32));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 20, 0);
        cartao.add(campoSenha, gbc);

        JButton botaoEntrar = new JButton("Entrar");
        botaoEntrar.setBackground(Cores.VERMELHO_PRINCIPAL);
        botaoEntrar.setForeground(Color.WHITE);
        botaoEntrar.setFocusPainted(false);
        botaoEntrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        botaoEntrar.setPreferredSize(new Dimension(240, 36));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        cartao.add(botaoEntrar, gbc);

        JLabel linkEsqueci = new JLabel("Esqueci minha senha", SwingConstants.CENTER);
        linkEsqueci.setFont(new Font("SansSerif", Font.PLAIN, 11));
        linkEsqueci.setForeground(Cores.CINZA_MEDIO);
        linkEsqueci.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        cartao.add(linkEsqueci, gbc);

        conteudo.add(icone);
        conteudo.add(Box.createRigidArea(new Dimension(0, 10)));
        conteudo.add(titulo);
        conteudo.add(subtitulo);
        conteudo.add(Box.createRigidArea(new Dimension(0, 28)));
        conteudo.add(cartao);

        fundo.add(conteudo);

        // ---- Ações ----
        botaoEntrar.addActionListener(e -> tentarLogin());
        campoSenha.addActionListener(e -> tentarLogin()); // Enter no campo senha aciona login
        linkEsqueci.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Entre em contato com o administrador do sistema para redefinir sua senha.\n"
                        + "Usuário de teste: " + Usuario.getEmailPadrao() + " / senha: admin123",
                        "Recuperação de senha", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        getRootPane().setDefaultButton(botaoEntrar);
    }

    private void tentarLogin() {
        String email = campoEmail.getText().trim();
        String senha = new String(campoSenha.getPassword());

        if (email.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha e-mail e senha para continuar.",
                    "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (Usuario.autenticar(email, senha)) {
            Usuario usuarioLogado = new Usuario("Administrador", email);
            DashboardFrame dashboard = new DashboardFrame(usuarioLogado);
            dashboard.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "E-mail ou senha inválidos.\nDica: " + Usuario.getEmailPadrao() + " / admin123",
                    "Falha na autenticação", JOptionPane.ERROR_MESSAGE);
            campoSenha.setText("");
        }
    }
}
