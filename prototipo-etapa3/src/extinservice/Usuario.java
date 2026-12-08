package extinservice;

// usuario do sistema. Como essa etapa nao usa banco de dados ainda,
// deixei um login fixo mesmo pra simular a autenticacao
public class Usuario {

    private static final String EMAIL_PADRAO = "admin@extinservice.com";
    private static final String SENHA_PADRAO = "admin123";

    private final String nome;
    private final String email;

    public Usuario(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    // confere se o email/senha digitado bate com o usuario fixo
    public static boolean autenticar(String email, String senha) {
        return EMAIL_PADRAO.equalsIgnoreCase(email) && SENHA_PADRAO.equals(senha);
    }

    public static String getEmailPadrao() {
        return EMAIL_PADRAO;
    }
}
