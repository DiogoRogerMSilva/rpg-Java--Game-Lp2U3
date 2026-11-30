package rpg.model;

import java.util.Locale;
import java.util.Objects;
import rpg.enums.Elemento;
import rpg.exception.DadoInvalidoException;
import rpg.util.Validador;

/** Magia que um herói pode aprender e lançar (custa mana e tem tempo de recarga). */
public class Magia {
    private final String nome;
    private final int custoMana;
    private final int danoBase;
    private final Elemento elemento;
    private final int recarga;
    private final int nivelMinimo;
    private final int precoOuro;

    public Magia(String nome, int custoMana, int danoBase, Elemento elemento, int recarga,
                 int nivelMinimo, int precoOuro) throws DadoInvalidoException {
        this.nome = Validador.nome(nome, "Nome da magia");
        this.custoMana = Validador.naoNegativo(custoMana, "Custo de mana");
        this.danoBase = Validador.positivo(danoBase, "Dano da magia");
        if (elemento == null) throw new DadoInvalidoException("Elemento da magia é obrigatório.");
        this.elemento = elemento;
        this.recarga = Validador.naoNegativo(recarga, "Recarga");
        this.nivelMinimo = Validador.positivo(nivelMinimo, "Nível mínimo");
        this.precoOuro = Validador.naoNegativo(precoOuro, "Preço");
    }

    public String getNome() { return nome; }
    public int getCustoMana() { return custoMana; }
    public int getDanoBase() { return danoBase; }
    public Elemento getElemento() { return elemento; }
    public int getRecarga() { return recarga; }
    public int getNivelMinimo() { return nivelMinimo; }
    public int getPrecoOuro() { return precoOuro; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Magia)) return false;
        Magia outra = (Magia) o;
        return Objects.equals(nome.toLowerCase(Locale.ROOT), outra.nome.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return nome + " [" + elemento + "] dano " + danoBase + ", mana " + custoMana
                + ", recarga " + recarga + ", nível " + nivelMinimo + ", preço " + precoOuro + " ouro";
    }
}
