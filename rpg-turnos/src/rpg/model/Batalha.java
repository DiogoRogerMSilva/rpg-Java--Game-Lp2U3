package rpg.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import rpg.enums.EstadoBatalha;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.PersonagemMortoException;
import rpg.exception.RpgException;
import rpg.exception.TransicaoInvalidaException;

/**
 * Batalha por turnos entre um herói e um inimigo. É a classe com ESTADO DINÂMICO:
 * toda mudança passa por {@link #mudarEstado(EstadoBatalha)}, que aplica as regras de transição.
 */
public class Batalha {
    private interface AcaoHeroi { String executar() throws RpgException; }

    private final Heroi heroi;
    private final Inimigo inimigo;
    private final Random rnd;
    private final List<String> log = new ArrayList<>();
    private EstadoBatalha estado = EstadoBatalha.PREPARANDO;
    private int turno = 1;
    private int danoCausado;
    private int danoSofrido;
    private int xpGanho;
    private int ouroGanho;

    public Batalha(Heroi heroi, Inimigo inimigo, Random rnd) throws PersonagemMortoException {
        heroi.exigirVivo();
        this.heroi = heroi;
        this.inimigo = inimigo;
        this.rnd = rnd;
    }

    public void iniciar() throws TransicaoInvalidaException {
        heroi.limparRecargas();
        mudarEstado(EstadoBatalha.TURNO_HEROI);
        log.add("Batalha iniciada: " + heroi.getNome() + " vs " + inimigo.getNome() + "!");
    }

    // ---------- Ações do herói (só no TURNO_HEROI) ----------

    public void atacar() throws RpgException {
        exigirTurnoDoHeroi();
        executar(() -> {
            int causado = inimigo.receberDano(heroi.calcularDanoAtaque(), heroi.getElementoAtaque());
            return heroi.getNome() + " ataca e causa " + causado + " de dano.";
        });
    }

    public void usarHabilidade() throws RpgException {
        exigirTurnoDoHeroi();
        executar(() -> heroi.usarHabilidadeDeClasse(inimigo));
    }

    public void lancarMagia(Magia magia) throws RpgException {
        exigirTurnoDoHeroi();
        executar(() -> heroi.lancarMagia(magia, inimigo));
    }

    public void usarItem(Item item) throws RpgException {
        exigirTurnoDoHeroi();
        executar(() -> heroi.usarItem(item));
    }

    /** Regra: chefes não permitem fuga; nos demais a chance é 30% + 2 x agilidade (máx. 90%). */
    public void fugir() throws RpgException {
        exigirTurnoDoHeroi();
        if (!inimigo.permiteFuga()) {
            throw new OperacaoInvalidaException("Não é possível fugir de " + inimigo.getNome() + "!");
        }
        int chance = Math.min(90, 30 + heroi.getAgilidade() * 2);
        if (rnd.nextInt(100) < chance) {
            log.add(heroi.getNome() + " conseguiu fugir!");
            mudarEstado(EstadoBatalha.FUGA);
        } else {
            log.add(heroi.getNome() + " tentou fugir, mas falhou!");
            mudarEstado(EstadoBatalha.TURNO_INIMIGO);
            turnoDoInimigo();
        }
    }

    // ---------- Máquina de estados ----------

    /** Uma ação que lança exceção NÃO consome o turno: o estado só muda se ela der certo. */
    private void executar(AcaoHeroi acao) throws RpgException {
        int vidaInimigoAntes = inimigo.getVida();
        String mensagem = acao.executar();
        danoCausado += vidaInimigoAntes - inimigo.getVida();
        log.add(mensagem);
        if (!inimigo.estaVivo()) {
            mudarEstado(EstadoBatalha.VITORIA);
            xpGanho = inimigo.getRecompensaXp();
            ouroGanho = inimigo.getRecompensaOuro();
            int niveis = heroi.ganharXp(xpGanho);
            heroi.ganharOuro(ouroGanho);
            log.add(inimigo.getNome() + " foi derrotado! +" + xpGanho + " XP, +" + ouroGanho + " ouro.");
            if (niveis > 0) log.add(heroi.getNome() + " subiu para o nível " + heroi.getNivel() + "!");
            return;
        }
        mudarEstado(EstadoBatalha.TURNO_INIMIGO);
        turnoDoInimigo();
    }

    private void turnoDoInimigo() throws TransicaoInvalidaException {
        int vidaAntes = heroi.getVida();
        log.add(inimigo.executarTurno(heroi, rnd));
        danoSofrido += vidaAntes - heroi.getVida();
        if (!heroi.estaVivo()) {
            mudarEstado(EstadoBatalha.DERROTA);
            heroi.aplicarPenalidadeDerrota();
            log.add(heroi.getNome() + " foi derrotado e perdeu parte do ouro...");
        } else {
            heroi.passarTurno();
            turno++;
            mudarEstado(EstadoBatalha.TURNO_HEROI);
        }
    }

    private void mudarEstado(EstadoBatalha novo) throws TransicaoInvalidaException {
        if (!estado.podeIrPara(novo)) throw new TransicaoInvalidaException(estado, novo);
        estado = novo;
        if (novo.isFinal()) heroi.limparRecargas();
    }

    private void exigirTurnoDoHeroi() throws TransicaoInvalidaException {
        if (estado != EstadoBatalha.TURNO_HEROI) {
            throw new TransicaoInvalidaException("O herói não pode agir no estado " + estado + ".");
        }
    }

    /** Só batalhas finalizadas geram registro. */
    public RegistroBatalha gerarRegistro() throws OperacaoInvalidaException {
        if (!estado.isFinal()) throw new OperacaoInvalidaException("A batalha ainda não terminou.");
        return new RegistroBatalha(LocalDateTime.now().withNano(0), heroi.getNome(), inimigo.getNome(),
                estado, turno, danoCausado, danoSofrido, xpGanho, ouroGanho);
    }

    public Heroi getHeroi() { return heroi; }
    public Inimigo getInimigo() { return inimigo; }
    public EstadoBatalha getEstado() { return estado; }
    public int getTurno() { return turno; }
    public List<String> getLog() { return Collections.unmodifiableList(log); }
}
