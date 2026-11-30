package rpg.util;

import rpg.exception.DadoInvalidoException;

/** Validações de TIPO de dado (não são regras de negócio). */
public final class Validador {
    private Validador() { }

    public static String nome(String valor, String campo) throws DadoInvalidoException {
        if (valor == null || !valor.trim().matches("[\\p{L}0-9 '\\-]{2,30}")) {
            throw new DadoInvalidoException(campo + " deve ter de 2 a 30 caracteres "
                    + "(letras, números, espaço, ' ou -).");
        }
        return valor.trim();
    }

    public static int naoNegativo(int valor, String campo) throws DadoInvalidoException {
        if (valor < 0) throw new DadoInvalidoException(campo + " não pode ser negativo.");
        return valor;
    }

    public static int positivo(int valor, String campo) throws DadoInvalidoException {
        if (valor <= 0) throw new DadoInvalidoException(campo + " deve ser maior que zero.");
        return valor;
    }
}
