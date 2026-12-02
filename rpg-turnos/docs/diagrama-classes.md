# Diagramas UML

Diagramas em Mermaid (o GitHub mostra como imagem). Versões em PNG, para slides ou impressão, ficam nesta mesma pasta:
[domínio](diagrama-1-dominio.png), [exceções](diagrama-2-excecoes.png), [camadas](diagrama-3-camadas.png) e [estados da batalha](diagrama-4-estados-batalha.png).

Legenda das relações:

| Símbolo | Relação |
|---|---|
| `<\|--` | herança |
| `*--` | composição (a parte nasce e morre com o todo) |
| `o--` | agregação (a parte existe sem o todo) |
| `-->` | associação |
| `..>` | dependência (usa ou cria) |

Visibilidade: `-` privado, `#` protegido, `+` público, `~` pacote. `*` no fim = abstrato, `$` = estático.

## 1. Domínio (pacote `model` + enums)

```mermaid
classDiagram
    direction TB

    class Personagem {
        <<abstract>>
        -String nome
        -int nivel
        -int vidaMax
        -int vida
        -int manaMax
        -int mana
        -int forca
        -int inteligencia
        -int agilidade
        -int defesa
        +calcularDanoAtaque()* int
        +getDefesaTotal() int
        +getResistenciaMagica() int
        +receberDano(int dano, Elemento elemento) int
        +curar(int quantidade)
        +gastarMana(int custo)
        +exigirVivo()
        +estaVivo() boolean
        +renomear(String novoNome)
    }

    class Heroi {
        -int xp
        -int ouro
        -Map~String,Integer~ recargas
        -Set~String~ recemLancadas
        +calcularDanoAtaque() int
        +usarHabilidadeDeClasse(Personagem alvo) String
        +lancarMagia(Magia magia, Personagem alvo) String
        +ganharXp(int quantidade) int
        +ganharOuro(int quantidade)
        +gastarOuro(int quantidade)
        +aplicarPenalidadeDerrota()
        +usarItem(Item item) String
        ~equiparArma(Arma arma)
        ~equiparArmadura(Armadura armadura)
        +aprenderMagia(Magia magia)
        +descartarItem(Item item)
        +descansar()
        +ressuscitar() int
        +passarTurno()
        +limparRecargas()
    }

    class Inimigo {
        -int recompensaXp
        -int recompensaOuro
        -int resistencia
        +calcularDanoAtaque() int
        +executarTurno(Heroi alvo, Random rnd) String
        +permiteFuga() boolean
        +alterarRecompensas(int xp, int ouro)
    }

    class Chefe {
        -int danoEspecial
        -boolean furia
        -int turnos
        +calcularDanoAtaque() int
        +executarTurno(Heroi alvo, Random rnd) String
        +permiteFuga() boolean
    }

    class Raca {
        -String nome
        -int bonusVida
        -int bonusMana
        -int bonusForca
        -int bonusInteligencia
        -int bonusAgilidade
        -int resistenciaMagica
    }

    class ClasseRpg {
        <<abstract>>
        -String nome
        -int vidaBase
        -int manaBase
        -int forcaBase
        -int inteligenciaBase
        -int agilidadeBase
        -int defesaBase
        +bonusPorNivel()* int[]
        +getMultiplicadorMagico()* double
        +getArmasPermitidas()* Set~TipoArma~
        +aceitaArmaduraPesada()* boolean
        +getNomeHabilidade()* String
        +getCustoHabilidade()* int
        +usarHabilidade(Heroi heroi, Personagem alvo)* String
        +permite(TipoArma tipo) boolean
    }
    class Guerreiro { -double fatorGolpe }
    class Mago { -double percentualMeditacao }
    class Arqueiro {
        -int numeroDeTiros
        -double fatorTiro
    }
    class Clerigo { -double percentualPrece }

    class Item {
        <<abstract>>
        -String nome
        -int preco
        -int peso
        -int nivelMinimo
        +usar(Heroi heroi)* String
        +getTipo()* String
        +isConsumivel() boolean
        +setPreco(int novoPreco)
    }
    class Arma {
        -int dano
        +usar(Heroi heroi) String
    }
    class Armadura {
        -int defesa
        -boolean pesada
        +usar(Heroi heroi) String
    }
    class Pocao {
        -int vidaCura
        -int manaCura
        +usar(Heroi heroi) String
        +isConsumivel() boolean
    }

    class Inventario {
        -int capacidade
        +adicionar(Item item)
        +remover(Item item) boolean
        +contem(Item item) boolean
        +pesoAtual() int
    }

    class Magia {
        -String nome
        -int custoMana
        -int danoBase
        -int recarga
        -int nivelMinimo
        -int precoOuro
    }

    class Batalha {
        -int turno
        -int danoCausado
        -int danoSofrido
        -int xpGanho
        -int ouroGanho
        -List~String~ log
        +iniciar()
        +atacar()
        +usarHabilidade()
        +lancarMagia(Magia magia)
        +usarItem(Item item)
        +fugir()
        +gerarRegistro() RegistroBatalha
        -mudarEstado(EstadoBatalha novo)
    }

    class RegistroBatalha {
        -LocalDateTime data
        -String heroi
        -String inimigo
        -int turnos
        -int danoCausado
        -int danoSofrido
        -int xpGanho
        -int ouroGanho
    }

    class Usuario {
        -String login
        -String senhaHash
        -String salt
        +novo(String login, String senha, Perfil perfil)$ Usuario
        +carregar(...)$ Usuario
        +autenticar(String senha) boolean
    }

    class EstadoBatalha {
        <<enumeration>>
        PREPARANDO
        TURNO_HEROI
        TURNO_INIMIGO
        VITORIA
        DERROTA
        FUGA
        +isFinal() boolean
        +podeIrPara(EstadoBatalha novo) boolean
    }
    class Perfil {
        <<enumeration>>
        ADMIN
        JOGADOR
    }
    class Elemento {
        <<enumeration>>
        FISICO
        FOGO
        GELO
        SAGRADO
    }
    class TipoArma {
        <<enumeration>>
        ESPADA
        MACHADO
        MACA
        ARCO
        CAJADO
    }

    %% Herança
    Personagem <|-- Heroi
    Personagem <|-- Inimigo
    Inimigo <|-- Chefe
    ClasseRpg <|-- Guerreiro
    ClasseRpg <|-- Mago
    ClasseRpg <|-- Arqueiro
    ClasseRpg <|-- Clerigo
    Item <|-- Arma
    Item <|-- Armadura
    Item <|-- Pocao

    %% Herói
    Heroi "0..*" --> "1" Usuario : dono
    Heroi "0..*" --> "1" Raca : raca
    Heroi "1" *-- "1" ClasseRpg : classe
    Heroi "1" *-- "1" Inventario : inventario
    Heroi "0..*" --> "0..1" Arma : arma equipada
    Heroi "0..*" --> "0..1" Armadura : armadura equipada
    Heroi "0..*" o-- "0..*" Magia : magias aprendidas
    Inventario "0..*" o-- "0..*" Item : itens

    %% Batalha
    Batalha "0..*" --> "1" Heroi : heroi
    Batalha "0..*" --> "1" Inimigo : inimigo
    Batalha "1" --> "1" EstadoBatalha : estado
    Batalha ..> RegistroBatalha : cria
    RegistroBatalha "1" --> "1" EstadoBatalha : resultado

    %% Enums
    Usuario "0..*" --> "1" Perfil : perfil
    Arma "0..*" --> "1" TipoArma : tipoArma
    Arma "0..*" --> "1" Elemento : elemento
    Magia "0..*" --> "1" Elemento : elemento
    Inimigo "0..*" --> "1" Elemento : elemento
    ClasseRpg ..> TipoArma : armas permitidas
    Personagem ..> Elemento : receberDano
```

