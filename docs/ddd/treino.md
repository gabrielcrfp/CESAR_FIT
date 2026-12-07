# DDD em quatro níveis — Treino

## Preliminar (visão e descoberta)

- **Visão:** o professor prescreve a ficha de treino de cada aluno, com os exercícios distribuídos em divisões, os parâmetros de execução e o período em que ela vale. O aluno sempre tem no máximo uma ficha em uso.
- **Event Storming (eventos do domínio):** `ExercicioCadastrado`, `InstrutorCadastrado`, `InstrutorInativado`, `FichaPrescrita`, `FichaAnteriorSubstituida`, `FichaAlterada`, `FichaRenovada`, `FichaVencida`, `FichaExcluida`.
  Nesta versão os eventos aparecem como mudanças de estado do agregado (por exemplo, `FichaAnteriorSubstituida` é a chamada a `Ficha.substituir()` dentro de `CriarFicha`); não há classes de evento publicadas.
- **Entregáveis:** linguagem ubíqua (abaixo), [mapa de histórias](treino/mapa-historias.md), [modelo CML](treino/cesarfit-treino.cml) e cenários BDD ([`ficha.feature`](../../src/test/resources/features/treino/ficha.feature), [`catalogo.feature`](../../src/test/resources/features/treino/catalogo.feature)).

### Linguagem ubíqua

| Termo | Significado |
|---|---|
| **Ficha** | Prescrição de treino de um aluno, feita por um instrutor, com objetivo e vigência |
| **Item prescrito** | Um exercício dentro da ficha: divisão, séries, repetições, descanso, carga e observação |
| **Divisão** | Treino A, B, C, D ou E; cada um com até 10 exercícios |
| **Repetições** | Um número (10) ou uma faixa (8-12) |
| **Vigência** | Início e duração (4 a 24 semanas, outra data até 180 dias, ou sem prazo); a validade é calculada |
| **Vigente / Substituída / Vencida** | A ficha em uso; a que foi trocada por uma nova; a vigente cuja validade já passou |
| **Prescrever** | Criar uma ficha nova para o aluno; a vigente anterior passa a substituída |
| **Renovar** | Criar a próxima ficha a partir de uma existente, com a vigência recontada a partir de hoje |
| **Exercício** | Item do catálogo da academia, com grupo muscular e, opcionalmente, o equipamento usado e a demonstração |
| **Demonstração** | Animação que mostra como o exercício é executado: do catálogo, enviada pelo professor ou por link |
| **Instrutor** | Professor com CREF (`000000-G/UF`); inativo não recebe fichas novas |

## Estratégico

- **Domínio:** Academia.
- **Subdomínio:** Prescrição de Treino. É **core** para a experiência do aluno: é o que ele usa todo dia na academia.
- **Subdomínios vizinhos (apoio):** Gestão de Matrículas e Manutenção de Equipamentos.
- **Contexto delimitado:** `Treino` (pacote `br.cesarfit.treino`).
- **Mapa de contextos:**

```
Matriculas [U, OHS] -> [D, ACL] Treino     o Treino só pergunta se o aluno existe e está ativo
Manutencao [U]      -> [D, ACL] Treino     o Treino só pergunta se o equipamento existe e se está em manutenção
```

| Relação | Porta (no Treino) | Camada anticorrupção |
|---|---|---|
| Matrículas → Treino | `application/AlunosDoTreino` | `infrastructure/acl/MatriculasDoTreinoAcl` |
| Manutenção → Treino | `application/EquipamentosDoTreino` | `infrastructure/acl/ManutencaoDoTreinoAcl` |
| Treino → Matrículas (aluno com ficha não é excluído) | `VinculosDeAluno` | `infrastructure/acl/FichasDoAlunoNoTreino` |
| Treino → Manutenção (equipamento usado em exercício não é excluído) | `VinculosDeEquipamento` | `infrastructure/acl/ExerciciosDoEquipamentoNoTreino` |

O modelo completo está em [treino/cesarfit-treino.cml](treino/cesarfit-treino.cml).

## Tático

| Agregado | Raiz | Entidades / objetos de valor internos | Repositório |
|---|---|---|---|
| Fichas | `Ficha` | `ItemPrescrito`, `Vigencia`, `Duracao`, `Repeticoes`, `Divisao`, `Objetivo`, `EstadoFicha` | `FichaRepository` |
| Exercícios | `Exercicio` | `GrupoMuscular`, `Demonstracao` (animação de execução) | `ExercicioRepository` |
| Instrutores | `Instrutor` | `Cref` | `InstrutorRepository` |

- As referências entre agregados e contextos são **por id**: a ficha guarda `alunoId` e `instrutorId`, o item guarda `exercicioId` e o exercício guarda `equipamentoId`.
- **Invariantes do agregado `Ficha`:**
  - título, instrutor e objetivo obrigatórios;
  - instrutor ativo (na edição, o atual pode continuar mesmo inativo);
  - aluno ativo;
  - vigência válida (validade calculada, nunca no passado, no máximo 180 dias quando a data é escolhida);
  - ao menos um item, sem repetir exercício, no máximo 10 por divisão;
  - ficha substituída não pode ser alterada, e a vigente não pode ser excluída.
