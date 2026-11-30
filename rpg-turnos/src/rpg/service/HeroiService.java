package rpg.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import rpg.enums.Perfil;
import rpg.exception.EntidadeNaoEncontradaException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.model.Heroi;
import rpg.model.ClasseRpg;
import rpg.model.Usuario;
import rpg.repository.HeroiRepositorio;
import rpg.util.Validador;

public class HeroiService {
    private static final int MAX_HEROIS_POR_JOGADOR = 3;

    private final HeroiRepositorio repositorio;
    private final List<Heroi> herois;
    private final AuthService auth;
    private final CatalogoService catalogo;

    public HeroiService(HeroiRepositorio repositorio, List<Heroi> herois, AuthService auth, CatalogoService catalogo) {
        this.repositorio = repositorio;
        this.herois = new ArrayList<>(herois);
        this.auth = auth;
        this.catalogo = catalogo;
    }

    /** Regras: máximo de 3 heróis por jogador; nome de herói único no sistema. */
    public Heroi criar(String nome, String racaNome, String classeNome) throws RpgException {
        auth.exigirPerfil(Perfil.JOGADOR);
        Usuario usuario = auth.getUsuarioLogado();
        if (listarMeus().size() >= MAX_HEROIS_POR_JOGADOR) {
            throw new OperacaoInvalidaException("Limite de " + MAX_HEROIS_POR_JOGADOR + " heróis por jogador atingido.");
        }
        String nomeValido = Validador.nome(nome, "Nome do herói");
        garantirNomeLivre(nomeValido);
        ClasseRpg classe = catalogo.criarClasse(classeNome);
        Heroi heroi = new Heroi(nomeValido, usuario, catalogo.buscarRaca(racaNome), classe);
        if (classe.getMagiaInicial() != null) heroi.aprenderMagia(catalogo.buscarMagia(classe.getMagiaInicial()));
        herois.add(heroi);
        persistir();
        return heroi;
    }

    public List<Heroi> listarMeus() throws RpgException {
        String login = auth.getUsuarioLogado().getLogin();
        return herois.stream().filter(h -> h.getDono().getLogin().equals(login)).collect(Collectors.toList());
    }

    public List<Heroi> listarTodos() throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        return new ArrayList<>(herois);
    }

    /** Lista sem restrição de perfil, usada no ranking (somente leitura). */
    public List<Heroi> listarParaRanking() { return new ArrayList<>(herois); }

    public Heroi buscarMeu(String nome) throws RpgException {
        for (Heroi h : listarMeus()) if (h.getNome().equalsIgnoreCase(nome == null ? "" : nome.trim())) return h;
        throw new EntidadeNaoEncontradaException("Herói não encontrado: " + nome);
    }

    public void renomear(Heroi heroi, String novoNome) throws RpgException {
        auth.exigirDono(heroi);
        String nomeValido = Validador.nome(novoNome, "Nome do herói");
        if (!nomeValido.equalsIgnoreCase(heroi.getNome())) garantirNomeLivre(nomeValido);
        heroi.renomear(nomeValido);
        persistir();
    }

    public void remover(Heroi heroi) throws RpgException {
        auth.exigirDono(heroi);
        herois.remove(heroi);
        persistir();
    }

    public void persistir() throws RpgException { repositorio.salvar(herois); }

    private void garantirNomeLivre(String nome) throws OperacaoInvalidaException {
        for (Heroi h : herois) {
            if (h.getNome().equalsIgnoreCase(nome)) throw new OperacaoInvalidaException("Já existe um herói chamado " + nome + ".");
        }
    }
}
