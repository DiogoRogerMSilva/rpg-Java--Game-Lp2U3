package rpg.service;

import rpg.exception.InventarioCheioException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.model.Heroi;
import rpg.model.Item;
import rpg.model.Magia;

/** Operações que cruzam herói, inventário, itens e magias: compra, aprendizado, descanso e ressurreição. */
public class LojaService {
    private final AuthService auth;
    private final HeroiService herois;
    private final ItemService itens;
    private final CatalogoService catalogo;

    public LojaService(AuthService auth, HeroiService herois, ItemService itens, CatalogoService catalogo) {
        this.auth = auth;
        this.herois = herois;
        this.itens = itens;
        this.catalogo = catalogo;
    }

    /** Regras: herói vivo, ouro suficiente e espaço no inventário. Se não couber, o ouro é devolvido. */
    public Item comprar(Heroi heroi, String nomeItem) throws RpgException {
        auth.exigirDono(heroi);
        heroi.exigirVivo();
        Item item = itens.buscar(nomeItem);
        heroi.gastarOuro(item.getPreco());
        try {
            heroi.getInventario().adicionar(item);
        } catch (InventarioCheioException e) {
            heroi.ganharOuro(item.getPreco());
            throw e;
        }
        herois.persistir();
        return item;
    }

    /** Regras: nível mínimo, magia ainda desconhecida e ouro suficiente. */
    public Magia aprenderMagia(Heroi heroi, String nomeMagia) throws RpgException {
        auth.exigirDono(heroi);
        heroi.exigirVivo();
        Magia magia = catalogo.buscarMagia(nomeMagia);
        if (heroi.getMagias().contains(magia)) {
            throw new OperacaoInvalidaException(heroi.getNome() + " já conhece " + magia.getNome() + ".");
        }
        heroi.gastarOuro(magia.getPrecoOuro());
        try {
            heroi.aprenderMagia(magia);
        } catch (RpgException e) {
            heroi.ganharOuro(magia.getPrecoOuro());
            throw e;
        }
        herois.persistir();
        return magia;
    }

    public void descansar(Heroi heroi) throws RpgException {
        auth.exigirDono(heroi);
        heroi.descansar();
        herois.persistir();
    }

    /** @return ouro pago na ressurreição */
    public int ressuscitar(Heroi heroi) throws RpgException {
        auth.exigirDono(heroi);
        int custo = heroi.ressuscitar();
        herois.persistir();
        return custo;
    }
}
