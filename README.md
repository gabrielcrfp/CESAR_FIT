# CESARFIT 2.0

Sistema de gestão de academia: planos, alunos e matrículas, financeiro, aulas, treinos, avaliações e manutenção de equipamentos. É um protótipo acadêmico para demonstração local e não tem autenticação.

## Como executar

Requisitos: **JDK 17** e **Maven**.

```bash
mvn spring-boot:run      # abre em http://localhost:8081
mvn test                 # testes unitários, de integração e cenários Cucumber
```

Os dados ficam em um banco H2 em arquivo (`data/cesarfit`). Para começar do zero, apague a pasta `data/` com o app parado. Na primeira execução, o app cadastra três planos (Essencial, Completo e Premium) e ajusta automaticamente os dados de versões anteriores.

## Tecnologias

Java 17, Spring Boot 3.4 (Web e Data JPA), H2, HTML/CSS/JavaScript puro no front-end, JUnit 5, AssertJ e Cucumber 7.

## Estrutura

```
src/main/java/br/cesarfit/
├── Api.java, Operacoes.java, Registro.java …   # módulos gerais (modelo genérico "Registro")
├── PlanosIniciais.java                          # carga inicial e ajustes de dados
├── aulas/                                       # módulo Aulas coletivas em camadas (DDD)
│   └── domain/  application/  infrastructure/  web/  config/
├── avaliacao/                                   # módulo Avaliação em camadas (DDD)
│   └── domain/  application/  infrastructure/  web/  config/
└── treino/                                      # módulo Treino em camadas (DDD)
    └── domain/  application/  infrastructure/  web/  config/
src/main/resources/static/
├── index.html                                   # tela principal (todos os módulos)
├── treino.js, treino.css                        # tela do módulo Treinos
├── aulas.js, aulas.css                          # tela do módulo Aulas (grade de aulas)
└── avaliacoes.html                              # tela de Avaliações e Metas
docs/ddd/                                        # documentação DDD (Avaliação, Treino e Aulas)
```

## Funcionalidades

A classificação de complexidade é uma proposta e **ainda não foi validada pelo professor**.

| Módulo | Funcionalidade | Nível |
|---|---|---|
| **Matrículas** | Cadastro de planos | Baixa |
| | Cadastro de alunos (CPF validado e único, nível de treino) | Baixa |
| | Matrícula: contratar, renovar emendando a vigência, cancelar | Média |
| | Convidados do plano Premium (até 5 visitas por mês) | Média |
| **Financeiro** | Cupons | Baixa |
| | Despesas | Baixa |
| | Mensalidade atrasada: multa de 2%, negociação de até 20%, pagamento parcial e quitação | Média |
| **Aulas** | Modalidades (nome único, duração) | Baixa |
| | Salas (nome único, capacidade) | Baixa |
| | Agendamento de aulas: instrutor ativo que atende a modalidade, choques de instrutor e de sala, vagas até a capacidade da sala, editar e cancelar | Média |
| | Reservas (justificativa abaixo) | Alta |
| **Treinos** | Cadastro de exercícios (nome único, grupo muscular, nível, equipamento) | Baixa |
| | Cadastro de instrutores (CREF validado, situação ativo/inativo) | Baixa |
| | Ficha de treino (justificativa abaixo) | Alta |
| | Renovar ficha a partir de outra | Baixa |
| **Avaliação** | Registrar e consultar avaliações | Baixa |
| | Feedback do avaliador | Baixa |
| | Metas e progresso: cálculo, estado ativa/atingida, alerta de regressão, eventos | Alta |
| **Manutenção** | Cadastro de equipamentos (patrimônio único) | Baixa |
| | Registro de defeitos (gravidade) | Baixa |
| | Ordem de manutenção: prioridade, responsável, estados, histórico, bloqueia e libera o equipamento | Média |

Total: **21 funcionalidades** (13 baixas, 5 médias e 3 altas).

### Treinos: funcionalidades e justificativa de complexidade

O módulo tem **4 funcionalidades**: 1 alta e 3 baixas.

**Critério usado:**
- **Baixa:** cadastro com validação de campos e, no máximo, uma verificação de vínculo.
- **Média:** regra que cruza entidades ou muda o estado de outra entidade.
- **Alta:** várias regras e estados ligados, envolvendo vários agregados e contextos.

