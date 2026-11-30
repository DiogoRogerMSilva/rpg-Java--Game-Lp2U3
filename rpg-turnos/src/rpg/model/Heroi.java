package rpg.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import rpg.enums.Elemento;
import rpg.exception.DadoInvalidoException;
import rpg.exception.EntidadeNaoEncontradaException;
import rpg.exception.ItemIncompativelException;
import rpg.exception.MagiaEmRecargaException;
import rpg.exception.NivelInsuficienteException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.OuroInsuficienteException;
import rpg.exception.RpgException;
import rpg.util.Validador;

/** Personagem controlado pelo jogador. Reúne raça, classe, inventário, equipamentos e magias. */
public class Heroi extends Personagem {
    public static final int NIVEL_MAXIMO = 20;

    private final Usuario dono;
    private final Raca raca;
    private final ClasseRpg classe;
    private int xp;
    private int ouro;
    private final Inventario inventario;
    private Arma arma;
    private Armadura armadura;
    private final List<Magia> magias = new ArrayList<>();
    private final Map<String, Integer> recargas = new HashMap<>();
    private final Set<String> recemLancadas = new HashSet<>();

    public Heroi(String nome, Usuario dono, Raca raca, ClasseRpg classe) throws DadoInvalidoException {
        super(nome, 1,
                classe.getVidaBase() + raca.getBonusVida(),
                classe.getManaBase() + raca.getBonusMana(),
                classe.getForcaBase() + raca.getBonusForca(),
                classe.getInteligenciaBase() + raca.getBonusInteligencia(),
                classe.getAgilidadeBase() + raca.getBonusAgilidade(),
                classe.getDefesaBase());
        if (dono == null) throw new DadoInvalidoException("O herói precisa de um dono.");
        this.dono = dono;
        this.raca = raca;
        this.classe = classe;
        this.ouro = 100;
        this.inventario = new Inventario(capacidadeAtual());
    }

    private int capacidadeAtual() { return 30 + getForca() * 2; }

    // ---------- Combate ----------

    @Override
    public int calcularDanoAtaque() {
        return getForca() + (arma != null ? arma.getDano() : 2) + getNivel();
    }

    public Elemento getElementoAtaque() { return arma != null ? arma.getElemento() : Elemento.FISICO; }

    @Override
    public int getDefesaTotal() { return super.getDefesaTotal() + (armadura != null ? armadura.getDefesa() : 0); }

    @Override
    public int getResistenciaMagica() { return raca.getResistenciaMagica(); }

    public String usarHabilidadeDeClasse(Personagem alvo) throws RpgException {
        exigirVivo();
        return classe.usarHabilidade(this, alvo);
    }

    /**
     * Regras: magia precisa ser conhecida, não pode estar em recarga e exige mana.
     * Dano = (dano base + inteligência) x multiplicador mágico da classe.
     */
    public String lancarMagia(Magia magia, Personagem alvo) throws RpgException {
        exigirVivo();
        if (!magias.contains(magia)) {
            throw new OperacaoInvalidaException(getNome() + " não conhece a magia " + magia.getNome() + ".");
        }
        int restante = recargas.getOrDefault(magia.getNome(), 0);
        if (restante > 0) {
            throw new MagiaEmRecargaException(magia.getNome() + " estará disponível em " + restante + " turno(s).");
        }
        gastarMana(magia.getCustoMana());
        if (magia.getRecarga() > 0) {
            recargas.put(magia.getNome(), magia.getRecarga());
            recemLancadas.add(magia.getNome());
        }
        int dano = (int) ((magia.getDanoBase() + getInteligencia()) * classe.getMultiplicadorMagico());
        int causado = alvo.receberDano(dano, magia.getElemento());
        return getNome() + " lança " + magia.getNome() + " e causa " + causado + " de dano (" + magia.getElemento() + ")!";
    }

