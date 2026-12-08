package br.com.extinservice.view;

import br.com.extinservice.model.Usuario;
import br.com.extinservice.util.Sessao;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;

/**
 * Janela principal. As abas que aparecem dependem do perfil de quem logou.
 */
public class DashboardFrame extends JFrame {

    public DashboardFrame() {
        super("ExtinService - Painel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Usuario u = Sessao.getUsuario();

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(new EmptyBorder(8, 12, 8, 12));
        topo.add(new JLabel("Olá, " + u.nome() + "  (" + u.perfil() + ")"), BorderLayout.WEST);
        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> {
            Sessao.encerrar();
            new LoginFrame().setVisible(true);
            dispose();
        });
        topo.add(btnSair, BorderLayout.EAST);

        VisaoGeralPanel visaoGeral = new VisaoGeralPanel();
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Visão geral", visaoGeral);
        if (Sessao.podeClientes()) {
            abas.addTab("Clientes", new ClientesPanel());
        }
        if (Sessao.podeExtintores()) {
            abas.addTab("Extintores", new ExtintoresPanel());
        }
        if (Sessao.podeOrdens()) {
            abas.addTab("Ordens de serviço", new OrdensPanel());
        }
        // sempre que troca de aba o painel inicial recarrega os numeros
        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() == visaoGeral) {
                visaoGeral.carregar();
            }
        });

        setLayout(new BorderLayout());
        add(topo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        setPreferredSize(new Dimension(950, 560));
        pack();
        setLocationRelativeTo(null);
    }
}
