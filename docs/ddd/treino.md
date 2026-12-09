# DDD em quatro níveis — Treino

## Preliminar (visão e descoberta)

- **Visão:** o professor prescreve a ficha de treino de cada aluno, com os exercícios distribuídos em divisões, os parâmetros de execução e o período em que ela vale. O aluno pode ter mais de uma ficha vigente, desde que não repitam divisão; ele pode pedir uma ficha ao professor e registra a execução de cada treino.
- **Event Storming (eventos do domínio):** `ExercicioCadastrado`, `InstrutorCadastrado`, `InstrutorInativado`, `FichaPrescrita`, `FichaAnteriorSubstituida`, `FichaAlterada`, `FichaRenovada`, `FichaVencida`, `FichaExcluida`.
  Nesta versão os eventos aparecem como mudanças de estado do agregado (por exemplo, `FichaAnteriorSubstituida` é a chamada a `Ficha.substituir()` dentro de `CriarFicha`); não há classes de evento publicadas.
- **Entregáveis:** linguagem ubíqua (abaixo), [mapa de histórias](treino/mapa-historias.md), [modelo CML](treino/cesarfit-treino.cml) e cenários BDD ([`ficha.feature`](../../src/test/resources/features/treino/ficha.feature), [`catalogo.feature`](../../src/test/resources/features/treino/catalogo.feature), [`registro.feature`](../../src/test/resources/features/treino/registro.feature), [`solicitacao.feature`](../../src/test/resources/features/treino/solicitacao.feature)).

### Linguagem ubíqua

| Termo | Significado |
|---|---|
| **Ficha** | Prescrição de treino de um aluno, feita por um instrutor, com objetivo e vigência |
| **Item prescrito** | Um exercício dentro da ficha: divisão, séries, repetições, descanso, carga e observação |
| **Divisão** | Treino A, B, C, D ou E; cada um com até 10 exercícios |
| **Repetições** | Um número (10) ou uma faixa (8-12) |
| **Duração (cardio)** | Exercícios do grupo Cardio são prescritos em minutos (1 a 180), sem séries, repetições nem carga |
| **Vigência** | Início e duração (4 a 24 semanas, outra data até 180 dias, ou sem prazo); a validade é calculada |
| **Vigente / Substituída / Vencida** | A ficha em uso; a que foi trocada por uma nova; a vigente cuja validade já passou |
| **Prescrever** | Criar uma ficha nova para o aluno; se alguma vigente tiver o mesmo treino (divisão), ela só passa a substituída com a confirmação do professor |
| **Renovar** | Criar a próxima ficha a partir de uma existente, com a vigência recontada a partir de hoje |
| **Exercício** | Item do catálogo da academia, com grupo muscular e, opcionalmente, o equipamento usado e a demonstração |
| **Demonstração** | Animação que mostra como o exercício é executado: do catálogo, enviada pelo professor ou por link |
| **Registro de treino** | O aluno marca os exercícios de uma divisão que fez num dia (execução do treino); uma vez por divisão ao dia, desfazível no mesmo dia |
| **Carga realizada** | A carga que o aluno usou num exercício do registro; comparada com a do registro anterior |
| **Próxima divisão** | A divisão sugerida: a seguinte à última registrada na ficha vigente |
| **Pedido de treino** | Treino montado pelo aluno (exercícios e divisões) e enviado a um professor; pendente, aprovado (vira ficha), recusado (com motivo) ou cancelado |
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
| Execuções | `ExecucaoDeTreino` | `CargaRealizada`, `ResumoDosTreinos` (semana, último treino, próxima divisão) | `ExecucaoDeTreinoRepository` |
| Pedidos | `SolicitacaoDeFicha` | `ExercicioSolicitado`, `EstadoSolicitacao` | `SolicitacaoDeFichaRepository` |

- As referências entre agregados e contextos são **por id**: a ficha guarda `alunoId` e `instrutorId`, o item guarda `exercicioId` e o exercício guarda `equipamentoId`.
- **Invariantes do agregado `Ficha`:**
  - título, instrutor e objetivo obrigatórios;
  - instrutor ativo (na edição, o atual pode continuar mesmo inativo);
  - aluno ativo;
  - vigência válida (validade calculada, nunca no passado, no máximo 180 dias quando a data é escolhida);
  - ao menos um item, sem repetir exercício, no máximo 10 por divisão;
  - ficha substituída não pode ser alterada, e a vigente não pode ser excluída;
  - ficha com treinos registrados não pode ser excluída;
  - o aluno pode ter várias fichas vigentes, mas cada divisão (A, B, C…) fica em uma só: repetir uma divisão exige confirmar a substituição da outra ficha (`FichaComando.substituir`), e na edição é recusado.
- **Invariantes do agregado `ExecucaoDeTreino`:**
  - só na ficha vigente e não vencida do próprio aluno;
  - divisão existente na ficha; exercícios dessa divisão, sem repetir, pelo menos um;
  - carga de 0 a 1000 kg (opcional), observação de até 200 caracteres;
  - cada divisão uma vez por dia; desfazer só no mesmo dia e pelo dono.
- **Invariantes do agregado `SolicitacaoDeFicha`:**
  - aluno e professor ativos; objetivo obrigatório; ao menos um exercício, sem repetir, até 10 por divisão; mensagem até 300 caracteres;
  - um pedido pendente por aluno; só o pedido pendente é aprovado, recusado ou cancelado;
  - recusa com motivo, pelo professor escolhido (ou pela gestão); cancelamento só pelo aluno dono;
  - aprovação: a ficha precisa ser do mesmo aluno e é criada por `CriarFicha` na mesma transação.
