package br.com.extinservice.dao;

import br.com.extinservice.model.Usuario;
import br.com.extinservice.util.Conexao;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Acesso a tabela usuarios (login). */
public class UsuarioDAO {

    // transforma a senha digitada em SHA-256 pra comparar com o que ta no banco
    private static String hash(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Devolve o usuario se login e senha baterem, senao devolve null. */
    public Usuario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT id, nome, login, perfil FROM usuarios "
                   + "WHERE login = ? AND senha_hash = ? AND ativo = TRUE";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, hash(senha));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("nome"),
                            rs.getString("login"), rs.getString("perfil"));
                }
            }
        }
        return null;
    }
}