    /** Chamado ao fim de cada rodada: reduz recargas e regenera um pouco de mana. */
    public void passarTurno() {
        for (Map.Entry<String, Integer> e : recargas.entrySet()) {
            if (recemLancadas.remove(e.getKey())) continue;
            if (e.getValue() > 0) e.setValue(e.getValue() - 1);
        }
        restaurarMana(2 + getInteligencia() / 5);
    }

    public void limparRecargas() {
        recargas.clear();
        recemLancadas.clear();
    }

    public int recargaRestante(Magia magia) { return recargas.getOrDefault(magia.getNome(), 0); }

    // ---------- Progressão ----------

    /** XP acumulado necessário para sair do nível informado. */
    public static int xpParaSubir(int nivel) { return 50 * nivel * (nivel + 1); }

    /** @return quantidade de níveis ganhos. Regra: nível máximo é 20. */
    public int ganharXp(int quantidade) {
        xp += Math.max(0, quantidade);
        int ganhos = 0;
        while (getNivel() < NIVEL_MAXIMO && xp >= xpParaSubir(getNivel())) {
            subirNivel();
            ganhos++;
        }
        return ganhos;
    }

    private void subirNivel() {
        incrementarNivel();
        int[] b = classe.bonusPorNivel();
        aplicarBonus(b[0], b[1], b[2], b[3], b[4], b[5]);
        inventario.setCapacidade(capacidadeAtual());
    }

    // ---------- Economia ----------

    public void ganharOuro(int quantidade) { ouro += Math.max(0, quantidade); }

    public void gastarOuro(int quantidade) throws OuroInsuficienteException {
        if (quantidade > ouro) {
            throw new OuroInsuficienteException("Ouro insuficiente: custa " + quantidade + " e você tem " + ouro + ".");
        }
        ouro -= quantidade;
    }

    /** Regra: ao perder uma batalha o herói perde 25% do ouro. */
    public void aplicarPenalidadeDerrota() { ouro -= ouro / 4; }

    // ---------- Itens e equipamentos ----------

    /**
     * Regras: o herói precisa estar vivo, o item deve estar no inventário e o nível
     * deve ser suficiente. Consumíveis saem do inventário após o uso.
     */
    public String usarItem(Item item) throws RpgException {
        exigirVivo();
        if (!inventario.contem(item)) {
            throw new EntidadeNaoEncontradaException(item.getNome() + " não está no inventário.");
        }
        if (getNivel() < item.getNivelMinimo()) {
            throw new NivelInsuficienteException(item.getNome() + " exige nível " + item.getNivelMinimo()
                    + " (você é nível " + getNivel() + ").");
        }
        String mensagem = item.usar(this);
        if (item.isConsumivel()) inventario.remover(item);
        return mensagem;
    }

    /** Regra: a classe só pode equipar certos tipos de arma. */
    void equiparArma(Arma nova) throws ItemIncompativelException {
        if (!classe.permite(nova.getTipoArma())) {
            throw new ItemIncompativelException(classe.getNome() + " não pode usar arma do tipo " + nova.getTipoArma() + ".");
        }
        this.arma = nova;
    }

    /** Regra: armaduras pesadas só para classes que as aceitam. */
    void equiparArmadura(Armadura nova) throws ItemIncompativelException {
        if (nova.isPesada() && !classe.aceitaArmaduraPesada()) {
            throw new ItemIncompativelException(classe.getNome() + " não pode vestir armadura pesada.");
        }
        this.armadura = nova;
    }

    /** Descarta um item do inventário, desequipando-o se não restar outra cópia. */
    public void descartarItem(Item item) throws EntidadeNaoEncontradaException {
        if (!inventario.remover(item)) {
            throw new EntidadeNaoEncontradaException(item.getNome() + " não está no inventário.");
        }
        if (arma != null && arma.equals(item) && !inventario.contem(arma)) {
            this.arma = null;
        }
        if (armadura != null && armadura.equals(item) && !inventario.contem(armadura)) {
            this.armadura = null;
        }
    }

