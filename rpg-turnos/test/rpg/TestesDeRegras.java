package rpg;

import java.util.ArrayList;
import java.util.Random;
import rpg.enums.Elemento;
import rpg.enums.EstadoBatalha;
import rpg.enums.Perfil;
import rpg.enums.TipoArma;
import rpg.exception.*;
import rpg.model.*;
import rpg.repository.UsuarioRepositorio;
import rpg.service.AuthService;
import rpg.service.CatalogoService;

/** Testes simples das regras de negócio (sem framework). Execute: java -cp out:out-test rpg.TestesDeRegras */
public class TestesDeRegras {
    private interface Codigo { void rodar() throws Exception; }

    private static int ok = 0, falhas = 0;

    private static void espera(String nome, Class<? extends Exception> tipo, Codigo c) {
        try {
            c.rodar();
            falhou(nome, "nenhuma exceção lançada");
        } catch (Exception e) {
            if (tipo.isInstance(e)) { ok++; System.out.println("OK    " + nome); }
            else falhou(nome, "lançou " + e);
        }
    }

    private static void verifica(String nome, boolean condicao) {
        if (condicao) { ok++; System.out.println("OK    " + nome); } else falhou(nome, "condição falsa");
    }

    private static void falhou(String nome, String motivo) { falhas++; System.out.println("FALHA " + nome + " -> " + motivo); }

    private static Heroi heroi(String classe) throws Exception {
        CatalogoService cat = new CatalogoService();
        Usuario u = Usuario.novo("teste", "123456", Perfil.JOGADOR);
        return new Heroi("Teste", u, cat.buscarRaca("Humano"), cat.criarClasse(classe));
    }

