# RPG de Turnos em Java

**Disciplina:** Linguagem de Programação II, Atividade Unidade 03 (Prof. Jerffeson Gomes Dutra)

| Integrante | Matrícula |
|---|---|
| Diogo Roger de Medeiros Silva | 20250041466 |
| Leonardo Guimarães Castro | 20250049007 |
| Leonardo Xavier Cruz Filho | 20250049025 |

**Repositório:** https://github.com/DiogoRogerMSilva/rpg-Java--Game-Lp2U3

Jogo de RPG de console com combate por turnos: raças, classes, itens, magias, loja, chefes, ranking e relatórios.
Os dados são gravados em arquivos de texto e carregados ao iniciar.

## Como executar

Requisitos: **JDK 11 ou superior**.

```bash
cd rpg-turnos
./compilar.sh     # compila o jogo e os testes
./jogar.sh        # inicia o jogo (dados na pasta ./dados)
./testar.sh       # roda os testes das regras de negócio
```

Sem os scripts (Windows, por exemplo):

```bash
cd rpg-turnos
javac -encoding UTF-8 -d out src/rpg/*.java src/rpg/*/*.java
java -cp out rpg.Main
```

Se os acentos aparecerem como `?` no Windows, rode `chcp 65001` antes ou use `java -Dstdout.encoding=UTF-8 -cp out rpg.Main`.

**Conta de administrador criada na primeira execução:** login `admin`, senha `admin123`.
Qualquer pessoa pode criar uma conta de **JOGADOR** pelo menu inicial.

## Visão geral

| Pacote | Conteúdo |
|---|---|
| `model` | Entidades de domínio (19 classes) |
| `enums` | `Perfil`, `EstadoBatalha`, `Elemento`, `TipoArma` |
| `exception` | Hierarquia de exceções personalizadas (raiz `RpgException`) |
| `service` | Regras de negócio e orquestração entre classes |
| `repository` | Persistência em arquivos |
| `controller` | Menus de console (`JogoController`) |
| `util` | `Validador` (validações de tipo de dado) |

Diagramas UML: [`rpg-turnos/docs/diagrama-classes.md`](rpg-turnos/docs/diagrama-classes.md) (domínio, exceções, camadas e máquina de estados), também em PNG na mesma pasta.

## Atendimento aos requisitos

### 1. Classes (mínimo 10)
19 classes de domínio, sem contar enums, serviços, controller nem repositórios: `Personagem`, `Heroi`, `Inimigo`, `Chefe`, `Raca`, `ClasseRpg`, `Guerreiro`, `Mago`, `Arqueiro`, `Clerigo`, `Item`, `Arma`, `Armadura`, `Pocao`, `Magia`, `Inventario`, `Batalha`, `RegistroBatalha`, `Usuario`.

### a) Encapsulamento
Todos os atributos são `private` (ou `final` quando não mudam). A alteração de estado acontece só por métodos que aplicam as regras (por exemplo `Heroi.ganharOuro`, `Inventario.adicionar`). Listas são expostas como `unmodifiableList`.

### b) Polimorfismo (5 situações, todas com classes próprias)
| Contrato | Implementações e regra específica |
|---|---|
| `Item.usar(Heroi)` | `Pocao` cura; `Arma` equipa e muda o dano; `Armadura` equipa e muda a defesa |
| `ClasseRpg.usarHabilidade(...)` | `Guerreiro` golpe de dano dobrado; `Mago` recupera mana; `Arqueiro` dois tiros; `Clerigo` cura |
| `ClasseRpg.bonusPorNivel()`, `getMultiplicadorMagico()`, `getArmasPermitidas()`, `aceitaArmaduraPesada()` | Cada classe evolui e equipa de um jeito |
| `Personagem.calcularDanoAtaque()` | `Heroi` usa força, arma e nível; `Inimigo` usa força e nível; `Chefe` soma a fúria |
| `Inimigo.executarTurno()` / `permiteFuga()` | `Chefe` sobrescreve: fúria, ataque especial a cada 3 turnos e fuga proibida |

