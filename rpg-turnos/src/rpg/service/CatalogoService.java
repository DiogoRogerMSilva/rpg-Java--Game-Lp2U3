package rpg.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import rpg.enums.Elemento;
import rpg.exception.DadoInvalidoException;
import rpg.exception.EntidadeNaoEncontradaException;
import rpg.model.Arqueiro;
import rpg.model.ClasseRpg;
import rpg.model.Clerigo;
import rpg.model.Guerreiro;
import rpg.model.Magia;
import rpg.model.Mago;
import rpg.model.Raca;

/** Dados fixos do jogo: raças, classes e magias disponíveis. */
public class CatalogoService {
    private final List<Raca> racas = new ArrayList<>();
    private final List<Magia> magias = new ArrayList<>();

    public CatalogoService() {
        try {
            racas.add(new Raca("Humano", 10, 5, 2, 2, 2, 5));
            racas.add(new Raca("Elfo", 0, 15, 0, 4, 4, 15));
            racas.add(new Raca("Anão", 20, 0, 3, 0, 0, 10));
            racas.add(new Raca("Orc", 25, 0, 5, 0, 1, 0));

            magias.add(new Magia("Bola de Fogo", 12, 25, Elemento.FOGO, 1, 1, 40));
            magias.add(new Magia("Luz Sagrada", 14, 28, Elemento.SAGRADO, 1, 1, 40));
            magias.add(new Magia("Lança de Gelo", 10, 22, Elemento.GELO, 1, 1, 60));
            magias.add(new Magia("Tempestade de Gelo", 25, 50, Elemento.GELO, 3, 5, 200));
            magias.add(new Magia("Julgamento", 30, 60, Elemento.SAGRADO, 3, 6, 250));
            magias.add(new Magia("Meteoro", 40, 90, Elemento.FOGO, 4, 10, 500));
        } catch (DadoInvalidoException e) {
            throw new IllegalStateException("Catálogo interno inválido: " + e.getMessage(), e);
        }
    }

    public List<Raca> getRacas() { return Collections.unmodifiableList(racas); }

    public List<Magia> getMagias() { return Collections.unmodifiableList(magias); }

    public List<String> nomesClasses() { return List.of("Guerreiro", "Mago", "Arqueiro", "Clérigo"); }

    public Raca buscarRaca(String nome) throws EntidadeNaoEncontradaException {
        for (Raca r : racas) if (normalizar(r.getNome()).equals(normalizar(nome))) return r;
        throw new EntidadeNaoEncontradaException("Raça não encontrada: " + nome);
    }

    public Magia buscarMagia(String nome) throws EntidadeNaoEncontradaException {
        for (Magia m : magias) if (normalizar(m.getNome()).equals(normalizar(nome))) return m;
        throw new EntidadeNaoEncontradaException("Magia não encontrada: " + nome);
    }

    public ClasseRpg criarClasse(String nome) throws EntidadeNaoEncontradaException {
        switch (normalizar(nome)) {
            case "guerreiro": return new Guerreiro();
            case "mago":      return new Mago();
            case "arqueiro":  return new Arqueiro();
            case "clerigo":   return new Clerigo();
            default: throw new EntidadeNaoEncontradaException("Classe não encontrada: " + nome);
        }
    }

    private static String normalizar(String texto) {
        if (texto == null) return "";
        String semAcento = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase();
    }
}
