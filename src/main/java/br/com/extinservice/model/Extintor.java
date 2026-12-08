package br.com.extinservice.model;

import java.time.LocalDate;

/** Extintor cadastrado (RF002). */
public record Extintor(int id, String numeroSerie, String tipo, String capacidade,
                       String fabricante, LocalDate dataValidade, int clienteId, String clienteNome) {

    @Override
    public String toString() { return numeroSerie + " (" + tipo + " " + capacidade + ")"; }
}
