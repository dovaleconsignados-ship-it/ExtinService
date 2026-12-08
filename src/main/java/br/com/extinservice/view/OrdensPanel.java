package br.com.extinservice.view;

import br.com.extinservice.dao.OrdemServicoDAO;
import br.com.extinservice.model.OrdemServico;
import br.com.extinservice.util.Datas;
import br.com.extinservice.util.Mensagens;
import br.com.extinservice.util.Sessao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Aba de ordens de servico: abrir, validar teste, concluir (gera certificado) e cancelar. */
public class OrdensPanel extends JPanel {

    private final JComboBox<String> cbFiltro = new JComboBox<>(
            new String[]{"TODAS", "ABERTA", "EM_ANDAMENTO", "CONCLUIDA", "CANCELADA"});
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"OS", "Cliente", "Extintor", "Serviço", "Status", "Abertura",
                "Conclusão", "Teste validado", "Observações"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private List<OrdemServico> ordens = new ArrayList<>();

    public OrdensPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Status:"));
        topo.add(cbFiltro);

        JPanel base = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNova = new JButton("Nova OS");
        JButton btnValidar = new JButton("Validar teste");
        JButton btnConcluir = new JButton("Concluir e emitir certificado");
        JButton btnCancelar = new JButton("Cancelar OS");
        base.add(btnNova);
        base.add(btnValidar);
        base.add(btnConcluir);
        base.add(btnCancelar);
        // atendente abre OS mas quem valida teste e conclui e o tecnico
        btnValidar.setEnabled(Sessao.podeConcluirOS());
        btnConcluir.setEnabled(Sessao.podeConcluirOS());

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(base, BorderLayout.SOUTH);

        cbFiltro.addActionListener(e -> carregar());
        btnNova.addActionListener(e -> {
            OrdemDialog d = new OrdemDialog(this);
            d.setVisible(true);
            if (d.salvou()) {
                carregar();
            }
        });
        btnValidar.addActionListener(e -> validarTeste());
        btnConcluir.addActionListener(e -> concluir());
        btnCancelar.addActionListener(e -> cancelar());

        carregar();
    }

    private OrdemServico selecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Selecione uma OS na tabela primeiro.");
            return null;
        }
        return ordens.get(linha);
    }

    private boolean encerrada(OrdemServico os) {
        if (os.status().equals("CONCLUIDA") || os.status().equals("CANCELADA")) {
            Mensagens.aviso(this, "A OS " + os.id() + " já está " + os.status().toLowerCase() + ".");
            return true;
        }
        return false;
    }

    private void validarTeste() {
        OrdemServico os = selecionada();
        if (os == null || encerrada(os)) {
            return;
        }
        if (!Mensagens.confirmar(this, "Confirmar que o teste da OS " + os.id() + " foi validado?")) {
            return;
        }
        try {
            new OrdemServicoDAO().validarTeste(os.id());
            carregar();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }

    private void concluir() {
        OrdemServico os = selecionada();
        if (os == null || encerrada(os)) {
            return;
        }
        try {
            String numero = new OrdemServicoDAO().concluir(os.id());
            Mensagens.info(this, "OS concluída!\nCertificado emitido: " + numero
                    + "\nA validade do extintor " + os.numeroSerie() + " foi atualizada.");
            carregar();
        } catch (SQLException ex) {
            // aqui cai a regra "sem teste validado nao emite certificado"
            Mensagens.erro(this, ex);
        }
    }

    private void cancelar() {
        OrdemServico os = selecionada();
        if (os == null || encerrada(os)) {
            return;
        }
        String just = JOptionPane.showInputDialog(this, "Justificativa do cancelamento da OS " + os.id() + ":");
        if (just == null) {
            return; // clicou em cancelar
        }
        if (just.isBlank()) {
            Mensagens.aviso(this, "A justificativa é obrigatória pra cancelar.");
            return;
        }
        try {
            new OrdemServicoDAO().cancelar(os.id(), just.trim());
            carregar();
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }

    public void carregar() {
        try {
            ordens = new OrdemServicoDAO().listar((String) cbFiltro.getSelectedItem());
            modelo.setRowCount(0);
            for (OrdemServico o : ordens) {
                modelo.addRow(new Object[]{o.id(), o.clienteNome(), o.numeroSerie(), o.tipoServico(),
                    o.status(), Datas.formatar(o.dataAbertura()), Datas.formatar(o.dataConclusao()),
                    o.testeValidado() ? "Sim" : "Não", o.observacoes()});
            }
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
