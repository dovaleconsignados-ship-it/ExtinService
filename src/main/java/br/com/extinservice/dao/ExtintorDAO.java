package br.com.extinservice.dao;

import br.com.extinservice.model.Extintor;
import br.com.extinservice.util.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD de extintores (RF002) e controle de vencimentos (RF005). */
public class ExtintorDAO {

    private static final String SELECT_BASE =
            "SELECT e.*, c.nome AS cliente_nome FROM extintores e "
          + "JOIN clientes c ON c.id = e.cliente_id ";

    private Extintor montar(ResultSet rs) throws SQLException {
        return new Extintor(rs.getInt("id"), rs.getString("numero_serie"), rs.getString("tipo"),
                rs.getString("capacidade"), rs.getString("fabricante"),
                rs.getDate("data_validade").toLocalDate(), rs.getInt("cliente_id"),
                rs.getString("cliente_nome"));
    }

    public List<Extintor> listar(String filtro) throws SQLException {
        String sql = SELECT_BASE + "WHERE e.numero_serie LIKE ? OR c.nome LIKE ? ORDER BY e.data_validade";
        List<Extintor> lista = new ArrayList<>();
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

    /** Extintores de um cliente (usado na tela de nova OS). */
    public List<Extintor> listarPorCliente(int clienteId) throws SQLException {
        String sql = SELECT_BASE + "WHERE e.cliente_id = ? ORDER BY e.numero_serie";
        List<Extintor> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        }
        return lista;
    }

    /** Extintores que ja venceram ou vencem nos proximos X dias (RF005). */
    public List<Extintor> listarVencendo(int dias) throws SQLException {
        String sql = SELECT_BASE + "WHERE e.data_validade <= DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                   + "ORDER BY e.data_validade";
        List<Extintor> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, dias);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        }
        return lista;
    }

    public int contar() throws SQLException {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM extintores");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void inserir(Extintor e) throws SQLException {
        String sql = "INSERT INTO extintores (numero_serie, tipo, capacidade, fabricante, "
                   + "data_validade, cliente_id) VALUES (?,?,?,?,?,?)";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.numeroSerie());
            ps.setString(2, e.tipo());
            ps.setString(3, e.capacidade());
            ps.setString(4, e.fabricante());
            ps.setDate(5, Date.valueOf(e.dataValidade()));
            ps.setInt(6, e.clienteId());
            ps.executeUpdate();
        }
    }

    public void atualizar(Extintor e) throws SQLException {
        String sql = "UPDATE extintores SET numero_serie=?, tipo=?, capacidade=?, fabricante=?, "
                   + "data_validade=?, cliente_id=? WHERE id=?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.numeroSerie());
            ps.setString(2, e.tipo());
            ps.setString(3, e.capacidade());
            ps.setString(4, e.fabricante());
            ps.setDate(5, Date.valueOf(e.dataValidade()));
            ps.setInt(6, e.clienteId());
            ps.setInt(7, e.id());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM extintores WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
