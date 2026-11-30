package rpg.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import rpg.enums.Perfil;
import rpg.exception.AcessoNegadoException;
import rpg.exception.AutenticacaoException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.model.Heroi;
import rpg.model.Usuario;
import rpg.repository.UsuarioRepositorio;

/** Autenticação (login/senha) e autorização (perfis ADMIN e JOGADOR). */
public class AuthService {
    private static final int MAX_TENTATIVAS = 3;

    private final UsuarioRepositorio repositorio;
    private final List<Usuario> usuarios;
    private final Map<String, Integer> falhas = new HashMap<>();
    private Usuario logado;

    public AuthService(UsuarioRepositorio repositorio, List<Usuario> usuarios) {
        this.repositorio = repositorio;
        this.usuarios = new ArrayList<>(usuarios);
    }

    /** Garante que exista um administrador para gerenciar o sistema (login: admin / senha: admin123). */
    public void garantirAdminPadrao() throws RpgException {
        boolean temAdmin = usuarios.stream().anyMatch(u -> u.getPerfil() == Perfil.ADMIN);
        if (!temAdmin) {
            usuarios.add(Usuario.novo("admin", "admin123", Perfil.ADMIN));
            repositorio.salvar(usuarios);
        }
    }

    /** Regra: login único. Contas criadas por cadastro livre são sempre JOGADOR. */
    public Usuario cadastrar(String login, String senha) throws RpgException {
        if (buscar(login) != null) throw new OperacaoInvalidaException("Já existe um usuário com o login " + login + ".");
        Usuario novo = Usuario.novo(login, senha, Perfil.JOGADOR);
        usuarios.add(novo);
        repositorio.salvar(usuarios);
        return novo;
    }

    /** Regra: após 3 senhas erradas seguidas a conta fica bloqueada até reiniciar o sistema. */
    public Usuario login(String login, String senha) throws AutenticacaoException {
        Usuario u = buscar(login);
        if (u == null) throw new AutenticacaoException("Login ou senha inválidos.");
        if (falhas.getOrDefault(u.getLogin(), 0) >= MAX_TENTATIVAS) {
            throw new AutenticacaoException("Conta bloqueada por excesso de tentativas.");
        }
        if (!u.autenticar(senha)) {
            falhas.merge(u.getLogin(), 1, Integer::sum);
            throw new AutenticacaoException("Login ou senha inválidos.");
        }
        falhas.remove(u.getLogin());
        logado = u;
        return u;
    }

    public void logout() { logado = null; }

    public Usuario getUsuarioLogado() throws AutenticacaoException {
        if (logado == null) throw new AutenticacaoException("Nenhum usuário autenticado.");
        return logado;
    }

    public void exigirPerfil(Perfil perfil) throws AutenticacaoException, AcessoNegadoException {
        if (getUsuarioLogado().getPerfil() != perfil) {
            throw new AcessoNegadoException("Operação restrita ao perfil " + perfil + ".");
        }
    }

    /** Regra: só o JOGADOR dono do herói pode controlá-lo. */
    public void exigirDono(Heroi heroi) throws AutenticacaoException, AcessoNegadoException {
        exigirPerfil(Perfil.JOGADOR);
        if (!heroi.getDono().getLogin().equals(logado.getLogin())) {
            throw new AcessoNegadoException("Este herói pertence a outro jogador.");
        }
    }

    public List<Usuario> listar() throws RpgException {
        exigirPerfil(Perfil.ADMIN);
        return Collections.unmodifiableList(usuarios);
    }

    private Usuario buscar(String login) {
        for (Usuario u : usuarios) if (u.getLogin().equalsIgnoreCase(login == null ? "" : login.trim())) return u;
        return null;
    }
}
