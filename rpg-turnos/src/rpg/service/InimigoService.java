package rpg.service;

import java.util.ArrayList;
import java.util.List;
import rpg.enums.Elemento;
import rpg.enums.Perfil;
import rpg.exception.EntidadeNaoEncontradaException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.model.Chefe;
import rpg.model.Inimigo;
import rpg.repository.InimigoRepositorio;

public class InimigoService {
    private final InimigoRepositorio repositorio;
    private final List<Inimigo> inimigos;
    private final AuthService auth;

    public InimigoService(InimigoRepositorio repositorio, List<Inimigo> inimigos, AuthService auth) {
        this.repositorio = repositorio;
        this.inimigos = new ArrayList<>(inimigos);
        this.auth = auth;
    }

    public Inimigo criarInimigo(String nome, int nivel, int vida, int forca, int defesa, int xp, int ouro,
                                Elemento el, int resistencia) throws RpgException {
        return adicionar(new Inimigo(nome, nivel, vida, forca, defesa, xp, ouro, el, resistencia));
    }

    public Chefe criarChefe(String nome, int nivel, int vida, int forca, int defesa, int xp, int ouro,
                            Elemento el, int resistencia, int danoEspecial) throws RpgException {
        return adicionar(new Chefe(nome, nivel, vida, forca, defesa, xp, ouro, el, resistencia, danoEspecial));
    }

    private <T extends Inimigo> T adicionar(T inimigo) throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        for (Inimigo i : inimigos) {
            if (i.getNome().equalsIgnoreCase(inimigo.getNome())) {
                throw new OperacaoInvalidaException("Já existe um inimigo chamado " + inimigo.getNome() + ".");
            }
        }
        inimigos.add(inimigo);
        persistir();
        return inimigo;
    }

    public List<Inimigo> listar() { return new ArrayList<>(inimigos); }

    public Inimigo buscar(String nome) throws EntidadeNaoEncontradaException {
        for (Inimigo i : inimigos) if (i.getNome().equalsIgnoreCase(nome == null ? "" : nome.trim())) return i;
        throw new EntidadeNaoEncontradaException("Inimigo não encontrado: " + nome);
    }

    public void editarRecompensas(String nome, int xp, int ouro) throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        buscar(nome).alterarRecompensas(xp, ouro);
        persistir();
    }

    public void remover(String nome) throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        inimigos.remove(buscar(nome));
        persistir();
    }

    public void persistir() throws RpgException { repositorio.salvar(inimigos); }
}