#### 1. Ficha de treino: **Alta**
Criar, ver, editar, imprimir e consultar o histórico de fichas do aluno.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Ficha {
        <<raiz do agregado>>
        alunoId
        instrutorId
        titulo
        objetivo : Objetivo
        vigencia : Vigencia
        estado : VIGENTE | SUBSTITUIDA
        justificativaNivel
    }
    class ItemPrescrito {
        <<objeto de valor>>
        exercicioId
        divisao : Divisao
        series
        repeticoes : Repeticoes
        descansoSegundos
        carga
    }
    class Exercicio {
        nome
        grupo : GrupoMuscular
        nivel : Nivel
        equipamentoId
    }
    class Instrutor {
        nome
        cref : Cref
        ativo
    }
    class Aluno {
        <<contexto Matrículas>>
        nivel
        ativo
    }
    class Equipamento {
        <<contexto Manutenção>>
        emManutencao
    }
    Aluno "1" <-- "N" Ficha : alunoId
    Ficha "N" --> "1" Instrutor : instrutorId
    Ficha "1" *-- "N" ItemPrescrito : itens
    ItemPrescrito "N" --> "1" Exercicio : exercicioId
    Exercicio "N" --> "0..1" Equipamento : equipamentoId
```

As relações são **por id**: a ficha guarda `alunoId` e `instrutorId`, o item guarda `exercicioId` e o exercício guarda `equipamentoId`. `Ficha`, `ItemPrescrito`, `Exercicio` e `Instrutor` são classes do domínio do Treino (`treino/domain`). **Aluno** e **Equipamento** pertencem a outros contextos e são acessados pelas portas `AlunosDoTreino` e `EquipamentosDoTreino`.

- **`Ficha`** é a raiz do agregado. Contém os **itens prescritos** e os objetos de valor **`Vigencia`**, **`Repeticoes`**, **`Divisao`** e **`Objetivo`**.
- **Aluno:** vem do contexto de Matrículas, por uma camada anticorrupção. A ficha precisa do **nível** e da **situação** dele.
- **Instrutor:** precisa estar **ativo** para receber uma ficha nova.
- **Exercício:** traz o **nível** e o **equipamento**. O equipamento vem do contexto de Manutenção, que informa se está em manutenção.

**Por que é alta:**
1. **Estado e ciclo de vida.**
   - A ficha nasce `VIGENTE`.
   - Ao criar uma ficha nova para o mesmo aluno, a anterior passa **automaticamente** a `SUBSTITUÍDA`. Ou seja, a operação altera **outro registro do mesmo agregado**.
   - `VENCIDA` é calculada pela vigência.
   - Uma ficha substituída não pode ser editada, e a vigente não pode ser excluída.
2. **Vigência com regras próprias.** A duração pode ser de 4, 6, 8 ou 12 semanas, numa data escolhida (no máximo 180 dias) ou sem prazo. A validade é calculada pelo domínio e não pode estar no passado.
3. **Regras cruzando entidades.**
   - **Nível:** o exercício precisa ser compatível com o nível do **aluno**. Se estiver acima, é obrigatória uma **justificativa**.
   - **Instrutor:** precisa estar **ativo**. Na edição, pode continuar o atual mesmo que tenha ficado inativo.
   - **Aluno:** se estiver **inativo**, não recebe ficha.
   - **Equipamento:** se estiver em **manutenção**, a ficha mostra um aviso (integração com outro contexto).
4. **Composição da prescrição.**
   - Divisões de A a E, com até 10 exercícios cada e sem repetir exercício.
   - Repetições como número ou faixa (`8-12`), séries de 1 a 20, descanso de 0 a 600 s e carga de 0 a 1000 kg.
   - Observação por exercício e ordem de execução definida pelo instrutor.

#### 2. Renovar ficha: **Baixa**
Cria a próxima ficha copiando uma existente: exercícios, divisões, parâmetros, objetivo e duração. A vigência é recalculada a partir de hoje. É baixa porque não tem regra própria: só preenche o formulário e reutiliza o caso de uso `CriarFicha`, com todas as regras da funcionalidade 1.

#### 3. Cadastro de exercícios: **Baixa**
Cadastrar, editar, ver e excluir um exercício. Tem nome único (a comparação ignora maiúsculas e acentos), grupo muscular de uma lista fixa, nível, equipamento opcional e detalhes. A única regra de vínculo é que a exclusão fica bloqueada se o exercício estiver em alguma ficha. É baixa porque não altera nenhuma outra entidade.

#### 4. Cadastro de instrutores: **Baixa**
Cadastrar, editar, ver e excluir um instrutor. O CREF segue o formato `000000-G/UF` e não pode se repetir. Todo instrutor novo começa **ativo**, e a situação só muda na edição. A exclusão é bloqueada se ele tiver fichas, e nesse caso o sistema orienta a marcar como inativo. É baixa porque só valida campos e um vínculo, sem mudar o estado de outras entidades.

### Aulas: funcionalidades e justificativa de complexidade

O módulo tem **4 funcionalidades**: 1 alta, 1 média e 2 baixas. Os cenários de cada regra estão em [agendamento.feature](src/test/resources/features/aulas/agendamento.feature) e [reservas.feature](src/test/resources/features/aulas/reservas.feature).

#### 1. Reservas: **Alta**
Reservar vaga, entrar na fila de espera, cancelar a reserva e acompanhar a ocupação de cada aula na grade.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Aula {
        <<raiz do agregado>>
        nome
        data
        periodo : PeriodoAula
        capacidade
        estado : ABERTA | CANCELADA
    }
    class Reserva {
        <<entidade>>
        alunoId
        estado : CONFIRMADA | FILA | CANCELADA
        criadaEm
        motivoCancelamento
    }
    class PeriodoAula {
        <<objeto de valor>>
        inicio
        fim
        sobrepoe()
    }
    class Modalidade {
        nome
        duracaoMinutos
    }
    class Sala {
        nome
        capacidade
    }
    class Instrutor {
        <<contexto Treino>>
        especialidade
        ativo
    }
    class Aluno {
        <<contexto Matrículas>>
        ativo
        matriculaVigente
        planoIncluiAulas
    }
    Aula "1" *-- "N" Reserva : reservas
    Aula *-- PeriodoAula
    Aula "N" --> "1" Modalidade : modalidadeId
    Aula "N" --> "1" Sala : salaId
    Aula "N" --> "1" Instrutor : instrutorId
    Reserva "N" --> "1" Aluno : alunoId
```

