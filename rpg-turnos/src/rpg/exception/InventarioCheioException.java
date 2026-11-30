package rpg.exception;

/** Inventário sem capacidade de peso suficiente. */
public class InventarioCheioException extends RpgException {
    public InventarioCheioException(String mensagem) { super(mensagem); }
}
