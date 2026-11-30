package rpg.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import rpg.enums.Elemento;
import rpg.enums.EstadoBatalha;
import rpg.enums.Perfil;
import rpg.enums.TipoArma;
import rpg.exception.AutenticacaoException;
import rpg.exception.DadoInvalidoException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.model.Batalha;
import rpg.model.Heroi;
import rpg.model.Inimigo;
import rpg.model.Item;
import rpg.model.Magia;
import rpg.model.Raca;
import rpg.model.RegistroBatalha;
import rpg.model.Usuario;
import rpg.service.AuthService;
import rpg.service.BatalhaService;
import rpg.service.CatalogoService;
import rpg.service.HeroiService;
import rpg.service.InimigoService;
import rpg.service.ItemService;
import rpg.service.LojaService;
import rpg.service.RelatorioService;

/** Interface de console: lê a entrada, chama os serviços e mostra mensagens (inclusive erros de negócio). */
public class JogoController {
    private interface Acao { void executar() throws Exception; }

    private final Scanner in = new Scanner(System.in);
    private final AuthService auth;
    private final HeroiService herois;
    private final ItemService itens;
    private final InimigoService inimigos;
    private final LojaService loja;
    private final BatalhaService batalhas;
    private final RelatorioService relatorios;
    private final CatalogoService catalogo;

    public JogoController(AuthService auth, HeroiService herois, ItemService itens, InimigoService inimigos,
                          LojaService loja, BatalhaService batalhas, RelatorioService relatorios,
                          CatalogoService catalogo) {
        this.auth = auth;
        this.herois = herois;
        this.itens = itens;
        this.inimigos = inimigos;
        this.loja = loja;
        this.batalhas = batalhas;
        this.relatorios = relatorios;
        this.catalogo = catalogo;
    }

    public void iniciar() {
        System.out.println("=== RPG DE TURNOS ===");
        boolean rodando = true;
        while (rodando) {
            System.out.println("\n1) Entrar  2) Criar conta  0) Sair");
            switch (lerInt("Opção: ")) {
                case 1: tentar(this::fazerLogin); break;
                case 2: tentar(this::cadastrar); break;
                case 0: rodando = false; break;
                default: System.out.println("Opção inválida.");
            }
        }
        System.out.println("Até a próxima aventura!");
    }

    // ---------- Autenticação ----------

    private void fazerLogin() throws Exception {
        Usuario u = auth.login(lerTexto("Login: "), lerTexto("Senha: "));
        System.out.println("Bem-vindo, " + u.getLogin() + " (" + u.getPerfil() + ")!");
        if (u.getPerfil() == Perfil.ADMIN) menuAdmin(); else menuJogador();
        auth.logout();
    }

    private void cadastrar() throws Exception {
        Usuario u = auth.cadastrar(lerTexto("Novo login: "), lerTexto("Senha (mín. 6): "));
        System.out.println("Conta " + u.getLogin() + " criada. Agora é só entrar.");
    }

    // ---------- Jogador ----------

