package br.com.extinservice.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Mostra mensagens de erro mais amigaveis em vez de jogar a excecao crua na cara do usuario.
 */
public class Mensagens {

    public static void erro(Component pai, SQLException e) {
        String texto;
        int codigo = e.getErrorCode();
        if (codigo == 1062) {
            texto = "Já existe um registro com esse valor (documento, número de série ou número do certificado).";
        } else if (codigo == 1451) {
            texto = "Não dá pra excluir: esse registro está sendo usado em outro cadastro.\n"
                  + "(RNF006 - registros com histórico não são apagados.)";
        } else if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            texto = "Não consegui conectar no banco. Confere se o MySQL está ligado, se o script "
                  + "extinservice.sql foi executado e se a senha em Conexao.java está certa.";
        } else {
            texto = e.getMessage();
        }
        JOptionPane.showMessageDialog(pai, texto, "Ops", JOptionPane.ERROR_MESSAGE);
    }

    public static void aviso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "ExtinService", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String texto) {
        return JOptionPane.showConfirmDialog(pai, texto, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
