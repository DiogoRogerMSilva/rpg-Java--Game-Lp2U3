package rpg.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import rpg.exception.PersistenciaException;
import rpg.exception.RpgException;
import rpg.model.Arma;
import rpg.model.Armadura;
import rpg.model.Heroi;
import rpg.model.Item;
import rpg.model.Usuario;
import rpg.service.CatalogoService;

/**
 * Formato: nome;dono;raca;classe;nivel;xp;ouro;vida;mana;itens(|);arma;armadura;magias(|)
 * Antes de carregar é preciso chamar {@link #definirContexto}, pois o herói referencia outras entidades.
 */
public class HeroiRepositorio extends RepositorioArquivo<Heroi> {
    private Map<String, Usuario> usuarios;
    private Map<String, Item> itens;
    private CatalogoService catalogo;

    public HeroiRepositorio(String caminho) { super(caminho); }

    public void definirContexto(Map<String, Usuario> usuarios, Map<String, Item> itens, CatalogoService catalogo) {
        this.usuarios = usuarios;
        this.itens = itens;
        this.catalogo = catalogo;
    }

    @Override
    protected String serializar(Heroi h) {
        List<String> nomesItens = new ArrayList<>();
        for (Item i : h.getInventario().getItens()) nomesItens.add(i.getNome());
        List<String> nomesMagias = new ArrayList<>();
        h.getMagias().forEach(m -> nomesMagias.add(m.getNome()));
        return String.join(";", h.getNome(), h.getDono().getLogin(), h.getRaca().getNome(), h.getClasse().getNome(),
                String.valueOf(h.getNivel()), String.valueOf(h.getXp()), String.valueOf(h.getOuro()),
                String.valueOf(h.getVida()), String.valueOf(h.getMana()), String.join("|", nomesItens),
                h.getArma() == null ? "" : h.getArma().getNome(),
                h.getArmadura() == null ? "" : h.getArmadura().getNome(),
                String.join("|", nomesMagias));
    }

    /** Itens que o administrador removeu do catálogo desaparecem do herói ao recarregar. */
    @Override
    protected Heroi desserializar(String[] c) throws RpgException {
        if (c.length != 13) throw new PersistenciaException("Número de campos inválido para herói.");
        Usuario dono = buscarUsuario(c[1]);
        if (dono == null) return null;
        Heroi h = new Heroi(c[0], dono, catalogo.buscarRaca(c[2]), catalogo.criarClasse(c[3]));
        h.restaurarEstado(Integer.parseInt(c[4]), Integer.parseInt(c[5]), Integer.parseInt(c[6]),
                Integer.parseInt(c[7]), Integer.parseInt(c[8]));
        for (String nome : c[9].split("\\|")) {
            Item item = itens.get(nome);
            if (!nome.isEmpty() && item != null) h.getInventario().adicionar(item);
        }
        Item arma = itens.get(c[10]);
        Item armadura = itens.get(c[11]);
        h.restaurarEquipados(
                (arma instanceof Arma && h.getInventario().contem(arma)) ? (Arma) arma : null,
                (armadura instanceof Armadura && h.getInventario().contem(armadura)) ? (Armadura) armadura : null);
        for (String nome : c[12].split("\\|")) {
            if (!nome.isEmpty()) h.restaurarMagia(catalogo.buscarMagia(nome));
        }
        return h;
    }

    private Usuario buscarUsuario(String login) {
        Usuario u = usuarios.get(login);
        if (u != null) return u;
        for (Usuario cand : usuarios.values()) {
            if (cand.getLogin().equalsIgnoreCase(login)) return cand;
        }
        return null;
    }
}
