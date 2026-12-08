package extinservice;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

// TELA 3 - NOVA ORDEM DE SERVICO
// janelinha modal que abre a partir do Dashboard. Quando salva, cria
// a OrdemServico e manda de volta pro Dashboard atualizar a tabela
public class NovaOSDialog extends JDialog {

    private final DashboardFrame dashboard;

    private JTextField campoNomeCliente;
    private JTextField campoCpfCnpj;
    private JTextField campoTelefone;
    private JTextField campoNumeroSerie;
    private JComboBox<String> campoTipoExtintor;
    private JComboBox<String> campoTipoServico;
    private JTextField campoValor;

    public NovaOSDialog(JFrame owner, DashboardFrame dashboard) {
        super(owner, "Nova Ordem de Serviço", true);
        this.dashboard = dashboard;
        montarTela();
    }

    private void montarTela() {
        setSize(460, 560);
        setMinimumSize(new Dimension(420, 380));
        setLocationRelativeTo(getOwner());
        setLayout(new java.awt.BorderLayout());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // ---- Cabeçalho ----
        JPanel cabecalho = new JPanel();
        cabecalho.setBackground(Cores.CARVAO);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        cabecalho.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        JLabel labelCabecalho = new JLabel("Nova Ordem de Serviço");
        labelCabecalho.setForeground(Color.WHITE);
        labelCabecalho.setFont(new Font("SansSerif", Font.BOLD, 14));
        cabecalho.add(labelCabecalho);
        add(cabecalho, java.awt.BorderLayout.NORTH);

        // ---- Formulário ----
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.weightx = 1;

        campoNomeCliente = new JTextField();
        campoCpfCnpj = new JTextField();
        campoTelefone = new JTextField();
        campoNumeroSerie = new JTextField();
        campoTipoExtintor = new JComboBox<>(new String[]{"PQS", "CO2", "Água", "Espuma"});
        campoTipoServico = new JComboBox<>(new String[]{"Recarga", "Pintura", "Teste Hidrostático", "Manutenção Preventiva"});
        campoValor = new JTextField();

        int linha = 0;
        linha = adicionarCampo(formulario, gbc, linha, "Nome do cliente *", campoNomeCliente);
        linha = adicionarCampo(formulario, gbc, linha, "CPF / CNPJ *", campoCpfCnpj);
        linha = adicionarCampo(formulario, gbc, linha, "Telefone", campoTelefone);
        linha = adicionarCampo(formulario, gbc, linha, "Nº Série do Extintor *", campoNumeroSerie);
        linha = adicionarCampo(formulario, gbc, linha, "Tipo do Extintor *", campoTipoExtintor);
        linha = adicionarCampo(formulario, gbc, linha, "Tipo de Serviço *", campoTipoServico);
        linha = adicionarCampo(formulario, gbc, linha, "Valor do Serviço (R$) *", campoValor);

        // coloquei o formulario dentro de um scroll, assim se a janela
        // ficar pequena ainda da pra rolar e ver o campo Valor la embaixo
        JScrollPane scrollFormulario = new JScrollPane(formulario);
        scrollFormulario.setBorder(BorderFactory.createEmptyBorder());
        scrollFormulario.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollFormulario, java.awt.BorderLayout.CENTER);

        // ---- Ações ----
        JPanel acoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 10));
        acoes.setBackground(Color.WHITE);
        acoes.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Cores.CINZA_CLARO));

        JButton botaoCancelar = new JButton("Cancelar");
        botaoCancelar.setBackground(new Color(0xCB, 0xD5, 0xE0));
        botaoCancelar.setForeground(Cores.CARVAO);
        botaoCancelar.setFocusPainted(false);

        JButton botaoSalvar = new JButton("Salvar OS");
        botaoSalvar.setBackground(Cores.VERMELHO_PRINCIPAL);
        botaoSalvar.setForeground(Color.WHITE);
        botaoSalvar.setFocusPainted(false);
        botaoSalvar.setFont(new Font("SansSerif", Font.BOLD, 12));

        acoes.add(botaoCancelar);
        acoes.add(botaoSalvar);
        add(acoes, java.awt.BorderLayout.SOUTH);

        botaoCancelar.addActionListener(e -> dispose());
        botaoSalvar.addActionListener(e -> salvarOS());
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private int adicionarCampo(JPanel formulario, GridBagConstraints gbc, int linha, String rotulo, java.awt.Component campo) {
        JLabel label = new JLabel(rotulo);
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        label.setForeground(Cores.CINZA_MEDIO);

        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.gridwidth = 2;
        formulario.add(label, gbc);

        gbc.gridy = linha + 1;
        campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 30));
        formulario.add(campo, gbc);

        return linha + 2;
    }

    private void salvarOS() {
        String nome = campoNomeCliente.getText().trim();
        String cpfCnpj = campoCpfCnpj.getText().trim();
        String telefone = campoTelefone.getText().trim();
        String numeroSerie = campoNumeroSerie.getText().trim();
        String tipoExtintor = (String) campoTipoExtintor.getSelectedItem();
        String tipoServico = (String) campoTipoServico.getSelectedItem();
        String valorTexto = campoValor.getText().trim().replace(",", ".");

        if (nome.isEmpty() || cpfCnpj.isEmpty() || numeroSerie.isEmpty() || valorTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha todos os campos obrigatórios (marcados com *).",
                    "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(valorTexto);
            if (valor <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Informe um valor numérico válido e maior que zero para o serviço.",
                    "Valor inválido", JOptionPane.WARNING_MESSAGE);
            campoValor.requestFocus();
            return;
        }

        Cliente cliente = new Cliente(nome, cpfCnpj, telefone);
        Extintor extintor = new Extintor(numeroSerie, tipoExtintor);
        OrdemServico novaOS = new OrdemServico(cliente, extintor, tipoServico, valor);

        dashboard.adicionarOrdemServico(novaOS);

        JOptionPane.showMessageDialog(this,
                "Ordem de Serviço Nº " + novaOS.getNumeroFormatado() + " criada com sucesso!",
                "OS salva", JOptionPane.INFORMATION_MESSAGE);

        dispose();
    }
}