- **Regras dos outros agregados:** nome de exercício único (sem diferenciar maiúsculas e acentos); exercício em uso não é excluído; CREF único e no formato `000000-G/UF`; instrutor com fichas não é excluído.
- **Casos de uso (`application`):** `CriarFicha` (também usado para renovar), `AlterarFicha`, `ExcluirFicha`, `SalvarExercicio`, `EnviarDemonstracao` (confere tipo pelo conteúdo e tamanho até 5 MB; guarda pela porta `MidiasDoTreino`, adaptador `MidiasEmDisco`), `ExcluirExercicio`, `SalvarInstrutor`, `ExcluirInstrutor`, `RegistrarTreino`, `DesfazerRegistroDeTreino`, `ConsultarTreinosDoAluno` (resumo e histórico), `SolicitarFicha`, `ResponderSolicitacao` (aprovar, recusar, cancelar) e `ConsultarTreino` (leitura, com o último treino de cada ficha, já com a situação calculada: vencida, equipamento em manutenção).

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
execucao_treino (id, ficha_id → ficha, aluno_id, divisao, data, observacao)
carga_realizada (execucao_id → execucao_treino, ordem, exercicio_id, carga)
solicitacao_ficha (id, aluno_id, instrutor_id → instrutor, objetivo, mensagem, criada_em, estado,
                respondida_em, resposta, ficha_id)
exercicio_solicitado (solicitacao_id → solicitacao_ficha, ordem, exercicio_id, divisao)
```

- `FichaJpa` tem `@OneToMany` para `ItemPrescritoJpa` (com `ordem` preservando a sequência definida pelo professor); `instrutor` e `exercicio` são `@ManyToOne` com chave estrangeira.
- `aluno_id` e `equipamento_id` são apenas ids, porque pertencem a outros contextos.
- `ExecucaoDeTreinoJpa` guarda as cargas como `@ElementCollection` (`carga_realizada`, ordenada por `ordem`) e referencia a ficha por chave estrangeira.
- Os adaptadores `JpaFichaRepository`, `JpaExercicioRepository`, `JpaInstrutorRepository` e `JpaExecucaoDeTreinoRepository` implementam as interfaces do domínio. O domínio não conhece JPA: trocar o banco afeta só esta camada.
- **Migração:** os dados antigos ficavam na tabela genérica `registro`. Na primeira execução, `MigracaoTreinoParaTabelasProprias` copia instrutores, exercícios e fichas para as tabelas novas mantendo os mesmos ids e remove as linhas antigas. Roda uma única vez (marcada em `cargas_iniciais`).

### API e telas

- **REST:** `GET/POST/PUT/DELETE` em `/api/treino/exercicios`, `/api/treino/instrutores` e `/api/treino/fichas`; `GET/POST /api/treino/alunos/{alunoId}/treinos` e `DELETE /api/treino/alunos/{alunoId}/treinos/{id}` para o registro de treino; `/api/treino/solicitacoes` e `/api/treino/alunos/{alunoId}/solicitacoes` para os pedidos (aprovação = `POST /api/treino/fichas` com `campos.solicitacaoId`). Leitura e escrita passam pelos casos de uso; a tela não recalcula regras de negócio.
- **Telas:** abas Exercícios, Instrutores e Fichas em `index.html` + `treino.js` (gestão e professor). O professor tem ainda a aba **Meus alunos**, com a ficha atual de cada aluno que ele prescreveu, a coluna **Último treino** (selo "Sumido" após 7 dias), e já entra como instrutor nas fichas novas. Em `aluno.html` o aluno vê a ficha por divisão, registra o treino com as cargas, acompanha o histórico e monta pedidos de treino; o professor responde em **Fichas > Pedidos dos alunos**.

### Testes

- `FichaTest` e `ExecucaoDeTreinoTest`: invariantes dos agregados e objetos de valor, sem Spring.
- `TreinoIntegracaoTest`: casos de uso com o banco, gravação nas tabelas e vínculos com Matrículas e Manutenção.
- `MigracaoTreinoTest`: cópia do formato antigo para as tabelas novas.
- `DemonstracaoTest`: catálogo inicial (uma vez só, sem duplicar nomes), envio de imagem e link colado.
- **BDD (Cucumber):** `CucumberTreinoTest` executa `ficha.feature`, `catalogo.feature`, `registro.feature` e `solicitacao.feature` (46 cenários) por meio de `TreinoSteps`.

### Decisões

- **VENCIDA não é gravada:** é derivada da validade, sem rotinas de atualização.
- **Renovar não é um caso de uso separado:** a tela pré-preenche o formulário e reutiliza `CriarFicha`, com todas as regras da prescrição.
- **Catálogo inicial em vez de cadastro vazio:** `CatalogoInicialDeExercicios` roda após a inicialização (`ApplicationReadyEvent`), uma única vez. Desligado nos testes (`cesarfit.treino.catalogo-inicial=false`).
- **Registro de treino é um agregado próprio:** a ficha é a prescrição (escrita pelo professor) e a execução é o que o aluno fez; separados, um não trava a edição do outro. A ficha com registros não pode ser excluída para não apagar o histórico.
- **Aprovar = criar a ficha:** o professor aprova pelo mesmo formulário da ficha, já preenchido com o pedido; assim a ficha aprovada passa por todas as regras de `CriarFicha` e o pedido não duplica a prescrição (séries, repetições e vigência são sempre do professor).
- **Sem "nível do aluno":** a compatibilidade entre exercício e aluno é decisão do professor, não uma regra do sistema.
