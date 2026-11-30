package rpg.repository;

import rpg.enums.Elemento;
import rpg.exception.PersistenciaException;
import rpg.exception.RpgException;
import rpg.model.Chefe;
import rpg.model.Inimigo;

/** Formato: TIPO;nome;nivel;vida;forca;defesa;xp;ouro;elemento;resistencia[;danoEspecial] */
public class InimigoRepositorio extends RepositorioArquivo<Inimigo> {
    public InimigoRepositorio(String caminho) { super(caminho); }

    @Override
    protected String serializar(Inimigo i) {
        String base = String.join(";", i.getTipo(), i.getNome(), String.valueOf(i.getNivel()),
                String.valueOf(i.getVidaMax()), String.valueOf(i.getForca()), String.valueOf(i.getDefesa()),
                String.valueOf(i.getRecompensaXp()), String.valueOf(i.getRecompensaOuro()),
                i.getElemento().name(), String.valueOf(i.getResistenciaMagica()));
        return (i instanceof Chefe) ? base + ";" + ((Chefe) i).getDanoEspecial() : base;
    }

    @Override
    protected Inimigo desserializar(String[] c) throws RpgException {
        if (c.length < 10) throw new PersistenciaException("Número de campos inválido para inimigo.");
        int nivel = Integer.parseInt(c[2]);
        int vida = Integer.parseInt(c[3]);
        int forca = Integer.parseInt(c[4]);
        int defesa = Integer.parseInt(c[5]);
        int xp = Integer.parseInt(c[6]);
        int ouro = Integer.parseInt(c[7]);
        Elemento el = Elemento.valueOf(c[8]);
        int res = Integer.parseInt(c[9]);
        switch (c[0]) {
            case "Inimigo":
                if (c.length != 10) throw new PersistenciaException("Número de campos inválido para inimigo.");
                return new Inimigo(c[1], nivel, vida, forca, defesa, xp, ouro, el, res);
            case "Chefe":
                if (c.length != 11) throw new PersistenciaException("Número de campos inválido para chefe.");
                return new Chefe(c[1], nivel, vida, forca, defesa, xp, ouro, el, res, Integer.parseInt(c[10]));
            default:
                throw new PersistenciaException("Tipo de inimigo desconhecido: " + c[0]);
        }
    }
}