As relações são **por id**. `Aula`, `Reserva`, `PeriodoAula`, `Modalidade` e `Sala` são do domínio de Aulas (`aulas/domain`). **Aluno** (com matrícula e plano) vem do contexto de Matrículas e **Instrutor** vem do contexto de Treino, os dois por camadas anticorrupção.

**Por que é alta:**
1. **Estado e ciclo de vida.**
   - A reserva nasce `CONFIRMADA` ou `FILA`, conforme as vagas livres.
   - Cancelar uma vaga confirmada **promove automaticamente** o primeiro da fila, ou seja, altera **outra reserva do mesmo agregado**. Aumentar as vagas da aula também chama a fila.
   - Cancelar a aula cancela todas as reservas ativas, com o motivo registrado.
2. **Regras de tempo.** As reservas encerram quando a aula começa. Uma vaga confirmada só pode ser cancelada até **30 minutos antes**; quem está na fila pode sair até o início. A hora vem de uma porta `Relogio`, que os testes controlam.
3. **Regras cruzando entidades e contextos.**
   - **Aluno (Matrículas):** precisa estar **ativo**, ter **matrícula vigente** e o **plano** precisa incluir aulas coletivas (Completo e Premium; o Essencial não).
   - **Instrutor (Treino):** se for inativado, a aula para de aceitar reservas.
   - **Outras aulas:** o aluno não pode ter reserva ativa em **duas aulas que se sobrepõem** no mesmo dia (serviço de domínio `GradeDeAulas`).
4. **Fila de espera ordenada.** A fila segue a ordem de chegada, mostra a posição de cada aluno e não permite reserva duplicada (nem confirmada nem na fila).

#### 2. Agendamento de aulas: **Média**
Agendar, editar e cancelar aulas. O instrutor precisa estar ativo e ter a modalidade entre as especialidades (sem diferenciar maiúsculas e acentos). O mesmo instrutor e a mesma sala não podem ter duas aulas que se sobrepõem no mesmo dia. As vagas não passam da capacidade da sala nem ficam abaixo das reservas confirmadas, e a aula precisa ser no futuro, com duração de 15 minutos a 4 horas. É média porque valida várias entidades, mas só altera a própria aula (o efeito sobre as reservas é da funcionalidade 1).

#### 3. Modalidades: **Baixa**
Cadastrar, editar e excluir. Nome único e duração opcional de 15 a 240 minutos, que sugere o término ao agendar. A exclusão é bloqueada se houver aula da modalidade.

#### 4. Salas: **Baixa**
Cadastrar, editar e excluir. Nome único e capacidade de 1 a 200. A capacidade não pode ficar abaixo das vagas de aulas futuras já agendadas, e a exclusão é bloqueada se houver aula na sala.

## Roteiro de demonstração

