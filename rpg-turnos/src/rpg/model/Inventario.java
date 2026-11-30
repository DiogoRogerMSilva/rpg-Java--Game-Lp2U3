package rpg.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import rpg.exception.InventarioCheioException;

/** Mochila do herói, limitada por peso. */
public class Inventario {
    private final List<Item> itens = new ArrayList<>();
    private int capacidade;

    public Inventario(int capacidade) { this.capacidade = Math.max(1, capacidade); }

    /** Regra: o peso total dos itens não pode ultrapassar a capacidade. */
    public void adicionar(Item item) throws InventarioCheioException {
        if (pesoAtual() + item.getPeso() > capacidade) {
            throw new InventarioCheioException("Inventário cheio: " + item.getNome() + " pesa "
                    + item.getPeso() + " e restam " + (capacidade - pesoAtual()) + ".");
        }
        itens.add(item);
    }

    public boolean remover(Item item) { return itens.remove(item); }

    public boolean contem(Item item) { return itens.contains(item); }

    public int pesoAtual() {
        int total = 0;
        for (Item i : itens) total += i.getPeso();
        return total;
    }

    public List<Item> getItens() { return Collections.unmodifiableList(itens); }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = Math.max(1, capacidade); }
}
