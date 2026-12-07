# DDD em quatro níveis — Matrículas

## Preliminar (visão e descoberta)

- **Visão:** a academia vende **planos**; o **aluno** é cadastrado uma vez e contrata um plano por meio de uma **matrícula**, que vale por um período. A matrícula vigente é o que dá direito a treinar, reservar aulas e, no plano Premium, levar **convidados**.
- **Event Storming (eventos do domínio):** `PlanoCadastrado`, `AlunoCadastrado`, `AlunoInativado`, `MatriculaContratada`, `MatriculaRenovada`, `MatriculaVencida`, `MatriculaCancelada`, `ConvidadoIncluido`, `VisitaDeConvidadoRegistrada`. Nesta versão os eventos aparecem como mudanças de estado dos registros; não há classes de evento publicadas.
- **Entregáveis:** linguagem onipresente (abaixo), [mapa de histórias](matriculas/mapa-historias.md) e cenários BDD ([`matriculas.feature`](../../src/test/resources/features/matriculas/matriculas.feature)).

### Linguagem onipresente

| Termo | Significado |
|---|---|
| **Plano** | Oferta da academia, com mensalidade, duração em dias e benefícios. Os iniciais são Essencial, Completo e Premium. |
| **Duração** | Quantos dias uma matrícula no plano acrescenta à vigência (pelo menos 1). |
| **Aluno** | Pessoa cadastrada para treinar, identificada pelo **CPF** (validado e único), com nascimento, contato, endereço, contato de emergência e **restrições físicas**. |
| **Situação do aluno** | `ATIVO` ou `INATIVO`. Aluno inativo não é matriculado nem reserva aulas. |
| **Matrícula** | Contratação de um plano por um aluno, com início e **vigência** (`vigenciaAte`). |
| **Vigência** | Período em que a matrícula vale: do início até início + duração do plano. |
| **Matrícula vigente** | Matrícula `ATIVA` cuja vigência ainda não passou. |
| **Renovar** | Contratar de novo enquanto a matrícula está vigente: a nova vigência é **emendada** no fim da atual, e a anterior passa a `RENOVADA`. |
| **Estados da matrícula** | `ATIVA`, `RENOVADA`, `VENCIDA` (passou da vigência) e `CANCELADA`. |
| **Cancelar** | Encerrar uma matrícula vigente; uma matrícula que não está vigente não é cancelada. |
| **Convidado** | Pessoa que o aluno do plano Premium leva para treinar. |
| **Visita** | Uma ida do convidado à academia; o aluno tem até **5 visitas por mês**, somando todos os convidados. |

## Estratégico

- **Subdomínio:** de suporte. Matrículas não é o diferencial da academia, mas os outros contextos dependem dele.
- **Contexto delimitado:** `MatriculasContext`, que concentra planos, alunos, matrículas e convidados.
- **Mapa de contextos:** Matrículas é **fornecedor** (upstream). Os outros contextos consomem os dados por camadas anticorrupção:
  - **Treino:** situação do aluno (ativo/inativo) para receber ficha.
  - **Aulas:** aluno ativo, matrícula vigente e se o plano inclui aulas coletivas.
  - **Financeiro:** plano e matrícula para gerar as mensalidades.
  - **Acesso:** CPF e data de nascimento para o login e o primeiro acesso.
  - **Avaliação:** aluno avaliado.

## Tático

- **Modelo atual:** genérico. Planos, alunos, matrículas, convidados e visitas são **`Registro`** (tipo, nome, valor, referência, estado, detalhe e campos chave-valor). As regras ficam no serviço **`Operacoes`**.
- **Agregados, se o modelo fosse separado:**
  - **Plano** (raiz): mensalidade, duração, benefícios e se permite convidados.
  - **Aluno** (raiz): CPF como objeto de valor, situação e os **convidados** como entidades internas.
  - **Matrícula** (raiz): referência ao aluno e ao plano, vigência como objeto de valor e estado.
- **Regras (invariantes):**
  - CPF válido (dígitos verificadores) e único; e-mail com `@`, telefone obrigatório e nascimento que não esteja no futuro;
  - plano com mensalidade maior que zero e duração de pelo menos 1 dia;
  - aluno inativo não é matriculado;
  - renovar emenda a vigência e marca a anterior como `RENOVADA`; uma matrícula ativa que já passou da vigência vira `VENCIDA`;
  - só matrícula vigente é cancelada;
  - convidados só com matrícula Premium vigente e aluno ativo; até 5 visitas por mês;
  - aluno com histórico ligado (matrícula, ficha, reserva…) não é excluído.

## Operacional

- **Camadas:** `Api` (REST genérico em `/api`), `Operacoes` (serviço com as regras e transações) e `Repositorio` (JPA sobre a tabela `registro`).
- **Carga inicial:** `PlanosIniciais` cadastra Essencial, Completo e Premium (este com convidados) na primeira execução.
- **Telas:** Planos e Alunos em `index.html`, com o histórico de matrículas e os convidados no cadastro do aluno.
- **Testes:** [`matriculas.feature`](../../src/test/resources/features/matriculas/matriculas.feature) (12 cenários, `CucumberMatriculasTest`).
- **Decisão pendente:** migrar Matrículas para camadas DDD como os demais módulos; enquanto isso, os outros contextos leem os dados por camadas anticorrupção, o que isola essa mudança.
