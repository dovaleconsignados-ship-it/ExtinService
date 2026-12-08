package br.com.extinservice.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Cuida da conexao JDBC com o MySQL.
 * Se a senha do seu root for diferente, e so trocar a constante SENHA aqui embaixo.
 */
public class Conexao {

    private static final String URL = "jdbc:mysql://localhost:3306/extinservice"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";
    private static final String USUARIO = "root";
    private static final String SENHA = "root"; // <- trocar pela senha do seu MySQL

    // abre uma conexao nova (cada DAO fecha a sua com try-with-resources)
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