Toda herança tem filhas com membros próprios (`xp`/`ouro`/`inventario` no `Heroi`; `furia`/`danoEspecial` no `Chefe`; `fatorGolpe`, `percentualMeditacao`, `numeroDeTiros`, `percentualPrece` nas classes; `dano`, `defesa`/`pesada`, `vidaCura`/`manaCura` nos itens).

### c) Regras de negócio implementadas (22)
Regras de tipo de dado (nome com 2 a 30 caracteres, senha com mínimo de 6 etc.) ficam no `Validador` e **não** estão nesta lista.

1. Mana insuficiente impede lançar magia ou usar habilidade (`Personagem.gastarMana`).
2. Magia em recarga não pode ser lançada (`Heroi.lancarMagia`).
3. Personagem morto não age, não usa item e não é curado (`Personagem.exigirVivo`).
4. O inventário respeita um limite de peso que cresce com a força (`Inventario.adicionar`).
5. Item exige nível mínimo para ser usado ou equipado (`Heroi.usarItem`).
6. Cada classe só equipa certos tipos de arma (`Heroi.equiparArma`).
7. Armadura pesada só para classes que a aceitam (`Heroi.equiparArmadura`).
8. XP acumulado faz o herói subir de nível, com ganhos por classe e nível máximo 20 (`Heroi.ganharXp`).
9. Dano físico é reduzido pela defesa e dano elemental pela resistência mágica da raça, com teto de 75% (`Personagem.receberDano`).
10. Não é possível fugir de chefes; nos demais a chance depende da agilidade (`Batalha.fugir`).
11. O chefe entra em fúria com menos de 30% de vida, uma única vez (`Chefe.executarTurno`).
12. Compra exige ouro e espaço; se não couber, o ouro é devolvido (`LojaService.comprar`).
13. Magia exige nível mínimo, ouro e não pode ser aprendida duas vezes (`LojaService.aprenderMagia`). Só a magia inicial da classe (Bola de Fogo do Mago, Luz Sagrada do Clérigo) vem de graça na criação; qualquer outra classe paga por ela na loja (`HeroiService.criar`).
14. Poção sem efeito útil não é gasta (`Pocao.usar`).
15. O herói só enfrenta inimigos de até 3 níveis acima (`BatalhaService.iniciar`).
16. Derrota custa 25% do ouro (`Heroi.aplicarPenalidadeDerrota`).
17. Ressurreição só para herói morto, custa até 20 de ouro por nível e devolve 50% da vida (`Heroi.ressuscitar`).
18. Máximo de 3 heróis por jogador (`HeroiService.criar`).
19. Nomes de herói, item e inimigo são únicos (`HeroiService`, `ItemService`, `InimigoService`).
20. Após 3 senhas erradas a conta é bloqueada até reiniciar o sistema (`AuthService.login`).
21. Só o JOGADOR dono controla o herói e o ADMIN não joga (`AuthService.exigirDono`).
22. Uma ação que falha não consome o turno (`Batalha.executar`).

### d) Regras de negócio identificadas e NÃO implementadas
- Efeitos de status (veneno, atordoamento, sangramento) com duração em turnos.
- Durabilidade de armas e armaduras, com quebra e conserto.
- Venda de itens de volta à loja, com preço depreciado.
- Grupo (party) com vários heróis por batalha e ordem de iniciativa.
- Inimigos que lançam magias e consomem mana.
- Drop aleatório de itens ao vencer inimigos.
- Morte permanente (permadeath) configurável.
- Bloqueio de login persistente, com desbloqueio pelo administrador.
- Troca obrigatória da senha padrão do administrador no primeiro acesso.
- Bônus de sinergia entre raça e classe.
- Bloqueio de arquivos para duas instâncias do jogo ao mesmo tempo.
- Reajuste automático de preços conforme a economia da loja.

