import java.util.regex.Pattern;

public class ValidadorUsuario {

    private static final int TAMANHO_MINIMO_NOME = 3;
    private static final int TAMANHO_MAXIMO_NOME = 20;
    private static final int TAMANHO_MINIMO_SENHA = 8;

    private static final Pattern PADRAO_EMAIL = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern POSSUI_LETRA = Pattern.compile(".*[A-Za-z].*");
    private static final Pattern POSSUI_NUMERO = Pattern.compile(".*\\d.*");

    public boolean validarNomeUsuario(String nome) {
        return nome != null && estaEntre(nome.length(), TAMANHO_MINIMO_NOME, TAMANHO_MAXIMO_NOME);
    }

    public boolean validarEmail(String email) {
        return email != null && PADRAO_EMAIL.matcher(email).matches();
    }

    public boolean validarSenha(String senha) {
        return senha != null
                && senha.length() >= TAMANHO_MINIMO_SENHA
                && POSSUI_LETRA.matcher(senha).matches()
                && POSSUI_NUMERO.matcher(senha).matches();
    }

    private static boolean estaEntre(int valor, int minimo, int maximo) {
        return valor >= minimo && valor <= maximo;
    }
}
