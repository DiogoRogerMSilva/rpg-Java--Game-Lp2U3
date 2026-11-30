package rpg.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import rpg.enums.Perfil;
import rpg.exception.DadoInvalidoException;

/** Conta de acesso. A senha nunca é guardada em texto puro: SHA-256 com salt. */
public class Usuario {
    private final String login;
    private final String senhaHash;
    private final String salt;
    private final Perfil perfil;

    private Usuario(String login, String senhaHash, String salt, Perfil perfil) {
        this.login = login;
        this.senhaHash = senhaHash;
        this.salt = salt;
        this.perfil = perfil;
    }

    public static Usuario novo(String login, String senha, Perfil perfil) throws DadoInvalidoException {
        if (login == null || !login.matches("[A-Za-z0-9_]{3,20}")) {
            throw new DadoInvalidoException("Login deve ter de 3 a 20 caracteres (letras, números ou _).");
        }
        if (senha == null || senha.length() < 6) {
            throw new DadoInvalidoException("A senha deve ter pelo menos 6 caracteres.");
        }
        if (perfil == null) throw new DadoInvalidoException("Perfil é obrigatório.");
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        String salt = toHex(bytes);
        return new Usuario(login, hash(salt, senha), salt, perfil);
    }

    /** Recria um usuário já salvo em arquivo. */
    public static Usuario carregar(String login, String senhaHash, String salt, Perfil perfil)
            throws DadoInvalidoException {
        if (login == null || !login.matches("[A-Za-z0-9_]{3,20}")) {
            throw new DadoInvalidoException("Login salvo inválido.");
        }
        if (senhaHash == null || senhaHash.isEmpty() || salt == null || salt.isEmpty() || perfil == null) {
            throw new DadoInvalidoException("Dados de usuário corrompidos.");
        }
        return new Usuario(login, senhaHash, salt, perfil);
    }

    public boolean autenticar(String senha) {
        return senha != null && hash(salt, senha).equals(senhaHash);
    }

    private static String hash(String salt, String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest((salt + senha).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public String getLogin() { return login; }
    public String getSenhaHash() { return senhaHash; }
    public String getSalt() { return salt; }
    public Perfil getPerfil() { return perfil; }
}
