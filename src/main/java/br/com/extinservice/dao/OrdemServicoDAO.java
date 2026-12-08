package br.com.extinservice.dao;

import br.com.extinservice.model.OrdemServico;
import br.com.extinservice.util.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ordens de servico (RF004) e emissao do certificado (RF007). */
public class OrdemServicoDAO {

    private OrdemServico montar(ResultSet rs) throws SQLException {
        Date conclusao = rs.getDate("data_conclusao");
        return new OrdemServico(rs.getInt("id"), rs.getInt("cliente_id"), rs.getString("cliente_nome"),
                rs.getInt("extintor_id"), rs.getString("numero_serie"), rs.getString("tipo_servico"),
                rs.getString("status"), rs.getDate("data_abertura").toLocalDate(),
                conclusao == null ? null : conclusao.toLocalDate(),
                rs.getBoolean("teste_validado"), rs.getString("observacoes"));
    }

    /** Lista as OS; status "TODAS" (ou vazio) traz tudo. */
    public List<OrdemServico> listar(String status) throws SQLException {
        boolean todas = status == null || status.isBlank() || status.equals("TODAS");
        String sql = "SELECT o.*, c.nome AS cliente_nome, e.numero_serie FROM ordens_servico o "
                   + "JOIN clientes c ON c.id = o.cliente_id "
                   + "JOIN extintores e ON e.id = o.extintor_id "
                   + (todas ? "" : "WHERE o.status = ? ")
                   + "ORDER BY o.id DESC";
        List<OrdemServico> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (!todas) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        }
        return lista;
    }

    /** Quantidade de OS por status, pro painel inicial. */
    public Map<String, Integer> contarPorStatus() throws SQLException {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        mapa.put("ABERTA", 0);
        mapa.put("EM_ANDAMENTO", 0);
        mapa.put("CONCLUIDA", 0);
        mapa.put("CANCELADA", 0);
        String sql = "SELECT status, COUNT(*) AS qtd FROM ordens_servico GROUP BY status";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getString("status"), rs.getInt("qtd"));
            }
        }
        return mapa;
    }

    public void inserir(OrdemServico os) throws SQLException {
        String sql = "INSERT INTO ordens_servico (cliente_id, extintor_id, tipo_servico, status, "
                   + "data_abertura, observacoes) VALUES (?,?,?,'ABERTA',CURDATE(),?)";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, os.clienteId());
            ps.setInt(2, os.extintorId());
            ps.setString(3, os.tipoServico());
            ps.setString(4, os.observacoes());
            ps.executeUpdate();
        }
    }

    // so mexe em OS que ainda esta aberta/em andamento
    public void iniciar(int id) throws SQLException {
        executar("UPDATE ordens_servico SET status='EM_ANDAMENTO' WHERE id=? AND status='ABERTA'", id);
    }

    /** O tecnico marca que o teste/servico foi validado (pre-requisito do certificado). */
    public void validarTeste(int id) throws SQLException {
        executar("UPDATE ordens_servico SET teste_validado=TRUE, status='EM_ANDAMENTO' "
               + "WHERE id=? AND status IN ('ABERTA','EM_ANDAMENTO')", id);
    }

    private void executar(String sql, int id) throws SQLException {
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** RNF006: em vez de apagar a OS, cancela guardando a justificativa. */
    public void cancelar(int id, String justificativa) throws SQLException {
        String sql = "UPDATE ordens_servico SET status='CANCELADA', justificativa_cancelamento=? "
                   + "WHERE id=? AND status IN ('ABERTA','EM_ANDAMENTO')";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, justificativa);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Conclui a OS, gera o certificado e atualiza a validade do extintor.
     * Regra de negocio: sem teste validado nao emite certificado.
     * Tudo numa transacao so: ou faz as tres coisas ou nao faz nenhuma.
     *
     * @return o numero do certificado emitido
     */
    public String concluir(int osId) throws SQLException {
        try (Connection c = Conexao.abrir()) {
            c.setAutoCommit(false);
            try {
                String tipo;
                int extintorId;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT tipo_servico, extintor_id, status, teste_validado "
                      + "FROM ordens_servico WHERE id=? FOR UPDATE")) {
                    ps.setInt(1, osId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("OS não encontrada.");
                        }
                        String status = rs.getString("status");
                        if (status.equals("CONCLUIDA") || status.equals("CANCELADA")) {
                            throw new SQLException("Essa OS já está " + status.toLowerCase() + ".");
                        }
                        if (!rs.getBoolean("teste_validado")) {
                            throw new SQLException("Não dá pra concluir: o teste ainda não foi validado.");
                        }
                        tipo = rs.getString("tipo_servico");
                        extintorId = rs.getInt("extintor_id");
                    }
                }

                // teste hidrostatico vale 5 anos, os demais servicos valem 1 ano
                LocalDate hoje = LocalDate.now();
                LocalDate novaValidade = tipo.equals("TESTE_HIDROSTATICO") ? hoje.plusYears(5) : hoje.plusYears(1);
                String numero = String.format("CERT-%d-%05d", hoje.getYear(), osId);

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO certificados (os_id, numero, data_emissao, nova_validade) VALUES (?,?,?,?)")) {
                    ps.setInt(1, osId);
                    ps.setString(2, numero);
                    ps.setDate(3, Date.valueOf(hoje));
                    ps.setDate(4, Date.valueOf(novaValidade));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE extintores SET data_validade=? WHERE id=?")) {
                    ps.setDate(1, Date.valueOf(novaValidade));
                    ps.setInt(2, extintorId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE ordens_servico SET status='CONCLUIDA', data_conclusao=? WHERE id=?")) {
                    ps.setDate(1, Date.valueOf(hoje));
                    ps.setInt(2, osId);
                    ps.executeUpdate();
                }
                c.commit();
                return numero;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
