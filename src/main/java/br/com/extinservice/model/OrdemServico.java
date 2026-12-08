package br.com.extinservice.model;

import java.time.LocalDate;

/** Ordem de servico (RF004). */
public record OrdemServico(int id, int clienteId, String clienteNome, int extintorId,
                           String numeroSerie, String tipoServico, String status,
                           LocalDate dataAbertura, LocalDate dataConclusao,
                           boolean testeValidado, String observacoes) { }