    /** Regra: só aprende magia quem tem o nível mínimo e ainda não a conhece. */
    public void aprenderMagia(Magia magia) throws RpgException {
        if (magias.contains(magia)) {
            throw new OperacaoInvalidaException(getNome() + " já conhece " + magia.getNome() + ".");
        }
        if (getNivel() < magia.getNivelMinimo()) {
            throw new NivelInsuficienteException(magia.getNome() + " exige nível " + magia.getNivelMinimo() + ".");
        }
        magias.add(magia);
    }

    // ---------- Descanso e ressurreição ----------

    public void descansar() throws RpgException {
        exigirVivo();
        restaurarTotalmente();
        limparRecargas();
    }

    /** Regra: só herói morto ressuscita; paga até 20 de ouro por nível e volta com 50% de vida. */
    public int ressuscitar() throws OperacaoInvalidaException {
        if (estaVivo()) throw new OperacaoInvalidaException(getNome() + " está vivo.");
        int custo = Math.min(ouro, 20 * getNivel());
        ouro -= custo;
        definirVida(getVidaMax() / 2);
        definirMana(getManaMax() / 2);
        limparRecargas();
        return custo;
    }

    // ---------- Persistência (usado pelo repositório) ----------

    public void restaurarEstado(int nivelSalvo, int xpSalvo, int ouroSalvo, int vidaSalva, int manaSalva)
            throws DadoInvalidoException {
        if (nivelSalvo < 1 || nivelSalvo > NIVEL_MAXIMO) {
            throw new DadoInvalidoException("Nível salvo inválido: " + nivelSalvo);
        }
        Validador.naoNegativo(xpSalvo, "XP");
        Validador.naoNegativo(ouroSalvo, "Ouro");
        while (getNivel() < nivelSalvo) subirNivel();
        if (vidaSalva < 0 || vidaSalva > getVidaMax()) {
            throw new DadoInvalidoException("Vida salva inválida: " + vidaSalva);
        }
        if (manaSalva < 0 || manaSalva > getManaMax()) {
            throw new DadoInvalidoException("Mana salva inválida: " + manaSalva);
        }
        this.xp = xpSalvo;
        this.ouro = ouroSalvo;
        definirVida(vidaSalva);
        definirMana(manaSalva);
    }

    public void restaurarEquipados(Arma armaSalva, Armadura armaduraSalva) throws RpgException {
        if (armaSalva != null) {
            if (getNivel() < armaSalva.getNivelMinimo()) {
                throw new NivelInsuficienteException(armaSalva.getNome() + " exige nível " + armaSalva.getNivelMinimo() + ".");
            }
            equiparArma(armaSalva);
        } else {
            this.arma = null;
        }
        if (armaduraSalva != null) {
            if (getNivel() < armaduraSalva.getNivelMinimo()) {
                throw new NivelInsuficienteException(armaduraSalva.getNome() + " exige nível " + armaduraSalva.getNivelMinimo() + ".");
            }
            equiparArmadura(armaduraSalva);
        } else {
            this.armadura = null;
        }
    }

    public void restaurarMagia(Magia magia) {
        if (!magias.contains(magia)) magias.add(magia);
    }

    @Override
    public String toString() {
        return getNome() + " (" + raca.getNome() + " " + classe.getNome() + ", nível " + getNivel() + ")";
    }

    public Usuario getDono() { return dono; }
    public Raca getRaca() { return raca; }
    public ClasseRpg getClasse() { return classe; }
    public int getXp() { return xp; }
    public int getOuro() { return ouro; }
    public Inventario getInventario() { return inventario; }
    public Arma getArma() { return arma; }
    public Armadura getArmadura() { return armadura; }
    public List<Magia> getMagias() { return Collections.unmodifiableList(magias); }
}