1. **Alunos:** cadastre um aluno (com nível de treino) e matricule-o em um plano.
2. **Treinos:**
   - Na aba **Instrutores**, cadastre um instrutor (CREF no formato `000000-G/UF`).
   - Na aba **Exercícios**, cadastre exercícios.
   - Na aba **Fichas**, crie uma ficha com duas divisões. Depois use **Ver**, **Renovar** e o botão **Ficha** do aluno.
3. **Aulas:**
   - Cadastre uma modalidade e uma sala. Em **Treinos > Instrutores**, garanta que o instrutor tem a modalidade nas especialidades.
   - Em **Agendar aula**, crie uma aula com 1 vaga. Tente outra aula no mesmo horário e na mesma sala para ver o choque.
   - Pelo cartão da aula, reserve para dois alunos de plano Completo: o segundo vai para a fila. Cancele a primeira reserva e confira a promoção da fila.
   - Tente reservar com um aluno do plano Essencial para ver a recusa.
4. **Financeiro:** abra uma mensalidade atrasada, negocie e faça pagamentos parciais até quitar.
5. **Avaliações:** registre uma avaliação e um feedback. Crie uma meta a partir dela, registre progressos e veja o histórico.
6. **Manutenção:** cadastre um equipamento, registre um defeito, abra uma ordem e conclua. Se o equipamento estiver ligado a um exercício, a ficha mostra o aviso enquanto a ordem estiver aberta.

## Módulo Treino (arquitetura limpa e DDD)

- **Documentação:** [docs/ddd/treino.md](docs/ddd/treino.md) traz a linguagem ubíqua, o modelo, o mapa de contexto, as camadas e as decisões.
- **Domínio (Java puro):**
  - agregado `Ficha`;
  - entidades `Exercicio` e `Instrutor`;
  - objetos de valor `Vigencia`, `ItemPrescrito`, `Repeticoes`, `Cref` e outros.
- **Casos de uso:** `ConsultarTreino` (leitura), `CriarFicha`, `AlterarFicha`, `ExcluirFicha`, `SalvarExercicio`, `ExcluirExercicio`, `SalvarInstrutor` e `ExcluirInstrutor`.
- **Portas e adaptadores:**
  - os repositórios gravam na tabela `registro`, por isso não houve migração de dados;
  - camadas anticorrupção para Matrículas e Manutenção.
- **REST:** `GET/POST/PUT/DELETE` em `/api/treino/exercicios`, `/api/treino/instrutores` e `/api/treino/fichas`. Leitura e escrita passam pelos casos de uso, e a tela não recalcula regras de negócio.

## Módulo Aulas (DDD)

- **Documentação:** [docs/ddd/aulas.md](docs/ddd/aulas.md) traz a linguagem ubíqua, o modelo, o mapa de contexto, as camadas e as decisões.
- **Domínio (Java puro):**
  - agregado `Aula`, com as reservas;
  - entidades `Modalidade` e `Sala`;
  - objeto de valor `PeriodoAula` e serviço de domínio `GradeDeAulas` (choques de horário e especialidade do instrutor).
- **Casos de uso:** `ConsultarAulas` (leitura), `AgendarAula`, `CancelarAula`, `ReservarVaga`, `CancelarReserva`, `SalvarModalidade`, `ExcluirModalidade`, `SalvarSala` e `ExcluirSala`.
- **Portas e adaptadores:**
  - os repositórios gravam na tabela `registro`, no formato que já existia, por isso não houve migração de dados;
  - camadas anticorrupção para Matrículas (aluno, matrícula e plano) e Treino (instrutores);
  - relógio como porta, para os testes controlarem a hora.
- **REST:** `GET/POST/PUT/DELETE` em `/api/aulas/modalidades` e `/api/aulas/salas`; `GET/POST/PUT` em `/api/aulas/aulas`, mais `POST /api/aulas/aulas/{id}/cancelamento`; `GET/POST` em `/api/aulas/reservas`, mais `POST /api/aulas/reservas/{id}/cancelamento`.

## Módulo Avaliação (DDD)

- **Documentação:** em [docs/ddd](docs/ddd) estão o glossário, o mapa de histórias, os contextos e o modelo CML.
- **Camadas:** `domain` (Java puro), `application` (casos de uso), `infrastructure` (JPA, eventos, ACL e migração), `web` (REST) e `config`.
- **Padrões de projeto:** Strategy, Template Method, Observer, Decorator e Iterator.
- **REST:** `POST /api/avaliacoes`, `GET /api/alunos/{id}/avaliacoes`, `POST /api/avaliacoes/{id}/feedbacks`, `POST /api/metas`, `GET /api/alunos/{id}/metas` e `POST /api/metas/{id}/progressos`.

