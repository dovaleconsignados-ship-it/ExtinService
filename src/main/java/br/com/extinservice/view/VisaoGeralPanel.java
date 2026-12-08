package br.com.extinservice.view;

import br.com.extinservice.dao.ExtintorDAO;
import br.com.extinservice.dao.OrdemServicoDAO;
import br.com.extinservice.model.Extintor;
import br.com.extinservice.util.Datas;
import br.com.extinservice.util.Mensagens;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Resumo de estoque, OS e vencimentos proximos (Dashboard / RF005). */
public class VisaoGeralPanel extends JPanel {

    private static final int DIAS_ALERTA = 30;

    private final JLabel lblResumo = new JLabel();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Nº de série", "Tipo", "Cliente", "Validade", "Situação"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };

    public VisaoGeralPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(lblResumo);
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> carregar());
        topo.add(btnAtualizar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createTitledBorder("Vencidos e vencendo em até "
                + DIAS_ALERTA + " dias"));
        centro.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        carregar();
    }

    public void carregar() {
        try {
            int total = new ExtintorDAO().contar();
            Map<String, Integer> os = new OrdemServicoDAO().contarPorStatus();
            lblResumo.setText("Extintores cadastrados: " + total
                    + "   |   OS abertas: " + os.get("ABERTA")
                    + "   |   Em andamento: " + os.get("EM_ANDAMENTO")
                    + "   |   Concluídas: " + os.get("CONCLUIDA")
                    + "   |   Canceladas: " + os.get("CANCELADA"));

            modelo.setRowCount(0);
            LocalDate hoje = LocalDate.now();
            for (Extintor e : new ExtintorDAO().listarVencendo(DIAS_ALERTA)) {
                String situacao = e.dataValidade().isBefore(hoje) ? "VENCIDO" : "A VENCER";
                modelo.addRow(new Object[]{e.numeroSerie(), e.tipo() + " " + e.capacidade(),
                    e.clienteNome(), Datas.formatar(e.dataValidade()), situacao});
            }
        } catch (SQLException ex) {
            Mensagens.erro(this, ex);
        }
    }
}
