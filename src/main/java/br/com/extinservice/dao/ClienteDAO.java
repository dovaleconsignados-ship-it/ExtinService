package br.com.extinservice.dao;

import br.com.extinservice.model.Cliente;
import br.com.extinservice.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD de clientes (RF001). */
public class ClienteDAO {

    private Cliente montar(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("nome"), rs.getString("tipo"),
                rs.getString("documento"), rs.getString("telefone"), rs.getString("email"),
                rs.getString("endereco"), rs.getString("cidade"));
    }

    /** Lista clientes; se o filtro vier preenchido, procura no nome ou no documento. */
    public List<Cliente> listar(String filtro) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE nome LIKE ? OR documento LIKE ? ORDER BY nome";
        List<Cliente> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            String f = "%" + (filtro == null ? "" : filtro.trim()) + "%";
            ps.setString(1, f);
            ps.setString(2, f);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        }
        return lista;
    }

    public void inserir(Cliente cl) throws SQLException {
        String sql = "INSERT INTO clientes (nome, tipo, documento, telefone, email, endereco, cidade) "
                   + "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.nome());
            ps.setString(2, cl.tipo());
            ps.setString(3, cl.documento());
            ps.setString(4, cl.telefone());
            ps.setString(5, cl.email());
            ps.setString(6, cl.endereco());
            ps.setString(7, cl.cidade());
            ps.executeUpdate();
        }
    }

    public void atualizar(Cliente cl) throws SQLException {
        String sql = "UPDATE clientes SET nome=?, tipo=?, documento=?, telefone=?, email=?, "
                   + "endereco=?, cidade=? WHERE id=?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.nome());
            ps.setString(2, cl.tipo());
            ps.setString(3, cl.documento());
            ps.setString(4, cl.telefone());
            ps.setString(5, cl.email());
            ps.setString(6, cl.endereco());
            ps.setString(7, cl.cidade());
            ps.setInt(8, cl.id());
            ps.executeUpdate();
        }
    }

    // se o cliente tiver extintor ou OS o banco nao deixa apagar (chave estrangeira)
    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
