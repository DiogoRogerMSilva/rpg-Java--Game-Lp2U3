package rpg.exception;

/** Item incompatível com a classe do herói. */
public class ItemIncompativelException extends RpgException {
    public ItemIncompativelException(String mensagem) { super(mensagem); }
}
