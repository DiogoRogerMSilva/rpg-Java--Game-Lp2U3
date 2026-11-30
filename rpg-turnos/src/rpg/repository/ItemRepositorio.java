package rpg.repository;

import rpg.enums.Elemento;
import rpg.enums.TipoArma;
import rpg.exception.PersistenciaException;
import rpg.exception.RpgException;
import rpg.model.Arma;
import rpg.model.Armadura;
import rpg.model.Item;
import rpg.model.Pocao;

/** Formato: TIPO;nome;preco;peso;nivelMin;campos específicos... */
public class ItemRepositorio extends RepositorioArquivo<Item> {
    public ItemRepositorio(String caminho) { super(caminho); }

    @Override
    protected String serializar(Item i) {
        String base = String.join(";", i.getTipo(), i.getNome(), String.valueOf(i.getPreco()),
                String.valueOf(i.getPeso()), String.valueOf(i.getNivelMinimo()));
        if (i instanceof Arma) {
            Arma a = (Arma) i;
            return base + ";" + a.getDano() + ";" + a.getTipoArma() + ";" + a.getElemento();
        }
        if (i instanceof Armadura) {
            Armadura a = (Armadura) i;
            return base + ";" + a.getDefesa() + ";" + a.isPesada();
        }
        Pocao p = (Pocao) i;
        return base + ";" + p.getVidaCura() + ";" + p.getManaCura();
    }

    @Override
    protected Item desserializar(String[] c) throws RpgException {
        if (c.length < 7) throw new PersistenciaException("Número de campos inválido para item.");
        int preco = Integer.parseInt(c[2]);
        int peso = Integer.parseInt(c[3]);
        int nivel = Integer.parseInt(c[4]);
        switch (c[0]) {
            case "Arma":
                if (c.length != 8) throw new PersistenciaException("Número de campos inválido para arma.");
                return new Arma(c[1], preco, peso, nivel, Integer.parseInt(c[5]),
                        TipoArma.valueOf(c[6]), Elemento.valueOf(c[7]));
            case "Armadura":
                if (c.length != 7) throw new PersistenciaException("Número de campos inválido para armadura.");
                return new Armadura(c[1], preco, peso, nivel, Integer.parseInt(c[5]), Boolean.parseBoolean(c[6]));
            case "Poção":
                if (c.length != 7) throw new PersistenciaException("Número de campos inválido para poção.");
                return new Pocao(c[1], preco, peso, nivel, Integer.parseInt(c[5]), Integer.parseInt(c[6]));
            default:
                throw new PersistenciaException("Tipo de item desconhecido: " + c[0]);
        }
    }
}