- **Regras dos outros agregados:** nome de exercício único (sem diferenciar maiúsculas e acentos); exercício em uso não é excluído; CREF único e no formato `000000-G/UF`; instrutor com fichas não é excluído.
- **Casos de uso (`application`):** `CriarFicha` (também usado para renovar), `AlterarFicha`, `ExcluirFicha`, `SalvarExercicio`, `EnviarDemonstracao` (confere tipo pelo conteúdo e tamanho até 5 MB; guarda pela porta `MidiasDoTreino`, adaptador `MidiasEmDisco`), `ExcluirExercicio`, `SalvarInstrutor`, `ExcluirInstrutor` e `ConsultarTreino` (leitura, já com a situação calculada: vencida, equipamento em manutenção).

## Operacional

### Camadas (arquitetura limpa)

| Camada | Conteúdo | Depende de |
|---|---|---|
| `domain` | Agregados, entidades, objetos de valor e interfaces dos repositórios | nada (Java puro) |
| `application` | Casos de uso, comandos e portas (`AlunosDoTreino`, `EquipamentosDoTreino`, `Transacao`) | domain |
| `infrastructure` | Adaptadores JPA (`persistencia`), camadas anticorrupção (`acl`), transação Spring e a migração dos dados antigos | application, domain |
| `web` | `TreinoController` (`/api/treino/...`): traduz o formulário em comandos | application |
| `config` | `TreinoConfig`: monta os casos de uso | todas |

### Persistência (mapeamento objeto-relacional)

Cada agregado tem tabelas próprias, mapeadas com JPA em `infrastructure/persistencia`:

```
instrutor      (id, nome, cref, especialidade, telefone, ativo)
exercicio      (id, nome, grupo_muscular, equipamento_id, detalhes, demonstracao)
ficha          (id, aluno_id, titulo, instrutor_id → instrutor, objetivo, observacoes,
                inicio, duracao, validade, estado)
item_prescrito (id, ficha_id → ficha, exercicio_id → exercicio, ordem, divisao, series,
                repeticoes, descanso_segundos, carga, observacao)
```

- `FichaJpa` tem `@OneToMany` para `ItemPrescritoJpa` (com `ordem` preservando a sequência definida pelo professor); `instrutor` e `exercicio` são `@ManyToOne` com chave estrangeira.
- `aluno_id` e `equipamento_id` são apenas ids, porque pertencem a outros contextos.
- Os adaptadores `JpaFichaRepository`, `JpaExercicioRepository` e `JpaInstrutorRepository` implementam as interfaces do domínio. O domínio não conhece JPA: trocar o banco afeta só esta camada.
- **Migração:** os dados antigos ficavam na tabela genérica `registro`. Na primeira execução, `MigracaoTreinoParaTabelasProprias` copia instrutores, exercícios e fichas para as tabelas novas mantendo os mesmos ids e remove as linhas antigas. Roda uma única vez (marcada em `cargas_iniciais`).

### API e telas

- **REST:** `GET/POST/PUT/DELETE` em `/api/treino/exercicios`, `/api/treino/instrutores` e `/api/treino/fichas`. Leitura e escrita passam pelos casos de uso; a tela não recalcula regras de negócio.
- **Telas:** abas Exercícios, Instrutores e Fichas em `index.html` + `treino.js` (gestão e professor). O professor tem ainda a aba **Meus alunos**, com a ficha atual de cada aluno que ele prescreveu, e já entra como instrutor nas fichas novas. A ficha vigente do aluno aparece em `aluno.html`.

### Testes

- `FichaTest`: invariantes do agregado e objetos de valor, sem Spring.
- `TreinoIntegracaoTest`: casos de uso com o banco, gravação nas tabelas e vínculos com Matrículas e Manutenção.
- `MigracaoTreinoTest`: cópia do formato antigo para as tabelas novas.
- `DemonstracaoTest`: catálogo inicial (uma vez só, sem duplicar nomes), envio de imagem e link colado.
- **BDD (Cucumber):** `CucumberTreinoTest` executa `ficha.feature` e `catalogo.feature` (21 cenários) por meio de `TreinoSteps`.

### Decisões

- **VENCIDA não é gravada:** é derivada da validade, sem rotinas de atualização.
- **Renovar não é um caso de uso separado:** a tela pré-preenche o formulário e reutiliza `CriarFicha`, com todas as regras da prescrição.
- **Catálogo inicial em vez de cadastro vazio:** `CatalogoInicialDeExercicios` roda após a inicialização (`ApplicationReadyEvent`), uma única vez. Desligado nos testes (`cesarfit.treino.catalogo-inicial=false`).
- **Sem "nível do aluno":** a compatibilidade entre exercício e aluno é decisão do professor, não uma regra do sistema.
