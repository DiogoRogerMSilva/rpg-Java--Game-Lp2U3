package rpg.service;

import java.util.ArrayList;
import java.util.List;
import rpg.enums.Elemento;
import rpg.enums.TipoArma;
import rpg.exception.DadoInvalidoException;
import rpg.model.Arma;
import rpg.model.Armadura;
import rpg.model.Chefe;
import rpg.model.Inimigo;
import rpg.model.Item;
import rpg.model.Pocao;

/** Conteúdo inicial criado na primeira execução (quando os arquivos ainda não existem). */
public final class SeedData {
    private SeedData() { }

    public static List<Item> itensPadrao() throws DadoInvalidoException {
        List<Item> l = new ArrayList<>();
        l.add(new Arma("Espada de Ferro", 60, 6, 1, 8, TipoArma.ESPADA, Elemento.FISICO));
        l.add(new Arma("Machado de Guerra", 120, 9, 3, 12, TipoArma.MACHADO, Elemento.FISICO));
        l.add(new Arma("Maça Sagrada", 90, 7, 1, 9, TipoArma.MACA, Elemento.SAGRADO));
        l.add(new Arma("Arco Curto", 70, 3, 1, 8, TipoArma.ARCO, Elemento.FISICO));
        l.add(new Arma("Arco Longo", 180, 4, 5, 14, TipoArma.ARCO, Elemento.FISICO));
        l.add(new Arma("Cajado de Aprendiz", 50, 3, 1, 6, TipoArma.CAJADO, Elemento.FISICO));
        l.add(new Arma("Cajado Glacial", 200, 4, 5, 12, TipoArma.CAJADO, Elemento.GELO));
        l.add(new Arma("Espada Flamejante", 400, 7, 8, 16, TipoArma.ESPADA, Elemento.FOGO));
        l.add(new Armadura("Manto Arcano", 60, 2, 1, 3, false));
        l.add(new Armadura("Couraça de Couro", 70, 5, 1, 4, false));
        l.add(new Armadura("Cota de Malha", 150, 12, 3, 9, true));
        l.add(new Armadura("Armadura de Placas", 400, 20, 8, 16, true));
        l.add(new Pocao("Poção de Cura", 25, 1, 1, 40, 0));
        l.add(new Pocao("Poção de Mana", 25, 1, 1, 0, 40));
        l.add(new Pocao("Poção de Cura Maior", 60, 1, 3, 100, 0));
        l.add(new Pocao("Elixir Completo", 90, 1, 5, 80, 80));
        return l;
    }

    public static List<Inimigo> inimigosPadrao() throws DadoInvalidoException {
        List<Inimigo> l = new ArrayList<>();
        l.add(new Inimigo("Goblin", 1, 40, 5, 2, 30, 15, Elemento.FISICO, 0));
        l.add(new Inimigo("Lobo Sombrio", 2, 60, 8, 3, 50, 25, Elemento.FISICO, 5));
        l.add(new Inimigo("Esqueleto Mago", 3, 70, 10, 4, 70, 35, Elemento.GELO, 20));
        l.add(new Inimigo("Troll", 5, 150, 16, 8, 140, 80, Elemento.FISICO, 5));
        l.add(new Inimigo("Golem de Fogo", 7, 220, 20, 10, 220, 130, Elemento.FOGO, 30));
        l.add(new Chefe("Rei Lich", 8, 400, 22, 10, 500, 350, Elemento.GELO, 35, 30));
        l.add(new Chefe("Dragão Ancião", 10, 600, 28, 14, 800, 500, Elemento.FOGO, 40, 40));
        return l;
    }
}
