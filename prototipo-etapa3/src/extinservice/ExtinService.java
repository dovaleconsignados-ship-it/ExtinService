package extinservice;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// classe principal - abre o sistema pela tela de Login
public class ExtinService {

    public static void main(String[] args) {
        try {
            // tenta deixar a interface com a cara do sistema operacional
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se nao der, segue com o padrao do Swing mesmo
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
