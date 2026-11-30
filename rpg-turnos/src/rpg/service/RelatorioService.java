package rpg.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import rpg.enums.EstadoBatalha;
import rpg.enums.Perfil;
import rpg.exception.RpgException;
import rpg.model.Heroi;
import rpg.model.RegistroBatalha;

public class RelatorioService {
    private final AuthService auth;
    private final HeroiService herois;
    private final BatalhaService batalhas;

    public RelatorioService(AuthService auth, HeroiService herois, BatalhaService batalhas) {
        this.auth = auth;
        this.herois = herois;
        this.batalhas = batalhas;
    }

    /** Ranking por nível e, em caso de empate, por XP. */
    public List<String> ranking() {
        List<Heroi> lista = herois.listarParaRanking();
        lista.sort(Comparator.comparingInt(Heroi::getNivel).thenComparingInt(Heroi::getXp).reversed());
        List<String> linhas = new ArrayList<>();
        int pos = 1;
        for (Heroi h : lista) {
            linhas.add(pos++ + ". " + h.getNome() + " - " + h.getRaca().getNome() + " " + h.getClasse().getNome()
                    + " - nível " + h.getNivel() + " (" + h.getXp() + " XP)");
        }
        return linhas;
    }

    /** Relatório de desempenho de um herói do jogador logado. */
    public List<String> relatorioDoHeroi(Heroi heroi) throws RpgException {
        auth.exigirDono(heroi);
        return resumo(heroi.getNome());
    }

    /** Relatório consolidado de todos os heróis (somente ADMIN). */
    public List<String> relatorioGeral() throws RpgException {
        auth.exigirPerfil(Perfil.ADMIN);
        List<String> linhas = new ArrayList<>();
        for (Heroi h : herois.listarTodos()) {
            linhas.add("== " + h.getNome() + " (dono: " + h.getDono().getLogin() + ") ==");
            linhas.addAll(resumo(h.getNome()));
        }
        if (linhas.isEmpty()) linhas.add("Nenhum herói cadastrado.");
        return linhas;
    }

    private List<String> resumo(String nomeHeroi) {
        int total = 0, vitorias = 0, derrotas = 0, fugas = 0, causado = 0, sofrido = 0, xp = 0, ouro = 0;
        for (RegistroBatalha r : batalhas.getHistorico()) {
            if (!r.getHeroi().equalsIgnoreCase(nomeHeroi)) continue;
            total++;
            if (r.getResultado() == EstadoBatalha.VITORIA) vitorias++;
            if (r.getResultado() == EstadoBatalha.DERROTA) derrotas++;
            if (r.getResultado() == EstadoBatalha.FUGA) fugas++;
            causado += r.getDanoCausado();
            sofrido += r.getDanoSofrido();
            xp += r.getXpGanho();
            ouro += r.getOuroGanho();
        }
        List<String> l = new ArrayList<>();
        l.add("Batalhas: " + total + " | Vitórias: " + vitorias + " | Derrotas: " + derrotas + " | Fugas: " + fugas);
        l.add("Taxa de vitória: " + (total == 0 ? 0 : vitorias * 100 / total) + "%");
        l.add("Dano causado: " + causado + " | Dano sofrido: " + sofrido);
        l.add("XP ganho: " + xp + " | Ouro ganho: " + ouro);
        return l;
    }
}
