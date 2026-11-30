package rpg.model;

import java.time.LocalDateTime;
import rpg.enums.EstadoBatalha;

/** Resumo imutável de uma batalha finalizada (histórico e relatórios). */
public class RegistroBatalha {
    private final LocalDateTime data;
    private final String heroi;
    private final String inimigo;
    private final EstadoBatalha resultado;
    private final int turnos;
    private final int danoCausado;
    private final int danoSofrido;
    private final int xpGanho;
    private final int ouroGanho;

    public RegistroBatalha(LocalDateTime data, String heroi, String inimigo, EstadoBatalha resultado,
                           int turnos, int danoCausado, int danoSofrido, int xpGanho, int ouroGanho) {
        if (data == null || resultado == null || !resultado.isFinal()) {
            throw new IllegalArgumentException("Data e resultado final são obrigatórios.");
        }
        if (heroi == null || heroi.isBlank() || heroi.contains(";")
                || inimigo == null || inimigo.isBlank() || inimigo.contains(";")) {
            throw new IllegalArgumentException("Nomes de herói e inimigo inválidos.");
        }
        if (turnos < 1 || danoCausado < 0 || danoSofrido < 0 || xpGanho < 0 || ouroGanho < 0) {
            throw new IllegalArgumentException("Contadores da batalha inválidos.");
        }
        this.data = data;
        this.heroi = heroi;
        this.inimigo = inimigo;
        this.resultado = resultado;
        this.turnos = turnos;
        this.danoCausado = danoCausado;
        this.danoSofrido = danoSofrido;
        this.xpGanho = xpGanho;
        this.ouroGanho = ouroGanho;
    }

    public LocalDateTime getData() { return data; }
    public String getHeroi() { return heroi; }
    public String getInimigo() { return inimigo; }
    public EstadoBatalha getResultado() { return resultado; }
    public int getTurnos() { return turnos; }
    public int getDanoCausado() { return danoCausado; }
    public int getDanoSofrido() { return danoSofrido; }
    public int getXpGanho() { return xpGanho; }
    public int getOuroGanho() { return ouroGanho; }
}