Observações de modelagem:
- `ClasseRpg` é composição: cada herói recebe uma instância nova (`CatalogoService.criarClasse`).
- `Raca` e `Magia` são compartilhadas pelo catálogo (`CatalogoService`), por isso são associação/agregação.
- `RegistroBatalha` guarda só os nomes do herói e do inimigo (texto), para o histórico continuar válido se eles forem removidos.
- `Batalha` usa uma cópia do inimigo do catálogo (`BatalhaService.iniciar`), então o catálogo não perde vida.

## 2. Exceções (pacote `exception`)

```mermaid
classDiagram
    direction LR
    class Exception
    class RpgException
    Exception <|-- RpgException
    RpgException <|-- DadoInvalidoException
    RpgException <|-- ManaInsuficienteException
    RpgException <|-- MagiaEmRecargaException
    RpgException <|-- InventarioCheioException
    RpgException <|-- NivelInsuficienteException
    RpgException <|-- ItemIncompativelException
    RpgException <|-- PersonagemMortoException
    RpgException <|-- OuroInsuficienteException
    RpgException <|-- TransicaoInvalidaException
    RpgException <|-- AutenticacaoException
    RpgException <|-- AcessoNegadoException
    RpgException <|-- OperacaoInvalidaException
    RpgException <|-- EntidadeNaoEncontradaException
    RpgException <|-- PersistenciaException
```

