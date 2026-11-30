package rpg.model;

import java.util.Set;
import rpg.enums.TipoArma;
import rpg.exception.RpgException;

/** Classe de personagem (Guerreiro, Mago, ...). Define atributos base e regras próprias. */
public abstract class ClasseRpg {
    private final String nome;
    private final int vidaBase;
    private final int manaBase;
    private final int forcaBase;
    private final int inteligenciaBase;
    private final int agilidadeBase;
    private final int defesaBase;

    protected ClasseRpg(String nome, int vidaBase, int manaBase, int forcaBase, int inteligenciaBase,
                        int agilidadeBase, int defesaBase) {
        this.nome = nome;
        this.vidaBase = vidaBase;
        this.manaBase = manaBase;
        this.forcaBase = forcaBase;
        this.inteligenciaBase = inteligenciaBase;
        this.agilidadeBase = agilidadeBase;
        this.defesaBase = defesaBase;
    }

    /** Ganhos por nível: {vida, mana, força, inteligência, agilidade, defesa}. */
    public abstract int[] bonusPorNivel();

    /** Multiplicador aplicado ao dano das magias. */
    public abstract double getMultiplicadorMagico();

    public abstract Set<TipoArma> getArmasPermitidas();

    public abstract boolean aceitaArmaduraPesada();

    public abstract String getNomeHabilidade();

    public abstract int getCustoHabilidade();

    /** Habilidade exclusiva da classe, usada em combate. */
    public abstract String usarHabilidade(Heroi heroi, Personagem alvo) throws RpgException;

    /** Nome da magia que a classe já conhece ao ser criada (ou null). */
    public String getMagiaInicial() { return null; }

    public boolean permite(TipoArma tipo) { return getArmasPermitidas().contains(tipo); }

    public String getNome() { return nome; }
    public int getVidaBase() { return vidaBase; }
    public int getManaBase() { return manaBase; }
    public int getForcaBase() { return forcaBase; }
    public int getInteligenciaBase() { return inteligenciaBase; }
    public int getAgilidadeBase() { return agilidadeBase; }
    public int getDefesaBase() { return defesaBase; }
}
