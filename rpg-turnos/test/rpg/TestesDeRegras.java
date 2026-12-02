package rpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import rpg.enums.Elemento;
import rpg.enums.EstadoBatalha;
import rpg.enums.Perfil;
import rpg.enums.TipoArma;
import rpg.exception.*;
import rpg.model.*;
import rpg.repository.*;
import rpg.service.*;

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

        Path tempDir = Files.createTempDirectory("rpg-testes-");
        try {
            String arqUsuarios = tempDir.resolve("usuarios.txt").toString();

            espera("A1  3 senhas erradas bloqueiam a conta", AutenticacaoException.class, () -> {
                AuthService auth = new AuthService(new UsuarioRepositorio(arqUsuarios),
                        new ArrayList<>(List.of(Usuario.novo("zeca", "senha123", Perfil.JOGADOR))));
                for (int i = 0; i < 3; i++) {
                    try { auth.login("zeca", "errada"); } catch (AutenticacaoException ignorada) { }
                }
                auth.login("zeca", "senha123");
            });
            espera("A2  jogador não acessa operação de ADMIN", AcessoNegadoException.class, () -> {
                AuthService auth = new AuthService(new UsuarioRepositorio(arqUsuarios),
                        new ArrayList<>(List.of(Usuario.novo("zeca", "senha123", Perfil.JOGADOR))));
                auth.login("zeca", "senha123");
                auth.listar();
            });
            espera("V1  senha curta é rejeitada", DadoInvalidoException.class, () -> Usuario.novo("zeca", "123", Perfil.JOGADOR));
            verifica("V2  senha não é guardada em texto puro", ((Codigo2) () -> {
                Usuario u = Usuario.novo("zeca", "senha123", Perfil.JOGADOR);
                return !u.getSenhaHash().contains("senha123") && u.autenticar("senha123") && !u.autenticar("outra");
            }).ok());

            verifica("R2b recarga de 1 turno bloqueia no turno 2 da batalha e libera no turno 3", ((Codigo2) () -> {
                Heroi h = heroi("Mago");
                Magia bola = cat.buscarMagia("Bola de Fogo");
                h.aprenderMagia(bola);
                Inimigo saco = new Inimigo("Saco", 1, 500, 1, 0, 10, 5, Elemento.FISICO, 0);
                Batalha b = new Batalha(h, saco, new Random(1));
                b.iniciar();
                b.lancarMagia(bola); // Turno 1
                boolean bloqueouNoTurno2 = false;
                try {
                    b.lancarMagia(bola); // Turno 2 deve estar em recarga
                } catch (MagiaEmRecargaException e) {
                    bloqueouNoTurno2 = true;
                }
                b.atacar(); // Turno 2 (não consome recarga da tentativa falha)
                b.lancarMagia(bola); // Turno 3 deve funcionar
                return bloqueouNoTurno2 && b.getTurno() == 4;
            }).ok());

            verifica("R2c recarga é limpa ao terminar a batalha", ((Codigo2) () -> {
                Heroi h = heroi("Mago");
                Magia bola = cat.buscarMagia("Bola de Fogo");
                h.aprenderMagia(bola);
                Inimigo fraco = new Inimigo("Fraco", 1, 1, 1, 0, 10, 5, Elemento.FISICO, 0);
                Batalha b = new Batalha(h, fraco, new Random(1));
                b.iniciar();
                b.lancarMagia(bola);
                return b.getEstado() == EstadoBatalha.VITORIA && h.recargaRestante(bola) == 0;
            }).ok());

            verifica("R15 chefe usa o próprio elemento no ataque especial", ((Codigo2) () -> {
                Heroi h = heroi("Guerreiro");
                Chefe lich = new Chefe("Lich", 1, 500, 5, 0, 10, 5, Elemento.GELO, 0, 20);
                Random r = new Random(1);
                lich.executarTurno(h, r);
                lich.executarTurno(h, r);
                String msg = lich.executarTurno(h, r);
                return msg.contains("(GELO)") && !msg.contains("(FOGO)");
            }).ok());

            verifica("R16 descartar item remove do inventário e desequipa", ((Codigo2) () -> {
                Heroi h = heroi("Guerreiro");
                Arma espada = new Arma("Espada Teste", 10, 5, 1, 5, TipoArma.ESPADA, Elemento.FISICO);
                h.getInventario().adicionar(espada);
                h.usarItem(espada);
                h.descartarItem(espada);
                return h.getArma() == null && !h.getInventario().contem(espada);
            }).ok());

            espera("R17 meditação do mago não gasta turno com mana cheia", OperacaoInvalidaException.class, () -> {
                Heroi h = heroi("Mago");
                h.usarHabilidadeDeClasse(dummy);
            });

            espera("R17b prece do clérigo não gasta mana com vida cheia", OperacaoInvalidaException.class, () -> {
                Heroi h = heroi("Clérigo");
                h.usarHabilidadeDeClasse(dummy);
            });

            verifica("R18 igualdade de Magia e Item funciona por nome", ((Codigo2) () -> {
                Magia m1 = new Magia("Fogo", 10, 20, Elemento.FOGO, 1, 1, 10);
                Magia m2 = new Magia("fogo", 10, 20, Elemento.FOGO, 1, 1, 10);
                Arma a1 = new Arma("Espada", 10, 5, 1, 5, TipoArma.ESPADA, Elemento.FISICO);
                Arma a2 = new Arma("espada", 10, 5, 1, 5, TipoArma.ESPADA, Elemento.FISICO);
                return m1.equals(m2) && a1.equals(a2);
            }).ok());

            espera("V3  resistência mágica acima de 100% é rejeitada", DadoInvalidoException.class,
                    () -> new Inimigo("Invalido", 1, 50, 5, 1, 10, 10, Elemento.FOGO, 101));

            verifica("P1  persistência round-trip de usuários, itens, inimigos, heróis e histórico", ((Codigo2) () -> {
                UsuarioRepositorio uRepo = new UsuarioRepositorio(tempDir.resolve("u.txt").toString());
                ItemRepositorio itemRepo = new ItemRepositorio(tempDir.resolve("i.txt").toString());
                InimigoRepositorio iniRepo = new InimigoRepositorio(tempDir.resolve("e.txt").toString());
                HeroiRepositorio hRepo = new HeroiRepositorio(tempDir.resolve("h.txt").toString());
                HistoricoRepositorio histRepo = new HistoricoRepositorio(tempDir.resolve("hist.txt").toString());

                AuthService auth = new AuthService(uRepo, new ArrayList<>());
                Usuario j = auth.cadastrar("jogador1", "senha123");
                auth.login("jogador1", "senha123");
                itemRepo.salvar(SeedData.itensPadrao());
                iniRepo.salvar(SeedData.inimigosPadrao());

                HeroiService hs = new HeroiService(hRepo, new ArrayList<>(), auth, cat);
                Heroi heroiSalvo = hs.criar("Arthur", "Humano", "Guerreiro");
                Item espada = itemRepo.carregar().get(0);
                heroiSalvo.getInventario().adicionar(espada);
                heroiSalvo.usarItem(espada);
                hs.persistir();

                BatalhaService bs = new BatalhaService(auth, hs, histRepo, new ArrayList<>());
                Inimigo fraco = new Inimigo("Rato", 1, 1, 1, 0, 20, 10, Elemento.FISICO, 0);
                Batalha bat = bs.iniciar(heroiSalvo, fraco);
                bat.atacar();
                bs.finalizar(bat);

                Map<String, Usuario> mapU = new HashMap<>();
                for (Usuario u : uRepo.carregar()) mapU.put(u.getLogin(), u);
                Map<String, Item> mapI = new HashMap<>();
                for (Item it : itemRepo.carregar()) mapI.put(it.getNome(), it);
                hRepo.definirContexto(mapU, mapI, cat);

                List<Heroi> recarregados = hRepo.carregar();
                List<RegistroBatalha> hist = histRepo.carregar();
                return recarregados.size() == 1
                        && recarregados.get(0).getArma() != null
                        && recarregados.get(0).getOuro() == 110
                        && hist.size() == 1
                        && hist.get(0).getHeroi().equals("Arthur");
            }).ok());

            verifica("R19 magia inicial é grátis só na criação; na loja custa ouro", ((Codigo2) () -> {
                AuthService auth = new AuthService(new UsuarioRepositorio(tempDir.resolve("u19.txt").toString()), new ArrayList<>());
                auth.cadastrar("jogador19", "senha123");
                auth.login("jogador19", "senha123");
                HeroiService hs = new HeroiService(new HeroiRepositorio(tempDir.resolve("h19.txt").toString()), new ArrayList<>(), auth, cat);
                ItemService is = new ItemService(new ItemRepositorio(tempDir.resolve("i19.txt").toString()), new ArrayList<>(), auth);
                LojaService loja = new LojaService(auth, hs, is, cat);
                Heroi mago = hs.criar("Merlin", "Humano", "Mago");
                Heroi guerreiro = hs.criar("Conan", "Humano", "Guerreiro");
                loja.aprenderMagia(guerreiro, "Bola de Fogo");
                return mago.getOuro() == 100 && mago.getMagias().contains(cat.buscarMagia("Bola de Fogo"))
                        && guerreiro.getOuro() == 60;
            }).ok());

            espera("P2  arquivo de herói com colunas faltando lança PersistenciaException", PersistenciaException.class, () -> {
                Path corrompido = tempDir.resolve("corrompido.txt");
                Usuario u = Usuario.novo("zeca", "senha123", Perfil.JOGADOR);
                Files.writeString(corrompido, "Arthur;zeca;Humano;Guerreiro;0;0;100;100;20;;;\n");
                HeroiRepositorio repo = new HeroiRepositorio(corrompido.toString());
                repo.definirContexto(Map.of("zeca", u), Map.of(), cat);
                repo.carregar();
            });

            espera("P2b arquivo de herói com nível inválido lança PersistenciaException", PersistenciaException.class, () -> {
                Path corrompido = tempDir.resolve("corrompido2.txt");
                Usuario u = Usuario.novo("zeca", "senha123", Perfil.JOGADOR);
                Files.writeString(corrompido, "Arthur;zeca;Humano;Guerreiro;0;0;100;100;20;;;;\n");
                HeroiRepositorio repo = new HeroiRepositorio(corrompido.toString());
                repo.definirContexto(Map.of("zeca", u), Map.of(), cat);
                repo.carregar();
            });

            espera("S1  finalizar a mesma batalha duas vezes é bloqueado", OperacaoInvalidaException.class, () -> {
                AuthService auth = new AuthService(new UsuarioRepositorio(arqUsuarios),
                        new ArrayList<>(List.of(Usuario.novo("zeca", "senha123", Perfil.JOGADOR))));
                auth.login("zeca", "senha123");
                HeroiService hs = new HeroiService(new HeroiRepositorio(tempDir.resolve("hs1.txt").toString()),
                        new ArrayList<>(), auth, cat);
                Heroi h = hs.criar("Lancelot", "Humano", "Guerreiro");
                BatalhaService bs = new BatalhaService(auth, hs,
                        new HistoricoRepositorio(tempDir.resolve("hist_s1.txt").toString()), new ArrayList<>());
                Batalha b = bs.iniciar(h, new Inimigo("Slime", 1, 1, 1, 0, 5, 5, Elemento.FISICO, 0));
                b.atacar();
                bs.finalizar(b);
                bs.finalizar(b);
            });

            verifica("S2  renomear herói preserva estatísticas no relatório", ((Codigo2) () -> {
                AuthService auth = new AuthService(new UsuarioRepositorio(arqUsuarios),
                        new ArrayList<>(List.of(Usuario.novo("zeca", "senha123", Perfil.JOGADOR))));
                auth.login("zeca", "senha123");
                HeroiService hs = new HeroiService(new HeroiRepositorio(tempDir.resolve("hs2.txt").toString()),
                        new ArrayList<>(), auth, cat);
                Heroi h = hs.criar("Velho", "Humano", "Guerreiro");
                BatalhaService bs = new BatalhaService(auth, hs,
                        new HistoricoRepositorio(tempDir.resolve("hist_s2.txt").toString()), new ArrayList<>());
                Batalha b = bs.iniciar(h, new Inimigo("Slime", 1, 1, 1, 0, 5, 5, Elemento.FISICO, 0));
                b.atacar();
                bs.finalizar(b);
                String antigo = h.getNome();
                hs.renomear(h, "Novo");
                bs.renomearHeroi(antigo, h.getNome());
                RelatorioService rel = new RelatorioService(auth, hs, bs);
                return rel.relatorioDoHeroi(h).get(0).contains("Vitórias: 1");
            }).ok());
        } finally {
            try (var walk = Files.walk(tempDir)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) { }
                });
            }
        }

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