    public static void main(String[] args) throws Exception {
        CatalogoService cat = new CatalogoService();
        Inimigo dummy = new Inimigo("Boneco", 1, 500, 1, 0, 10, 5, Elemento.FISICO, 0);

        espera("R1  mana insuficiente impede magia", ManaInsuficienteException.class, () -> {
            Heroi h = heroi("Mago");
            h.aprenderMagia(cat.buscarMagia("Bola de Fogo"));
            h.gastarMana(h.getMana());
            h.lancarMagia(cat.buscarMagia("Bola de Fogo"), dummy);
        });
        espera("R2  magia em recarga", MagiaEmRecargaException.class, () -> {
            Heroi h = heroi("Mago");
            Magia m = cat.buscarMagia("Bola de Fogo");
            h.aprenderMagia(m);
            h.lancarMagia(m, dummy);
            h.lancarMagia(m, dummy);
        });
        espera("R3  herói morto não age", PersonagemMortoException.class, () -> {
            Heroi h = heroi("Guerreiro");
            h.receberDano(9999, Elemento.FISICO);
            h.usarHabilidadeDeClasse(dummy);
        });
        espera("R4  inventário respeita limite de peso", InventarioCheioException.class, () -> {
            Heroi h = heroi("Guerreiro");
            Item pesado = new Armadura("Bloco", 1, 9999, 1, 1, true);
            h.getInventario().adicionar(pesado);
        });
        espera("R5  nível mínimo para usar item", NivelInsuficienteException.class, () -> {
            Heroi h = heroi("Guerreiro");
            Arma a = new Arma("Lendária", 1, 1, 10, 50, TipoArma.ESPADA, Elemento.FISICO);
            h.getInventario().adicionar(a);
            h.usarItem(a);
        });
        espera("R6  classe só equipa armas permitidas", ItemIncompativelException.class, () -> {
            Heroi h = heroi("Mago");
            Arma espada = new Arma("Espada", 1, 1, 1, 5, TipoArma.ESPADA, Elemento.FISICO);
            h.getInventario().adicionar(espada);
            h.usarItem(espada);
        });
        espera("R6b mago não veste armadura pesada", ItemIncompativelException.class, () -> {
            Heroi h = heroi("Mago");
            Armadura placas = new Armadura("Placas", 1, 1, 1, 9, true);
            h.getInventario().adicionar(placas);
            h.usarItem(placas);
        });
        verifica("R7  XP sobe de nível e aumenta atributos", ((Codigo2) () -> {
            Heroi h = heroi("Guerreiro");
            int vida = h.getVidaMax();
            int niveis = h.ganharXp(Heroi.xpParaSubir(1));
            return niveis == 1 && h.getNivel() == 2 && h.getVidaMax() > vida;
        }).ok());
        verifica("R8  resistência mágica reduz dano elemental", ((Codigo2) () -> {
            Personagem sem = new Inimigo("Aa", 1, 100, 1, 0, 0, 0, Elemento.FISICO, 0);
            Personagem com = new Inimigo("Bb", 1, 100, 1, 0, 0, 0, Elemento.FISICO, 50);
            return com.receberDano(40, Elemento.FOGO) < sem.receberDano(40, Elemento.FOGO);
        }).ok());
        espera("R9  não é possível fugir de chefe", OperacaoInvalidaException.class, () -> {
            Heroi h = heroi("Guerreiro");
            Chefe c = new Chefe("Chefão", 1, 500, 1, 0, 10, 5, Elemento.FOGO, 0, 10);
            Batalha b = new Batalha(h, c, new Random(1));
            b.iniciar();
            b.fugir();
        });
        verifica("R10 chefe entra em fúria com menos de 30% de vida", ((Codigo2) () -> {
            Heroi h = heroi("Guerreiro");
            Chefe c = new Chefe("Chefão", 1, 100, 5, 0, 10, 5, Elemento.FOGO, 0, 10);
            int normal = c.calcularDanoAtaque();
            c.receberDano(80, Elemento.FISICO);
            c.executarTurno(h, new Random(1));
            return c.isFuria() && c.calcularDanoAtaque() > normal;
        }).ok());
        verifica("R11 cura nunca passa da vida máxima", ((Codigo2) () -> {
            Heroi h = heroi("Guerreiro");
            h.receberDano(10, Elemento.FISICO);
            h.curar(9999);
            return h.getVida() == h.getVidaMax();
        }).ok());
        espera("R12 poção sem efeito não é gasta", OperacaoInvalidaException.class, () -> {
            Heroi h = heroi("Guerreiro");
            Pocao p = new Pocao("Poção", 1, 1, 1, 40, 0);
            h.getInventario().adicionar(p);
            h.usarItem(p);
        });
        espera("R13 ouro insuficiente", OuroInsuficienteException.class, () -> heroi("Guerreiro").gastarOuro(99999));
        espera("R14 só magia com nível mínimo", NivelInsuficienteException.class,
                () -> heroi("Mago").aprenderMagia(cat.buscarMagia("Meteoro")));

        espera("E1  transição inválida: agir depois de VITORIA", TransicaoInvalidaException.class, () -> {
            Heroi h = heroi("Guerreiro");
            Inimigo fraco = new Inimigo("Fraco", 1, 1, 1, 0, 10, 5, Elemento.FISICO, 0);
            Batalha b = new Batalha(h, fraco, new Random(1));
            b.iniciar();
            b.atacar();
            if (b.getEstado() != EstadoBatalha.VITORIA) throw new IllegalStateException("devia vencer");
            b.atacar();
        });
        espera("E2  não se pode agir antes de iniciar (PREPARANDO)", TransicaoInvalidaException.class, () -> {
            Batalha b = new Batalha(heroi("Guerreiro"), dummy, new Random(1));
            b.atacar();
        });
        verifica("E3  PREPARANDO não vai direto para VITORIA",
                !EstadoBatalha.PREPARANDO.podeIrPara(EstadoBatalha.VITORIA));
        verifica("E4  estados finais não têm saída", !EstadoBatalha.DERROTA.podeIrPara(EstadoBatalha.TURNO_HEROI));
        espera("E5  ação que falha não consome o turno", ManaInsuficienteException.class, () -> {
            Heroi h = heroi("Guerreiro");
            Batalha b = new Batalha(h, dummy, new Random(1));
            b.iniciar();
            h.gastarMana(h.getMana());
            try {
                b.usarHabilidade();
            } finally {
                if (b.getEstado() != EstadoBatalha.TURNO_HEROI || b.getTurno() != 1) throw new IllegalStateException("turno consumido!");
            }
        });

        espera("A1  3 senhas erradas bloqueiam a conta", AutenticacaoException.class, () -> {
            AuthService auth = new AuthService(new UsuarioRepositorio("/tmp/rpg-teste-usuarios.txt"),
                    new ArrayList<>(java.util.List.of(Usuario.novo("zeca", "senha123", Perfil.JOGADOR))));
            for (int i = 0; i < 3; i++) {
                try { auth.login("zeca", "errada"); } catch (AutenticacaoException ignorada) { }
            }
            auth.login("zeca", "senha123");
        });
        espera("A2  jogador não acessa operação de ADMIN", AcessoNegadoException.class, () -> {
            AuthService auth = new AuthService(new UsuarioRepositorio("/tmp/rpg-teste-usuarios.txt"),
                    new ArrayList<>(java.util.List.of(Usuario.novo("zeca", "senha123", Perfil.JOGADOR))));
            auth.login("zeca", "senha123");
            auth.listar();
        });
        espera("V1  senha curta é rejeitada", DadoInvalidoException.class, () -> Usuario.novo("zeca", "123", Perfil.JOGADOR));
        verifica("V2  senha não é guardada em texto puro", ((Codigo2) () -> {
            Usuario u = Usuario.novo("zeca", "senha123", Perfil.JOGADOR);
            return !u.getSenhaHash().contains("senha123") && u.autenticar("senha123") && !u.autenticar("outra");
        }).ok());

        System.out.println("\n" + ok + " testes passaram, " + falhas + " falharam.");
        if (falhas > 0) System.exit(1);
    }

    private interface Codigo2 {
        boolean avaliar() throws Exception;
        default boolean ok() {
            try { return avaliar(); } catch (Exception e) { return false; }
        }
    }
}
