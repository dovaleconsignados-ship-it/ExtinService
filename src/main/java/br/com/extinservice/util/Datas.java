package br.com.extinservice.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Pequenos auxiliares para trabalhar com datas no formato dd/MM/yyyy.
 */
public class Datas {

    public static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String formatar(LocalDate d) {
        return d == null ? "" : d.format(BR);
    }

    // devolve null se o texto nao for uma data valida
    public static LocalDate ler(String texto) {
        try {
            return LocalDate.parse(texto.trim(), BR);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }
}