## 3. Camadas (controller, service, repository)

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args)$
    }
    class JogoController {
        -Scanner in
        +iniciar()
    }

    class AuthService {
        -Map~String,Integer~ falhas
        -Usuario logado
        +garantirAdminPadrao()
        +cadastrar(String login, String senha) Usuario
        +login(String login, String senha) Usuario
        +logout()
        +exigirPerfil(Perfil perfil)
        +exigirDono(Heroi heroi)
        +listar() List~Usuario~
    }
    class HeroiService {
        +criar(String nome, String raca, String classe) Heroi
        +listarMeus() List~Heroi~
        +listarTodos() List~Heroi~
        +renomear(Heroi heroi, String novoNome)
        +remover(Heroi heroi)
        +persistir()
    }
    class ItemService {
        +criarArma(...) Arma
        +criarArmadura(...) Armadura
        +criarPocao(...) Pocao
        +listar() List~Item~
        +editarPreco(String nome, int preco)
        +remover(String nome)
    }
    class InimigoService {
        +criarInimigo(...) Inimigo
        +criarChefe(...) Chefe
        +listar() List~Inimigo~
        +editarRecompensas(String nome, int xp, int ouro)
        +remover(String nome)
    }
    class LojaService {
        +comprar(Heroi heroi, String nomeItem) Item
        +aprenderMagia(Heroi heroi, String nomeMagia) Magia
        +descansar(Heroi heroi)
        +ressuscitar(Heroi heroi) int
    }
    class BatalhaService {
        -Random rnd
        -Set~Batalha~ finalizadas
        +iniciar(Heroi heroi, Inimigo modelo) Batalha
        +finalizar(Batalha batalha) RegistroBatalha
        +renomearHeroi(String nomeAntigo, String nomeNovo)
        +getHistorico() List~RegistroBatalha~
    }
    class RelatorioService {
        +ranking() List~String~
        +relatorioDoHeroi(Heroi heroi) List~String~
        +relatorioGeral() List~String~
    }
    class CatalogoService {
        +getRacas() List~Raca~
        +getMagias() List~Magia~
        +criarClasse(String nome) ClasseRpg
    }
    class SeedData {
        +itensPadrao()$ List~Item~
        +inimigosPadrao()$ List~Inimigo~
    }
    class Validador {
        +nome(String valor, String campo)$ String
        +naoNegativo(int valor, String campo)$ int
        +positivo(int valor, String campo)$ int
    }

    class RepositorioArquivo~T~ {
        <<abstract>>
        -Path arquivo
        +existe() boolean
        +carregar() List~T~
        +salvar(Collection~T~ entidades)
        #serializar(T entidade)* String
        #desserializar(String[] campos)* T
    }
    class UsuarioRepositorio
    class HeroiRepositorio {
        +definirContexto(usuarios, itens, catalogo)
    }
    class ItemRepositorio
    class InimigoRepositorio
    class HistoricoRepositorio

    RepositorioArquivo <|-- UsuarioRepositorio
    RepositorioArquivo <|-- HeroiRepositorio
    RepositorioArquivo <|-- ItemRepositorio
    RepositorioArquivo <|-- InimigoRepositorio
    RepositorioArquivo <|-- HistoricoRepositorio

    Main ..> JogoController : cria
    Main ..> SeedData : primeira execução
    JogoController --> "1" AuthService
    JogoController --> "1" HeroiService
    JogoController --> "1" ItemService
    JogoController --> "1" InimigoService
    JogoController --> "1" LojaService
    JogoController --> "1" BatalhaService
    JogoController --> "1" RelatorioService
    JogoController --> "1" CatalogoService

    AuthService --> "1" UsuarioRepositorio
    AuthService o-- "0..*" Usuario : usuarios
    HeroiService --> "1" HeroiRepositorio
    HeroiService --> "1" AuthService
    HeroiService --> "1" CatalogoService
    HeroiService o-- "0..*" Heroi : herois
    ItemService --> "1" ItemRepositorio
    ItemService --> "1" AuthService
    ItemService o-- "0..*" Item : itens
    InimigoService --> "1" InimigoRepositorio
    InimigoService --> "1" AuthService
    InimigoService o-- "0..*" Inimigo : inimigos
    LojaService --> "1" AuthService
    LojaService --> "1" HeroiService
    LojaService --> "1" ItemService
    LojaService --> "1" CatalogoService
    BatalhaService --> "1" AuthService
    BatalhaService --> "1" HeroiService
    BatalhaService --> "1" HistoricoRepositorio
    BatalhaService o-- "0..*" RegistroBatalha : historico
    BatalhaService ..> Batalha : cria
    RelatorioService --> "1" AuthService
    RelatorioService --> "1" HeroiService
    RelatorioService --> "1" BatalhaService
    CatalogoService o-- "1..*" Raca
    CatalogoService o-- "1..*" Magia
    HeroiRepositorio --> "1" CatalogoService
```

`Validador` é usado pelos construtores das entidades (`Personagem`, `Inimigo`, `Item` e filhas, `Magia`, `Raca`) e lança `DadoInvalidoException`.

## 4. Máquina de estados da `Batalha`

```mermaid
stateDiagram-v2
    [*] --> PREPARANDO
    PREPARANDO --> TURNO_HEROI : iniciar()
    TURNO_HEROI --> TURNO_INIMIGO : ação do herói (inimigo vivo)
    TURNO_HEROI --> VITORIA : inimigo morre
    TURNO_HEROI --> FUGA : fugir() com sucesso (não vale contra Chefe)
    TURNO_INIMIGO --> TURNO_HEROI : herói sobrevive
    TURNO_INIMIGO --> DERROTA : herói morre
    VITORIA --> [*]
    DERROTA --> [*]
    FUGA --> [*]
```

Qualquer outra transição lança `TransicaoInvalidaException` (`EstadoBatalha.podeIrPara` + `Batalha.mudarEstado`).
