package br.com.extinservice.util;

import br.com.extinservice.model.Usuario;

/**
 * Guarda quem esta logado e diz o que cada perfil pode acessar (RF010).
 */
public class Sessao {

    private static Usuario usuario;

    public static void iniciar(Usuario u) { usuario = u; }
    public static void encerrar() { usuario = null; }
    public static Usuario getUsuario() { return usuario; }

    private static String perfil() { return usuario == null ? "" : usuario.perfil(); }

    public static boolean ehGerente() { return perfil().equals("GERENTE"); }

    // quem enxerga/edita clientes: gerente e atendente
    public static boolean podeClientes() { return ehGerente() || perfil().equals("ATENDENTE"); }

    // extintores: gerente, tecnico e estoquista
    public static boolean podeExtintores() {
        return ehGerente() || perfil().equals("TECNICO") || perfil().equals("ESTOQUISTA");
    }

    // ordens de servico: gerente, tecnico e atendente
    public static boolean podeOrdens() {
        return ehGerente() || perfil().equals("TECNICO") || perfil().equals("ATENDENTE");
    }

    // so o tecnico (e o gerente) concluem OS, porque ele que valida o teste
    public static boolean podeConcluirOS() { return ehGerente() || perfil().equals("TECNICO"); }
}
