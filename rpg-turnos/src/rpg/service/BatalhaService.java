package rpg.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;
import rpg.exception.NivelInsuficienteException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.model.Batalha;
import rpg.model.Heroi;
import rpg.model.Inimigo;
import rpg.model.RegistroBatalha;
import rpg.repository.HistoricoRepositorio;

public class BatalhaService {
    /** Regra: o herói só enfrenta inimigos de até 3 níveis acima do seu. */
    public static final int DIFERENCA_MAXIMA_DE_NIVEL = 3;

    private final AuthService auth;
    private final HeroiService herois;
    private final HistoricoRepositorio repositorio;
    private final List<RegistroBatalha> historico;
    private final Set<Batalha> finalizadas = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Random rnd = new Random();

    public BatalhaService(AuthService auth, HeroiService herois, HistoricoRepositorio repositorio,
                          List<RegistroBatalha> historico) {
        this.auth = auth;
        this.herois = herois;
        this.repositorio = repositorio;
        this.historico = new ArrayList<>(historico);
    }

    public Batalha iniciar(Heroi heroi, Inimigo modelo) throws RpgException {
        auth.exigirDono(heroi);
        heroi.exigirVivo();
        if (modelo.getNivel() > heroi.getNivel() + DIFERENCA_MAXIMA_DE_NIVEL) {
            throw new NivelInsuficienteException(modelo.getNome() + " é nível " + modelo.getNivel()
                    + ", forte demais para um herói nível " + heroi.getNivel() + ".");
        }
        Batalha batalha = new Batalha(heroi, copiar(modelo), rnd);
        batalha.iniciar();
        return batalha;
    }

    /** Grava o resultado no histórico e o estado do herói em arquivo. */
    public RegistroBatalha finalizar(Batalha batalha) throws RpgException {
        auth.exigirDono(batalha.getHeroi());
        if (!finalizadas.add(batalha)) {
            throw new OperacaoInvalidaException("Esta batalha já foi finalizada.");
        }
        try {
            RegistroBatalha registro = batalha.gerarRegistro();
            historico.add(registro);
            repositorio.salvar(historico);
            herois.persistir();
            return registro;
        } catch (RpgException e) {
            finalizadas.remove(batalha);
            throw e;
        }
    }

    /** Atualiza o nome do herói nos registros históricos ao renomeá-lo. */
    public void renomearHeroi(String nomeAntigo, String nomeNovo) throws RpgException {
        if (nomeAntigo == null || nomeNovo == null || nomeAntigo.equals(nomeNovo)) return;
        boolean alterou = false;
        for (int i = 0; i < historico.size(); i++) {
            RegistroBatalha r = historico.get(i);
            if (r.getHeroi().equalsIgnoreCase(nomeAntigo)) {
                historico.set(i, new RegistroBatalha(r.getData(), nomeNovo, r.getInimigo(), r.getResultado(),
                        r.getTurnos(), r.getDanoCausado(), r.getDanoSofrido(), r.getXpGanho(), r.getOuroGanho()));
                alterou = true;
            }
        }
        if (alterou) repositorio.salvar(historico);
    }

    public List<RegistroBatalha> getHistorico() { return Collections.unmodifiableList(historico); }

    /** Cada batalha usa uma cópia do inimigo, para o modelo do catálogo não "gastar" vida. */
    private Inimigo copiar(Inimigo m) throws RpgException {
        if (m instanceof rpg.model.Chefe) {
            return new rpg.model.Chefe(m.getNome(), m.getNivel(), m.getVidaMax(), m.getForca(), m.getDefesa(),
                    m.getRecompensaXp(), m.getRecompensaOuro(), m.getElemento(), m.getResistenciaMagica(),
                    ((rpg.model.Chefe) m).getDanoEspecial());
        }
        return new Inimigo(m.getNome(), m.getNivel(), m.getVidaMax(), m.getForca(), m.getDefesa(),
                m.getRecompensaXp(), m.getRecompensaOuro(), m.getElemento(), m.getResistenciaMagica());
    }
}
