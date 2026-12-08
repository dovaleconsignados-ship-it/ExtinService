package extinservice;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// TELA 2 - DASHBOARD
// tela principal depois do login, mostra a lista de OS e deixa
// concluir, excluir ou criar uma nova
public class DashboardFrame extends JFrame {

    private final List<OrdemServico> ordens = new ArrayList<>();
    private final Usuario usuarioLogado;

    private DefaultTableModel modeloTabela;
    private JTable tabela;
    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public DashboardFrame(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        montarTela();
        carregarDadosDeExemplo();
    }

    private void montarTela() {
        setTitle("ExtinService — Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(820, 520);
        setMinimumSize(new Dimension(700, 420));
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Color.WHITE);
        setContentPane(raiz);

        // ---- Barra superior ----
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(Cores.CARVAO);
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel labelSistema = new JLabel("ExtinService — Ordens de Serviço");
        labelSistema.setForeground(Color.WHITE);
        labelSistema.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel labelUsuario = new JLabel("Usuário: " + usuarioLogado.getNome());
        labelUsuario.setForeground(new Color(0xBD, 0xC3, 0xC7));
        labelUsuario.setFont(new Font("SansSerif", Font.PLAIN, 11));

        barraSuperior.add(labelSistema, BorderLayout.WEST);
        barraSuperior.add(labelUsuario, BorderLayout.EAST);
        raiz.add(barraSuperior, BorderLayout.NORTH);

        // ---- Tabela ----
        String[] colunas = {"Nº OS", "Cliente", "Tipo de Serviço", "Valor (R$)", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabela somente leitura
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(0xE2, 0xE8, 0xF0));
        tabela.setSelectionBackground(Cores.VERMELHO_SUAVE);
        tabela.setSelectionForeground(Cores.CARVAO);
        tabela.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        raiz.add(scroll, BorderLayout.CENTER);

        // ---- Rodapé com botões ----
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        rodape.setBackground(Color.WHITE);
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));

        JButton botaoSair = criarBotaoSecundario("Sair");
        JButton botaoExcluir = criarBotaoSecundario("Excluir OS");
        JButton botaoConcluir = criarBotaoSecundario("Concluir OS");
        JButton botaoNovaOS = new JButton("+ Nova OS");
        botaoNovaOS.setBackground(Cores.VERMELHO_PRINCIPAL);
        botaoNovaOS.setForeground(Color.WHITE);
        botaoNovaOS.setFocusPainted(false);
        botaoNovaOS.setFont(new Font("SansSerif", Font.BOLD, 12));

        rodape.add(botaoSair);
        rodape.add(botaoExcluir);
        rodape.add(botaoConcluir);
        rodape.add(botaoNovaOS);
        raiz.add(rodape, BorderLayout.SOUTH);

        // ---- Ações ----
        botaoNovaOS.addActionListener(e -> abrirNovaOS());
        botaoConcluir.addActionListener(e -> concluirOSSelecionada());
        botaoExcluir.addActionListener(e -> excluirOSSelecionada());
        botaoSair.addActionListener(e -> sairDoSistema());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                sairDoSistema();
            }
        });
    }

    private JButton criarBotaoSecundario(String texto) {
        JButton botao = new JButton(texto);
        botao.setBackground(new Color(0xCB, 0xD5, 0xE0));
        botao.setForeground(Cores.CARVAO);
        botao.setFocusPainted(false);
        botao.setFont(new Font("SansSerif", Font.BOLD, 12));
        return botao;
    }

    // uns registros de exemplo so pra tela nao abrir vazia
    private void carregarDadosDeExemplo() {
        OrdemServico os1 = new OrdemServico(
                new Cliente("João Silva", "123.456.789-00", "(13) 99999-0001"),
                new Extintor("ABC-123", "PQS"),
                "Recarga", 85.00);

        OrdemServico os2 = new OrdemServico(
                new Cliente("Maria Souza", "987.654.321-00", "(13) 99999-0002"),
                new Extintor("XYZ-789", "CO2"),
                "Pintura", 60.00);
        os2.concluir();

        adicionarOrdemServico(os1);
        adicionarOrdemServico(os2);
    }

    // chamado la da tela de Nova OS quando o usuario clica em Salvar
    public void adicionarOrdemServico(OrdemServico os) {
        ordens.add(os);
        modeloTabela.addRow(new Object[]{
            os.getNumeroFormatado(),
            os.getCliente().getNome(),
            os.getTipoServico(),
            formatoMoeda.format(os.getValor()),
            os.getStatus()
        });
    }

    private void abrirNovaOS() {
        NovaOSDialog dialogo = new NovaOSDialog(this, this);
        dialogo.setVisible(true);
    }

    private int obterLinhaSelecionadaOuAvisar(String acao) {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma OS na tabela antes de " + acao + ".",
                    "Nenhuma OS selecionada", JOptionPane.WARNING_MESSAGE);
        }
        return linha;
    }

    private void concluirOSSelecionada() {
        int linha = obterLinhaSelecionadaOuAvisar("concluir");
        if (linha == -1) {
            return;
        }
        OrdemServico os = ordens.get(linha);
        if ("Concluída".equals(os.getStatus())) {
            JOptionPane.showMessageDialog(this, "Esta OS já está concluída.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        os.concluir();
        modeloTabela.setValueAt(os.getStatus(), linha, 4);
    }

    private void excluirOSSelecionada() {
        int linha = obterLinhaSelecionadaOuAvisar("excluir");
        if (linha == -1) {
            return;
        }
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir a OS Nº " + ordens.get(linha).getNumeroFormatado() + "?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirmacao == JOptionPane.YES_OPTION) {
            ordens.remove(linha);
            modeloTabela.removeRow(linha);
        }
    }

    private void sairDoSistema() {
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente sair do sistema?",
                "Confirmar saída", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirmacao == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
