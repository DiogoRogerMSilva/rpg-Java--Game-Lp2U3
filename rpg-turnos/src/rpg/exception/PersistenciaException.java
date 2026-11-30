package rpg.exception;

/** Erro ao ler ou gravar arquivos de dados. */
public class PersistenciaException extends RpgException {
    public PersistenciaException(String mensagem) { super(mensagem); }
    public PersistenciaException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