    private void menuJogador() {
        boolean ativo = true;
        while (ativo) {
            System.out.println("\n--- MENU DO JOGADOR ---");
            System.out.println("1) Criar herói  2) Meus heróis  3) Jogar com um herói  4) Ranking  5) Relatório de um herói  0) Sair da conta");
            switch (lerInt("Opção: ")) {
                case 1: tentar(this::criarHeroi); break;
                case 2: tentar(() -> herois.listarMeus().forEach(h -> System.out.println(" - " + resumo(h)))); break;
                case 3: tentar(() -> menuHeroi(escolher("Escolha o herói", herois.listarMeus()))); break;
                case 4: relatorios.ranking().forEach(System.out::println); break;
                case 5: tentar(() -> relatorios.relatorioDoHeroi(escolher("Herói", herois.listarMeus())).forEach(System.out::println)); break;
                case 0: ativo = false; break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void criarHeroi() throws Exception {
        String nome = lerTexto("Nome do herói: ");
        Raca raca = escolher("Raça", catalogo.getRacas());
        String classe = escolher("Classe", catalogo.nomesClasses());
        Heroi h = herois.criar(nome, raca.getNome(), classe);
        System.out.println("Herói criado: " + resumo(h));
    }

    private void menuHeroi(Heroi h) {
        boolean ativo = true;
        while (ativo) {
            System.out.println("\n--- " + h.getNome().toUpperCase() + " ---");
            System.out.println(resumo(h));
            System.out.println("1) Status  2) Inventário  3) Usar/equipar item  4) Comprar item  5) Aprender magia");
            System.out.println("6) Descansar  7) Ressuscitar  8) Batalhar  9) Renomear  10) Remover herói  11) Descartar item  0) Voltar");
            switch (lerInt("Opção: ")) {
                case 1: mostrarStatus(h); break;
                case 2: mostrarInventario(h); break;
                case 3: tentar(() -> {
                    auth.exigirDono(h);
                    System.out.println(h.usarItem(escolher("Item", h.getInventario().getItens())));
                    herois.persistir();
                }); break;
                case 4: tentar(() -> comprar(h)); break;
                case 5: tentar(() -> aprender(h)); break;
                case 6: tentar(() -> { loja.descansar(h); System.out.println("Vida e mana restauradas."); }); break;
                case 7: tentar(() -> System.out.println("Ressuscitado! Custo: " + loja.ressuscitar(h) + " ouro.")); break;
                case 8: tentar(() -> batalhar(h)); break;
                case 9: tentar(() -> {
                    String antigo = h.getNome();
                    herois.renomear(h, lerTexto("Novo nome: "));
                    batalhas.renomearHeroi(antigo, h.getNome());
                }); break;
                case 10:
                    if (lerTexto("Digite SIM para remover " + h.getNome() + ": ").equalsIgnoreCase("SIM")) {
                        boolean[] removido = {false};
                        tentar(() -> { herois.remover(h); removido[0] = true; });
                        if (removido[0]) ativo = false;
                    }
                    break;
                case 11: tentar(() -> {
                    auth.exigirDono(h);
                    Item item = escolher("Descartar item", h.getInventario().getItens());
                    h.descartarItem(item);
                    herois.persistir();
                    System.out.println("Item descartado: " + item.getNome());
                }); break;
                case 0: ativo = false; break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void comprar(Heroi h) throws Exception {
        Item item = escolher("Loja (seu ouro: " + h.getOuro() + ")", itens.listar());
        System.out.println("Comprou: " + loja.comprar(h, item.getNome()).getNome());
    }

    private void aprender(Heroi h) throws Exception {
        Magia m = escolher("Magias (seu ouro: " + h.getOuro() + ")", catalogo.getMagias());
        System.out.println("Aprendeu: " + loja.aprenderMagia(h, m.getNome()).getNome());
    }

    private void mostrarStatus(Heroi h) {
        System.out.println(h.getNome() + " - " + h.getRaca().getNome() + " " + h.getClasse().getNome() + ", nível " + h.getNivel());
        System.out.println("Vida " + h.getVida() + "/" + h.getVidaMax() + " | Mana " + h.getMana() + "/" + h.getManaMax());
        System.out.println("Força " + h.getForca() + " | Int " + h.getInteligencia() + " | Agi " + h.getAgilidade()
                + " | Defesa " + h.getDefesaTotal() + " | Res. mágica " + h.getResistenciaMagica() + "%");
        String textoXp = h.getNivel() >= Heroi.NIVEL_MAXIMO
                ? "XP " + h.getXp() + " (nível máximo)"
                : "XP " + h.getXp() + "/" + Heroi.xpParaSubir(h.getNivel());
        System.out.println(textoXp + " | Ouro " + h.getOuro());
        System.out.println("Arma: " + (h.getArma() == null ? "-" : h.getArma().getNome())
                + " | Armadura: " + (h.getArmadura() == null ? "-" : h.getArmadura().getNome()));
        System.out.println("Habilidade: " + h.getClasse().getNomeHabilidade() + " (mana " + h.getClasse().getCustoHabilidade() + ")");
        System.out.println("Magias: " + (h.getMagias().isEmpty() ? "nenhuma" : h.getMagias().toString()));
    }

    private void mostrarInventario(Heroi h) {
        System.out.println("Peso " + h.getInventario().pesoAtual() + "/" + h.getInventario().getCapacidade());
        if (h.getInventario().getItens().isEmpty()) System.out.println("(vazio)");
        h.getInventario().getItens().forEach(i -> System.out.println(" - " + i));
    }

    // ---------- Batalha ----------

    private void batalhar(Heroi h) throws Exception {
        h.exigirVivo();
        Inimigo inimigo = escolher("Escolha o inimigo", inimigos.listar());
        Batalha batalha = batalhas.iniciar(h, inimigo);
        int impressas = 0;
        while (!batalha.getEstado().isFinal()) {
            impressas = imprimirLog(batalha, impressas);
            System.out.println("\n[Turno " + batalha.getTurno() + "] " + h.getNome() + " " + h.getVida() + "/" + h.getVidaMax()
                    + " PV, " + h.getMana() + " mana | " + batalha.getInimigo().getNome() + " "
                    + batalha.getInimigo().getVida() + "/" + batalha.getInimigo().getVidaMax() + " PV");
            System.out.println("1) Atacar  2) " + h.getClasse().getNomeHabilidade() + "  3) Magia  4) Item  5) Fugir");
            try {
                int opcao = lerNumero("Ação: ");
                switch (opcao) {
                    case 1: batalha.atacar(); break;
                    case 2: batalha.usarHabilidade(); break;
                    case 3: batalha.lancarMagia(escolherMagia(h)); break;
                    case 4: batalha.usarItem(escolher("Item", h.getInventario().getItens())); break;
                    case 5: batalha.fugir(); break;
                    default: System.out.println("Ação inválida.");
                }
            } catch (RpgException e) {
                System.out.println("Não foi possível: " + e.getMessage() + " (o turno não foi gasto)");
            } catch (NumberFormatException e) {
                System.out.println("Não foi possível: informe um número válido. (o turno não foi gasto)");
            }
        }
        imprimirLog(batalha, impressas);
        RegistroBatalha r = batalhas.finalizar(batalha);
        System.out.println("\nResultado: " + r.getResultado() + " em " + r.getTurnos() + " turno(s).");
        if (r.getResultado() == EstadoBatalha.DERROTA) System.out.println("Use 'Ressuscitar' no menu do herói.");
    }

    private Magia escolherMagia(Heroi h) throws RpgException {
        List<String> nomes = new ArrayList<>();
        for (Magia m : h.getMagias()) {
            int rec = h.recargaRestante(m);
            nomes.add(m.getNome() + " (mana " + m.getCustoMana() + (rec > 0 ? ", recarga " + rec : "") + ")");
        }
        if (nomes.isEmpty()) throw new OperacaoInvalidaException("Você não conhece nenhuma magia.");
        String escolhida = escolher("Magia", nomes);
        return h.getMagias().get(nomes.indexOf(escolhida));
    }

    private int imprimirLog(Batalha b, int de) {
        List<String> log = b.getLog();
        for (int i = de; i < log.size(); i++) System.out.println("  > " + log.get(i));
        return log.size();
    }

    // ---------- Administrador ----------

    private void menuAdmin() {
        boolean ativo = true;
        while (ativo) {
            System.out.println("\n--- MENU DO ADMINISTRADOR ---");
            System.out.println("1) Itens  2) Inimigos  3) Todos os heróis  4) Ranking  5) Relatório geral  6) Usuários  0) Sair da conta");
            switch (lerInt("Opção: ")) {
                case 1: menuItensAdmin(); break;
                case 2: menuInimigosAdmin(); break;
                case 3: tentar(() -> herois.listarTodos().forEach(h -> System.out.println(" - " + resumo(h) + " (dono: " + h.getDono().getLogin() + ")"))); break;
                case 4: relatorios.ranking().forEach(System.out::println); break;
                case 5: tentar(() -> relatorios.relatorioGeral().forEach(System.out::println)); break;
                case 6: tentar(() -> auth.listar().forEach(u -> System.out.println(" - " + u.getLogin() + " [" + u.getPerfil() + "]"))); break;
                case 0: ativo = false; break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void menuItensAdmin() {
        boolean ativo = true;
        while (ativo) {
            System.out.println("\n--- ITENS (ADMIN) ---");
            System.out.println("1) Listar  2) Criar arma  3) Criar armadura  4) Criar poção  5) Editar preço  6) Remover  0) Voltar");
            switch (lerInt("Opção: ")) {
                case 1: itens.listar().forEach(i -> System.out.println(" - " + i)); break;
                case 2: tentar(() -> System.out.println("Criada: " + itens.criarArma(lerTexto("Nome: "), lerNumero("Preço: "),
                        lerNumero("Peso: "), lerNumero("Nível mínimo: "), lerNumero("Dano: "),
                        escolher("Tipo", List.of(TipoArma.values())), escolher("Elemento", List.of(Elemento.values()))))); break;
                case 3: tentar(() -> System.out.println("Criada: " + itens.criarArmadura(lerTexto("Nome: "), lerNumero("Preço: "),
                        lerNumero("Peso: "), lerNumero("Nível mínimo: "), lerNumero("Defesa: "),
                        lerTexto("Pesada? (s/n): ").equalsIgnoreCase("s")))); break;
                case 4: tentar(() -> System.out.println("Criada: " + itens.criarPocao(lerTexto("Nome: "), lerNumero("Preço: "),
                        lerNumero("Peso: "), lerNumero("Nível mínimo: "), lerNumero("Cura de vida: "), lerNumero("Cura de mana: ")))); break;
                case 5: tentar(() -> itens.editarPreco(escolher("Item", itens.listar()).getNome(), lerNumero("Novo preço: "))); break;
                case 6: tentar(() -> itens.remover(escolher("Item", itens.listar()).getNome())); break;
                case 0: ativo = false; break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void menuInimigosAdmin() {
        boolean ativo = true;
        while (ativo) {
            System.out.println("\n--- INIMIGOS (ADMIN) ---");
            System.out.println("1) Listar  2) Criar inimigo  3) Criar chefe  4) Editar recompensas  5) Remover  0) Voltar");
            switch (lerInt("Opção: ")) {
                case 1: inimigos.listar().forEach(i -> System.out.println(" - " + i)); break;
                case 2: tentar(() -> System.out.println("Criado: " + inimigos.criarInimigo(lerTexto("Nome: "), lerNumero("Nível: "),
                        lerNumero("Vida: "), lerNumero("Força: "), lerNumero("Defesa: "), lerNumero("XP: "), lerNumero("Ouro: "),
                        escolher("Elemento", List.of(Elemento.values())), lerNumero("Resistência mágica (%): ")))); break;
                case 3: tentar(() -> System.out.println("Criado: " + inimigos.criarChefe(lerTexto("Nome: "), lerNumero("Nível: "),
                        lerNumero("Vida: "), lerNumero("Força: "), lerNumero("Defesa: "), lerNumero("XP: "), lerNumero("Ouro: "),
                        escolher("Elemento", List.of(Elemento.values())), lerNumero("Resistência mágica (%): "),
                        lerNumero("Dano especial: ")))); break;
                case 4: tentar(() -> inimigos.editarRecompensas(escolher("Inimigo", inimigos.listar()).getNome(),
                        lerNumero("Novo XP: "), lerNumero("Novo ouro: "))); break;
                case 5: tentar(() -> inimigos.remover(escolher("Inimigo", inimigos.listar()).getNome())); break;
                case 0: ativo = false; break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    // ---------- Utilidades de console ----------

    /** Ponto único de tratamento de exceções da interface. */
    private void tentar(Acao acao) {
        try {
            acao.executar();
        } catch (RpgException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Erro: informe um número válido.");
        } catch (Exception e) {
            System.out.println("Erro inesperado: " + e);
        }
    }

    private <T> T escolher(String titulo, List<T> opcoes) throws RpgException {
        if (opcoes.isEmpty()) throw new OperacaoInvalidaException("Não há opções disponíveis para: " + titulo + ".");
        System.out.println(titulo + ":");
        for (int i = 0; i < opcoes.size(); i++) System.out.println("  " + (i + 1) + ") " + opcoes.get(i));
        int n = lerNumero("Número: ");
        if (n < 1 || n > opcoes.size()) throw new DadoInvalidoException("Opção fora da lista.");
        return opcoes.get(n - 1);
    }

    private String lerTexto(String pergunta) {
        System.out.print(pergunta);
        if (!in.hasNextLine()) {
            // Entrada encerrada (Ctrl+D ou arquivo acabou): sai sem ficar preso nos menus.
            System.out.println("\nEntrada encerrada. Até a próxima aventura!");
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    private int lerNumero(String pergunta) {
        return Integer.parseInt(lerTexto(pergunta));
    }

    private int lerInt(String pergunta) {
        String t = lerTexto(pergunta);
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String resumo(Heroi h) {
        return h.getNome() + " | " + h.getRaca().getNome() + " " + h.getClasse().getNome() + " nv" + h.getNivel()
                + " | PV " + h.getVida() + "/" + h.getVidaMax() + " | ouro " + h.getOuro()
                + (h.estaVivo() ? "" : " | MORTO");
    }
}
