package br.com.extinservice;

import br.com.extinservice.view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada do ExtinService.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se nao der, segue com o visual padrao mesmo
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
