package rpg.service;

import java.util.ArrayList;
import java.util.List;
import rpg.enums.Elemento;
import rpg.enums.Perfil;
import rpg.enums.TipoArma;
import rpg.exception.EntidadeNaoEncontradaException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.model.Arma;
import rpg.model.Armadura;
import rpg.model.Item;
import rpg.model.Pocao;
import rpg.repository.ItemRepositorio;

/** Catálogo de itens: leitura para todos os perfis, alteração só para ADMIN. */
public class ItemService {
    private final ItemRepositorio repositorio;
    private final List<Item> itens;
    private final AuthService auth;

    public ItemService(ItemRepositorio repositorio, List<Item> itens, AuthService auth) {
        this.repositorio = repositorio;
        this.itens = new ArrayList<>(itens);
        this.auth = auth;
    }

    public Arma criarArma(String nome, int preco, int peso, int nivel, int dano, TipoArma tipo, Elemento el) throws RpgException {
        return adicionar(new Arma(nome, preco, peso, nivel, dano, tipo, el));
    }

    public Armadura criarArmadura(String nome, int preco, int peso, int nivel, int defesa, boolean pesada) throws RpgException {
        return adicionar(new Armadura(nome, preco, peso, nivel, defesa, pesada));
    }

    public Pocao criarPocao(String nome, int preco, int peso, int nivel, int vida, int mana) throws RpgException {
        return adicionar(new Pocao(nome, preco, peso, nivel, vida, mana));
    }

    /** Regra: nome de item único no catálogo. */
    private <T extends Item> T adicionar(T item) throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        if (existe(item.getNome())) throw new OperacaoInvalidaException("Já existe um item chamado " + item.getNome() + ".");
        itens.add(item);
        persistir();
        return item;
    }

    public List<Item> listar() { return new ArrayList<>(itens); }

    public Item buscar(String nome) throws EntidadeNaoEncontradaException {
        for (Item i : itens) if (i.getNome().equalsIgnoreCase(nome == null ? "" : nome.trim())) return i;
        throw new EntidadeNaoEncontradaException("Item não encontrado: " + nome);
    }

    public void editarPreco(String nome, int novoPreco) throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        buscar(nome).setPreco(novoPreco);
        persistir();
    }

    public void remover(String nome) throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        itens.remove(buscar(nome));
        persistir();
    }

    public void persistir() throws RpgException { repositorio.salvar(itens); }

    private boolean existe(String nome) {
        for (Item i : itens) if (i.getNome().equalsIgnoreCase(nome)) return true;
        return false;
    }
}