### e) Interação entre múltiplas classes
- `Batalha` coordena `Heroi`, `Inimigo`/`Chefe`, `Magia`, `Item` e `EstadoBatalha`, e gera um `RegistroBatalha`.
- `LojaService.comprar` envolve `Heroi`, `Inventario`, `Item` e `ItemService`.
- `Heroi.usarItem` chama `Item.usar`, que chama `Heroi.equiparArma`, `Heroi.curar` etc.
- `Heroi.lancarMagia` cruza `Magia`, `ClasseRpg` (multiplicador), `Raca` (resistência do alvo) e `Personagem.receberDano`.
- `RelatorioService` cruza `BatalhaService` (histórico) e `HeroiService`.

### f) Exceções
- **Personalizadas** (15): a raiz `RpgException` e 14 filhas dela: `ManaInsuficienteException`, `MagiaEmRecargaException`, `InventarioCheioException`, `NivelInsuficienteException`, `ItemIncompativelException`, `PersonagemMortoException`, `OuroInsuficienteException`, `TransicaoInvalidaException`, `AutenticacaoException`, `AcessoNegadoException`, `OperacaoInvalidaException`, `EntidadeNaoEncontradaException`, `PersistenciaException`, `DadoInvalidoException`.
- **Validação de dados com exceções:** os construtores das entidades usam `Validador` e lançam `DadoInvalidoException`.
- O `JogoController.tentar(...)` é o ponto único que captura as exceções e mostra a mensagem ao usuário, sem derrubar o programa.

### g) Diagrama de classes UML
Em [`rpg-turnos/docs/diagrama-classes.md`](rpg-turnos/docs/diagrama-classes.md): todas as classes, relações (herança, composição, agregação, associação, dependência) e multiplicidades.

### h) Persistência em arquivos
Arquivos em `dados/` (uma entidade por linha, campos separados por `;`):

| Arquivo | Conteúdo |
|---|---|
| `usuarios.txt` | login, hash SHA-256, salt, perfil |
| `herois.txt` | atributos, inventário, equipamentos e magias |
| `itens.txt` | catálogo de itens |
| `inimigos.txt` | catálogo de inimigos e chefes |
| `historico.txt` | resultado de cada batalha |

Na inicialização o `Main` carrega tudo; se `itens.txt` e `inimigos.txt` não existirem, cria o conteúdo padrão (`SeedData`). A gravação usa arquivo temporário seguido de substituição (`RepositorioArquivo.salvar`). Linha inválida interrompe a carga e informa arquivo e linha.

### i) Estado dinâmico: `Batalha`
```
PREPARANDO -> TURNO_HEROI -> TURNO_INIMIGO -> TURNO_HEROI -> ...
TURNO_HEROI -> VITORIA | FUGA          TURNO_INIMIGO -> DERROTA
```
As transições ficam em `EstadoBatalha.podeIrPara` e são aplicadas por `Batalha.mudarEstado`. Transição inválida lança `TransicaoInvalidaException` (por exemplo agir antes de iniciar, ou atacar depois de `VITORIA`). Os estados `VITORIA`, `DERROTA` e `FUGA` são finais.

### j) Autenticação e autorização
- Login e senha; a senha é guardada com **SHA-256 + salt aleatório** (`Usuario`).
- **ADMIN:** cria, edita e remove itens e inimigos, vê todos os heróis, usuários e o relatório geral.
- **JOGADOR:** cria e joga com os próprios heróis, compra, batalha, vê ranking e o relatório dos seus heróis.
- A autorização está nos serviços (`AuthService.exigirPerfil` e `exigirDono`), não só nos menus.

### k) Cinco situações que podem impactar a aplicação

**1. Arquivo de dados corrompido ou editado à mão** (`RepositorioArquivo`, `HeroiRepositorio`)
- *Situação:* o jogador ou o administrador edita `herois.txt` e deixa uma linha incompleta, ou o disco falha no meio da gravação.
- *Problema:* a leitura encontra campos faltando ou valores inválidos.
- *Impacto:* o jogo não inicia e, sem backup, o progresso pode ser perdido.
- *Mitigação:* gravação em arquivo temporário seguida de substituição (implementada), mensagem com arquivo e linha (implementada), cópia de segurança antes de cada gravação (sugerida) e uso de banco de dados.