## Módulo Manutenção (DDD)

Tela própria em `manutencao.html`. Código em `br.cesarfit.manutencao` (`domain`, `application`, `infrastructure`, `web`). Os dados ficam na tabela `registro` (como o Treino), então não há migração e o Treino continua vendo o equipamento bloqueado.

**Funcionalidades e complexidade**
1. **Cadastro de equipamentos — Baixa:** cadastrar, editar e excluir; patrimônio único; não exclui se tiver defeito ou exercício ligado.
2. **Registro de defeitos — Baixa:** descrição e gravidade em um equipamento existente.
3. **Ordens de manutenção — Média:** abre a ordem a partir do defeito com responsável e prioridade; **bloqueia o equipamento**; estados *Aberta → Em andamento → Concluída*; registra intervenções no histórico; ao concluir **libera o equipamento e resolve o defeito**. Muda o estado de outras entidades, por isso é média.

**Padrões de projeto (4):**
- **State:** `EstadoOrdem` decide as transições permitidas.
- **Strategy:** `RegraDePrioridade` / `PrioridadePorGravidade`.
- **Observer:** `OuvinteDaOrdem` / `BloqueioDoEquipamento` reage à abertura e à conclusão.
- **Template Method:** `AcaoNaOrdem` (carregar → aplicar → salvar → avisar) com `Iniciar`, `RegistrarIntervencao` e `Concluir`.

**REST:** `/api/manutencao/equipamentos`, `/defeitos`, `/ordens`, `/ordens/{id}/iniciar`, `/ordens/{id}/intervencoes`, `/ordens/{id}/concluir`.

**Docs e testes:** [docs/ddd/manutencao](docs/ddd/manutencao) (glossário, mapa de histórias, CML); `OrdemDeManutencaoTest` e cenários Cucumber em `features/manutencao`.

## Testes

`mvn test` roda todos:

- **Aulas:**
  - [AulaTest](src/test/java/br/cesarfit/aulas/domain/AulaTest.java) e [GradeDeAulasTest](src/test/java/br/cesarfit/aulas/domain/GradeDeAulasTest.java): 22 testes das regras do agregado, da fila e dos choques de horário, sem Spring.
  - Cucumber: 29 cenários de agendamento e reservas ([features](src/test/resources/features/aulas)), com os adaptadores reais e um relógio fixo.
- **Treino:**
  - [FichaTest](src/test/java/br/cesarfit/treino/domain/FichaTest.java): regras do agregado e dos objetos de valor, sem Spring.
  - [TreinoIntegracaoTest](src/test/java/br/cesarfit/treino/integracao/TreinoIntegracaoTest.java): casos de uso com o banco.
- **Avaliação:** testes de domínio, de integração e cenários Cucumber ([features](src/test/resources/features/avaliacao)).

## O que falta / limitações conhecidas

- **Autenticação e perfis:** não há login. Por isso o aluno não consegue ver a própria ficha ou as metas, e o mapa de histórias marca essas histórias como fora desta versão.
- **Arquitetura:** só os módulos Avaliação, Treino e Aulas estão em camadas DDD. Matrículas, Financeiro e Manutenção usam um modelo genérico (`Registro`, com campos chave-valor) e uma única classe de serviço (`Operacoes`).
- **Persistência do Treino:** o domínio é independente do banco, mas os adaptadores ainda gravam na tabela genérica `registro`. Tabelas próprias exigiriam mudar só a camada `infrastructure`.
- **Testes:** Matrículas, Financeiro e Manutenção não têm testes automatizados.
- **Documentação DDD:** cobre os módulos Avaliação, Treino e Aulas. Não há protótipo formal de telas.
- **Cupons:** são cadastrados, mas não são aplicados em nenhum pagamento.
- **Alterar avaliação:** o caso de uso existe (`AlterarAvaliacao`), mas não tem endpoint nem tela.
- **Registro de cargas:** não há histórico de cargas por exercício ao longo do tempo. O antigo "registrar execução" foi removido por não fazer sentido no fluxo atual.
- **Dados antigos:** exercícios com nome repetido cadastrados antes da regra de nome único continuam no banco, e fichas antigas não têm vigência nem objetivo até serem editadas.
- **Aulas antigas:** aulas criadas antes do módulo Aulas em camadas não têm data, horário, sala nem instrutor. Elas continuam no histórico, mas só aceitam reservas depois de editadas.
