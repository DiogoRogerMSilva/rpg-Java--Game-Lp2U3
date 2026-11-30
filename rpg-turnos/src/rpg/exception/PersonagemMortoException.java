package rpg.exception;

/** Ação impossível com personagem morto. */
public class PersonagemMortoException extends RpgException {
    public PersonagemMortoException(String mensagem) { super(mensagem); }
}
