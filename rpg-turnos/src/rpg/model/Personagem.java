package rpg.model;

import java.util.Objects;
import rpg.enums.Elemento;
import rpg.exception.DadoInvalidoException;
import rpg.exception.ManaInsuficienteException;
import rpg.exception.PersonagemMortoException;
import rpg.util.Validador;

/** Base de todo ser que participa de uma batalha. Todos os atributos são encapsulados. */
public abstract class Personagem {
    private String nome;
    private int nivel;
    private int vidaMax;
    private int vida;
    private int manaMax;
    private int mana;
    private int forca;
    private int inteligencia;
    private int agilidade;
    private int defesa;

    protected Personagem(String nome, int nivel, int vidaMax, int manaMax, int forca,
                         int inteligencia, int agilidade, int defesa) throws DadoInvalidoException {
        this.nome = Validador.nome(nome, "Nome");
        this.nivel = Validador.positivo(nivel, "Nível");
        this.vidaMax = Validador.positivo(vidaMax, "Vida máxima");
        this.manaMax = Validador.naoNegativo(manaMax, "Mana máxima");
        this.forca = Validador.naoNegativo(forca, "Força");
        this.inteligencia = Validador.naoNegativo(inteligencia, "Inteligência");
        this.agilidade = Validador.naoNegativo(agilidade, "Agilidade");
        this.defesa = Validador.naoNegativo(defesa, "Defesa");
        this.vida = vidaMax;
        this.mana = manaMax;
    }

    /** Ataque básico; cada tipo de personagem calcula de um jeito (polimorfismo). */
    public abstract int calcularDanoAtaque();

    public int getDefesaTotal() { return defesa; }

    /** Resistência mágica em porcentagem (0 a 100). */
    public int getResistenciaMagica() { return 0; }

    /**
     * Regra: dano físico é reduzido pela metade da defesa; dano elemental é reduzido
     * pela resistência mágica (máx. 75%). Todo golpe causa no mínimo 1 de dano.
     * @return dano efetivamente causado
     */
    public int receberDano(int dano, Elemento elemento) {
        Objects.requireNonNull(elemento, "Elemento do dano é obrigatório.");
        int bruto = Math.max(0, dano);
        int reduzido;
        if (elemento == Elemento.FISICO) {
            reduzido = bruto - getDefesaTotal() / 2;
        } else {
            reduzido = bruto * (100 - Math.min(75, getResistenciaMagica())) / 100;
        }
        reduzido = Math.max(1, reduzido);
        int antes = vida;
        vida = Math.max(0, vida - reduzido);
        return antes - vida;
    }

    /** Regra: personagem morto não pode ser curado e a cura nunca ultrapassa a vida máxima. */
    public void curar(int quantidade) throws PersonagemMortoException {
        exigirVivo();
        vida = Math.min(vidaMax, vida + Math.max(0, quantidade));
    }

    public void restaurarMana(int quantidade) {
        mana = Math.min(manaMax, mana + Math.max(0, quantidade));
    }

    public void gastarMana(int custo) throws ManaInsuficienteException {
        if (custo > mana) throw new ManaInsuficienteException(custo, mana);
        mana -= custo;
    }

    public void exigirVivo() throws PersonagemMortoException {
        if (!estaVivo()) throw new PersonagemMortoException(nome + " está morto e não pode agir.");
    }

    public boolean estaVivo() { return vida > 0; }

    public void restaurarTotalmente() {
        vida = vidaMax;
        mana = manaMax;
    }

    protected void aplicarBonus(int dVida, int dMana, int dForca, int dInt, int dAgi, int dDef) {
        vidaMax += dVida;
        vida += dVida;
        manaMax += dMana;
        mana += dMana;
        forca += dForca;
        inteligencia += dInt;
        agilidade += dAgi;
        defesa += dDef;
    }

    protected void incrementarNivel() { nivel++; }

    protected void definirVida(int novaVida) { vida = Math.max(0, Math.min(vidaMax, novaVida)); }

    protected void definirMana(int novaMana) { mana = Math.max(0, Math.min(manaMax, novaMana)); }

    public void renomear(String novoNome) throws DadoInvalidoException {
        this.nome = Validador.nome(novoNome, "Nome");
    }

    public String getNome() { return nome; }
    public int getNivel() { return nivel; }
    public int getVida() { return vida; }
    public int getVidaMax() { return vidaMax; }
    public int getMana() { return mana; }
    public int getManaMax() { return manaMax; }
    public int getForca() { return forca; }
    public int getInteligencia() { return inteligencia; }
    public int getAgilidade() { return agilidade; }
    public int getDefesa() { return defesa; }
}