**2. Administrador remove um item que heróis já possuem** (`ItemService.remover`, `HeroiRepositorio`)
- *Situação:* um item comprado pelo jogador some do catálogo.
- *Problema:* ao recarregar, o item referenciado no inventário não existe mais e é descartado.
- *Impacto:* o jogador perde um item que pagou, sem aviso, e o equipamento pode ficar vazio.
- *Mitigação:* impedir a remoção de item em uso, ou marcá-lo como "descontinuado" e reembolsar o ouro.

**3. Jogador fecha o jogo no meio de uma batalha perdida** (`Batalha`, `BatalhaService.finalizar`)
- *Situação:* o herói está prestes a morrer e o jogador encerra o programa.
- *Problema:* o resultado só é gravado em `finalizar`, então a penalidade de derrota (25% do ouro) nunca chega ao arquivo.
- *Impacto:* é possível fugir da punição e quebrar o equilíbrio do jogo.
- *Mitigação:* gravar o herói como "em batalha" ao iniciar e tratar o abandono como derrota ao reabrir.

**4. Conta de administrador com senha padrão** (`AuthService.garantirAdminPadrao`, `Usuario`)
- *Situação:* o sistema cria `admin/admin123` na primeira execução.
- *Problema:* a credencial é pública e continua válida em instalações reais.
- *Impacto:* qualquer pessoa pode apagar inimigos, alterar preços ou ver todos os heróis.
- *Mitigação:* exigir troca da senha no primeiro acesso, ler a senha inicial de variável de ambiente e registrar tentativas de acesso.

**5. Inimigo ou chefe com valores desbalanceados** (`InimigoService.criarInimigo`, `Heroi.ganharXp`)
- *Situação:* o administrador cria um inimigo de nível 1 com recompensa gigante de XP e ouro.
- *Problema:* nada limita a recompensa em relação ao nível do inimigo.
- *Impacto:* o herói sobe de nível instantaneamente, a economia perde sentido e o ranking fica injusto.
- *Mitigação:* limites de recompensa por nível no cadastro, validação de coerência entre nível e atributos e auditoria de alterações do administrador.

### l) Funcionalidades (28, sendo 20 além do CRUD básico)

**CRUD básico (8)**
1. Cadastrar usuário (conta de jogador)
2. Criar herói
3. Listar heróis
4. Renomear herói
5. Remover herói
6. Criar, listar, editar preço e remover **itens** (ADMIN)
7. Criar, listar, editar recompensas e remover **inimigos e chefes** (ADMIN)
8. Listar usuários (ADMIN)

**Com regras de negócio ou interação entre classes**
1. Login com bloqueio por tentativas e controle de perfil
2. Iniciar batalha (valida diferença de nível e herói vivo)
3. Atacar
4. Usar habilidade de classe (polimórfica)
5. Lançar magia (mana, recarga e resistência)
6. Usar item em combate
7. Fugir (chance por agilidade; proibido contra chefe)
8. Subir de nível por XP
9. Comprar item na loja (ouro, peso e reembolso)
10. Aprender magia (nível, ouro e duplicidade)
11. Equipar arma ou armadura (nível e classe)
12. Usar poção (cura sem ultrapassar o máximo)
13. Descansar
14. Ressuscitar herói (custo em ouro)
15. Histórico de batalhas gravado em arquivo
16. Ranking de heróis
17. Relatório de desempenho do herói (vitórias, derrotas, dano, XP e ouro)
18. Relatório geral (ADMIN)
19. Descartar item do inventário (desequipa se estiver em uso)
20. Persistência e carga automática de todos os dados

## Testes
`./testar.sh` executa 38 verificações (`rpg-turnos/test/rpg/TestesDeRegras.java`) sobre as regras de negócio, as transições de estado e a autenticação.

## Estrutura
```
README.md
rpg-turnos/
├─ src/rpg/{model,enums,exception,service,repository,controller,util}, Main.java
├─ test/rpg/TestesDeRegras.java
├─ docs/diagrama-classes.md  (+ diagrama-*.png)
└─ compilar.sh  jogar.sh  testar.sh
```
