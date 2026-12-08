# CESARFIT

Sistema de gestão de academia: planos, alunos e matrículas, financeiro, aulas, treinos, avaliações e manutenção de equipamentos. É um protótipo acadêmico para demonstração local, com login simples por tipo de conta (aluno, professor e gestão).

## Como executar

Requisitos: **JDK 17** e **Maven**.

```bash
mvn spring-boot:run      # abre em http://localhost:8081
mvn test                 # testes unitários, de integração e cenários Cucumber
```

Os dados ficam em um banco H2 em arquivo (`data/cesarfit`). Para começar do zero, apague a pasta `data/` com o app parado. Na primeira execução, o app cadastra três planos (Essencial, Completo e Premium), um catálogo de 46 exercícios com animação de execução, um professor e um aluno de demonstração, e ajusta automaticamente os dados de versões anteriores. Imagens enviadas pela tela ficam em `data/midias/`.

## Login e perfis

Ao abrir o sistema, a tela `login.html` pede o **usuário** e a **senha**; o tipo de conta é reconhecido pelo que foi digitado:

| Conta | Usuário | Telas |
|---|---|---|
| **Aluno** | CPF cadastrado na matrícula + senha própria | Minha área (`aluno.html`): treino do dia, histórico, pedido de treino, avaliações e metas |
| **Professor** | CREF de um instrutor **ativo** + senha própria | Treinos (Meus alunos, Exercícios e Fichas) e Avaliações |
| **Gestão** | Usuário `gestao` e senha `gestao123` (em `application.properties`) | Todos os módulos |

- **Primeiro acesso:** quem ainda não tem senha deixa o campo em branco e clica em Entrar. O sistema pede um dado do cadastro (aluno: data de nascimento; professor: telefone) e a pessoa cria a senha (6 a 64 caracteres, com letra e número).
- **Senha cifrada:** só o resultado do PBKDF2 (com sal aleatório) é gravado, na tabela `conta_acesso`.
- **Esqueci minha senha:** link no login; a pessoa informa o CPF ou o CREF e o pedido vai para a gestão, que vê um contador em **Pedidos de senha** no menu lateral. Depois de conferir a identidade, a gestão **libera** (a senha atual deixa de valer e a pessoa refaz o primeiro acesso) ou **recusa** (a senha atual continua valendo).
- **Trocar senha:** botão no menu lateral, pedindo a senha atual.
- **Redefinir acesso:** a gestão vê no **Ver** do aluno ou do instrutor se a pessoa já criou senha e pode redefinir; no próximo login, ela faz o primeiro acesso de novo.

**Contas de demonstração** (criadas na primeira execução, uma vez só):

| Perfil | Usuário | Senha |
|---|---|---|
| Professor | `123456-G/PE` (Carla Mendes) | `cesar123` |
| Aluno | `529.982.247-25` (João Silva, matriculado no plano Completo) | `cesar123` |
| Gestão | `gestao` | `gestao123` |

## Tecnologias

Java 17, Spring Boot 3.4 (Web e Data JPA), H2, HTML/CSS/JavaScript puro no front-end, JUnit 5, AssertJ e Cucumber 7.

## Estrutura

```
src/main/java/br/cesarfit/
├── Api.java, Operacoes.java, Registro.java …   # Matrículas (modelo genérico "Registro")
├── PlanosIniciais.java                          # carga inicial e ajustes de dados
├── DadosDeDemonstracao.java                     # professor e aluno de demonstração
├── acesso/                                      # conta de acesso (login com senha, primeiro acesso, perfis)
├── aulas/                                       # Aulas coletivas em camadas (DDD)
├── avaliacao/                                   # Avaliação em camadas (DDD)
├── financeiro/                                  # Financeiro em camadas (DDD)
├── manutencao/                                  # Manutenção em camadas (DDD)
└── treino/                                      # Treino em camadas (DDD)
src/main/resources/static/
├── login.html                                   # tela de login
├── sessao.js                                    # sessão, menus por perfil e animações
├── index.html                                   # tela principal (Planos, Alunos, Aulas, Treinos)
├── treino.js, treino.css                        # abas de Treinos
├── aulas.js, aulas.css                          # aba de Aulas (grade de aulas)
├── execucao.js                                  # animação de execução dos exercícios
├── exercicios/                                  # GIFs do catálogo inicial (© Gym visual)
├── financeiro.html, manutencao.html             # telas próprias desses módulos
├── avaliacoes.html                              # Avaliações e Metas
└── aluno.html                                   # Minha área (perfil Aluno)
docs/ddd/                                        # documentação DDD e mapas de histórias de cada módulo
```

## Documentação

Cada módulo tem a mesma documentação: a **descrição do domínio** (no começo da seção do módulo), o **mapa de histórias de usuário** (as histórias organizadas pela jornada, separadas por funcionalidade), a **linguagem onipresente** (os termos do domínio, usados igual no código, nas telas e nos testes), a **documentação DDD** e os cenários **BDD** (Cucumber, em português). A seção de cada módulo, em [Módulos](#módulos), traz os links.

| Módulo | Mapa de histórias | Linguagem onipresente | DDD | BDD |
|---|---|---|---|---|
| **Matrículas** | ✓ | ✓ em matriculas.md | ✓ matriculas.md | ✓ 1 feature |
| **Financeiro** | ✓ | ✓ glossário | ✓ contextos, CML e modelo de classes | ✓ 5 features |
| **Aulas** | ✓ | ✓ em aulas.md | ✓ aulas.md | ✓ 3 features |
| **Treinos** | ✓ | ✓ em treino.md | ✓ treino.md e CML | ✓ 4 features |
| **Avaliação** | ✓ | ✓ glossário | ✓ contextos e CML | ✓ 2 features |
| **Manutenção** | ✓ | ✓ glossário | ✓ CML | ✓ 1 feature |
| **Acesso** | ✓ | ✓ em acesso.md | ✓ acesso.md | ✓ 1 feature |

## Funcionalidades

A classificação de complexidade é uma proposta e **ainda não foi validada pelo professor**.

**Matrículas**

| Funcionalidade | Nível |
|---|---|
| Cadastro de planos | Baixa |
| Cadastro de alunos (CPF validado e único) | Baixa |
| Matrícula: contratar, renovar emendando a vigência, cancelar | Média |
| Convidados do plano Premium (até 5 visitas por mês) | Média |

**Financeiro**

| Funcionalidade | Nível |
|---|---|
| Cupons: código único, desconto de 1% a 50%, validade, limite de usos e aplicação na mensalidade | Baixa |
| Despesas: por categoria, sem duplicidade, com repetição mensal ou em parcelas | Baixa |
| Regularização de mensalidades: geração (automática e avulsa), multa de 2% e juros de 1% ao mês, pagamento parcial, quitação e troca de plano | Média |

**Aulas**

| Funcionalidade | Nível |
|---|---|
| Modalidades (nome único, duração) | Baixa |
| Salas (nome único, capacidade) | Baixa |
| Agendamento de aulas: instrutor ativo que atende a modalidade, choques de instrutor e de sala, vagas até a capacidade da sala, editar e cancelar | Média |
| Reservas, check-in e faltas | Alta |

**Treinos**

| Funcionalidade | Nível |
|---|---|
| Cadastro de exercícios (nome único, grupo muscular, equipamento, demonstração por arquivo ou link, catálogo inicial) | Baixa |
| Cadastro de instrutores (CREF validado, situação ativo/inativo) | Baixa |
| Ficha de treino: prescrição e renovação pelo professor, pedido do aluno com aprovação, execução do treino pelo aluno e acompanhamento | Média |

**Avaliação**

| Funcionalidade | Nível |
|---|---|
| Registrar e consultar avaliações | Baixa |
| Feedback do avaliador | Baixa |
| Metas e progresso: cálculo, estado ativa/atingida, alerta de regressão, eventos | Alta |

**Manutenção**

| Funcionalidade | Nível |
|---|---|
| Cadastro de equipamentos (patrimônio único) | Baixa |
| Registro de defeitos (gravidade) | Baixa |
| Ordem de manutenção: prioridade, responsável, estados, histórico, bloqueia e libera o equipamento | Média |

**Acesso**

| Funcionalidade | Nível |
|---|---|
| Conta de acesso: login único com senha, primeiro acesso confirmando um dado do cadastro, senha cifrada, troca de senha, pedido de "esqueci minha senha" respondido pela gestão e redefinição pela gestão | Baixa |

Total: **21 funcionalidades** (13 baixas, 6 médias e 2 altas).

**Critério usado:**
- **Baixa:** cadastro com validação de campos e, no máximo, uma verificação de vínculo.
- **Média:** regra que cruza entidades ou muda o estado de outra entidade.
- **Alta:** várias regras e estados ligados, envolvendo vários agregados e contextos.

O detalhe de cada funcionalidade está na seção do módulo, em [Módulos](#módulos).

## Módulos

Todos os módulos seguem a mesma ordem: onde fica (tela e código), descrição do domínio, documentação, funcionalidades com a complexidade e arquitetura.

### Matrículas

**Descrição do domínio:** A academia vende **planos** (mensalidade, duração e benefícios). O **aluno** é cadastrado uma vez, identificado pelo **CPF**, e contrata um plano por uma **matrícula**, que tem **vigência**. **Renovar** emenda a nova vigência no fim da atual, e **cancelar** encerra uma matrícula vigente. A matrícula vigente dá direito a treinar e a reservar aulas, e no plano Premium o aluno leva **convidados**, com até 5 **visitas** por mês.

Telas **Planos** e **Alunos** em `index.html`. Código na raiz de `br.cesarfit` (`Api`, `Operacoes`, `Registro`, `PlanosIniciais`).

**Documentação:**
- **Mapa de histórias:** [mapa-historias.md](docs/ddd/matriculas/mapa-historias.md)
- **Linguagem onipresente:** seção [Linguagem onipresente](docs/ddd/matriculas.md#linguagem-onipresente) de matriculas.md
- **DDD:** [matriculas.md](docs/ddd/matriculas.md) organiza o módulo nos quatro níveis do DDD
- **BDD:** [matriculas.feature](src/test/resources/features/matriculas/matriculas.feature)

#### Funcionalidades

O módulo tem **4 funcionalidades**: 2 médias e 2 baixas.

##### 1. Cadastro de planos: **Baixa**
Cadastro de planos. Na primeira execução, o app cadastra três planos (Essencial, Completo e Premium).

**Por que é baixa:** é um cadastro com validação de campos (mensalidade maior que zero e duração de pelo menos 1 dia). O único vínculo é que o plano com matrícula não pode ser excluído.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Plano {
        <<registro tipo plano>>
        nome
        mensalidade
        duracao (dias)
        beneficios
        permiteConvidados
    }
    class Matricula {
        planoId
    }
    Matricula "N" --> "1" Plano : planoId
```

##### 2. Cadastro de alunos: **Baixa**
Cadastro de alunos, com CPF validado e único.

**Por que é baixa:** valida os campos (CPF com dígitos verificadores, e-mail, telefone e nascimento) e uma única regra com outros registros, o CPF não repetido. Não muda o estado de outra entidade.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Aluno {
        <<registro tipo aluno>>
        nome
        cpf : CPF
        nascimento
        email
        telefone
        endereco
        contatoDeEmergencia
        restricoesFisicas
        situacao : ATIVO | INATIVO
    }
```

##### 3. Matrícula: **Média**
Contratar, renovar emendando a vigência e cancelar.

**Por que é média:** cruza aluno (precisa estar ativo) e plano (a duração define a vigência), e muda o estado de outra matrícula: ao renovar, a anterior passa a `RENOVADA` e a nova vigência é emendada no fim dela; a que já passou da vigência vira `VENCIDA`.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Matricula {
        <<registro tipo matricula>>
        alunoId
        planoId
        dataCadastro
        vigenciaAte
        estado : ATIVA | RENOVADA | VENCIDA | CANCELADA
    }
    class Aluno {
        situacao
    }
    class Plano {
        mensalidade
        duracao
    }
    Aluno "1" <-- "N" Matricula : alunoId
    Matricula "N" --> "1" Plano : planoId
```

##### 4. Convidados do plano Premium: **Média**
Convidados do plano Premium, com até 5 visitas por mês.

**Por que é média:** depende de várias entidades ao mesmo tempo: o aluno precisa estar ativo, com uma matrícula vigente num plano que permite convidados. Além disso, conta as visitas do mês de todos os convidados para respeitar o limite de 5.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Aluno {
        situacao
    }
    class Convidado {
        <<registro tipo convidado>>
        nome
    }
    class VisitaConvidado {
        <<registro tipo visitaConvidado>>
        mes
        registradaEm
    }
    class Matricula {
        vigenciaAte
        estado
    }
    class Plano {
        permiteConvidados
    }
    Aluno "1" *-- "N" Convidado : convidados
    Convidado "1" <-- "N" VisitaConvidado : convidadoId
    Aluno "1" <-- "N" Matricula : alunoId
    Matricula "N" --> "1" Plano : planoId
```

#### Arquitetura

- **Modelo:** ainda usa o modelo genérico (`Registro`, com campos chave-valor) e a classe de serviço `Operacoes`.
- **REST:** `/api` (genérico, para os registros).

### Financeiro

**Descrição do domínio:** Cada **matrícula** gera uma **mensalidade** por **competência** (mês). Depois do **vencimento**, o **principal em aberto** recebe **multa** de 2% e **juros de mora** de 1% ao mês. A mensalidade aceita **pagamento parcial** até a **quitação**, e um **cupom** dá desconto. As **despesas** registram os gastos da academia, por categoria, com repetição mensal ou em parcelas.

Tela própria em `financeiro.html`. Código em `br.cesarfit.financeiro` (`domain`, `application`, `infrastructure`, `web`, `config`).

**Documentação:**
- **Mapa de histórias:** [mapa-historias.md](docs/ddd/financeiro/mapa-historias.md)
- **Linguagem onipresente:** [glossario.md](docs/ddd/financeiro/glossario.md)
- **DDD:** [contextos.md](docs/ddd/financeiro/contextos.md) (contextos nos quatro níveis do DDD), [modelo CML](docs/ddd/financeiro/cesarfit-financeiro.cml) e [modelo de classes](docs/ddd/financeiro/modelo-classes.puml)
- **BDD:** [cupons.feature](src/test/resources/features/financeiro/cupons.feature), [despesas.feature](src/test/resources/features/financeiro/despesas.feature), [edicao.feature](src/test/resources/features/financeiro/edicao.feature), [lote.feature](src/test/resources/features/financeiro/lote.feature), [regularizacao.feature](src/test/resources/features/financeiro/regularizacao.feature)

#### Funcionalidades

O módulo tem **3 funcionalidades**: 1 média e 2 baixas.

##### 1. Cupons: **Baixa**
Código único, desconto de 1% a 50%, validade, limite de usos e aplicação na mensalidade.

**Por que é baixa:** é um cadastro com validação de campos (código único, percentual, validade e limite de usos). O único vínculo é com a mensalidade em que é aplicado, que conta um uso.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Cupom {
        <<raiz do agregado>>
        codigo
        percentual (1 a 50)
        validade
        limiteDeUsos
        usos
        ativo
    }
    class Mensalidade {
        cupom
        desconto : Dinheiro
    }
    Mensalidade "N" --> "0..1" Cupom : codigo
```

##### 2. Despesas: **Baixa**
Por categoria, sem duplicidade, com repetição mensal ou em parcelas.

**Por que é baixa:** é um cadastro com validação de campos e a regra de não duplicar. A repetição mensal ou em parcelas só gera lançamentos da própria despesa, sem mudar outras entidades.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Despesa {
        <<raiz do agregado>>
        descricao
        valor : Dinheiro
        categoria : CategoriaDespesa
        data
        fornecedor
    }
    class DespesaRecorrente {
        <<raiz do agregado>>
        descricao
        valor : Dinheiro
        categoria : CategoriaDespesa
        inicio
        meses
    }
    DespesaRecorrente "1" <-- "N" Despesa : recorrenciaId
```

##### 3. Regularização de mensalidades: **Média**
Geração (automática e avulsa), multa de 2% e juros de 1% ao mês, pagamento parcial, quitação e troca de plano.

**Por que é média:** cruza matrícula, plano e cupom (vindos de outro contexto ou de outro agregado) e muda o estado da mensalidade conforme o tempo e os pagamentos (em aberto, vencida, parcial e quitada). A troca de plano altera a cobrança das próximas mensalidades.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Mensalidade {
        <<raiz do agregado>>
        alunoId
        matriculaId
        competencia
        valorOriginal : Dinheiro
        vencimento
        desconto : Dinheiro
        principalAberto : Dinheiro
        multaCobrada : Dinheiro
        jurosCobrados : Dinheiro
        situacao : EM_ABERTO | VENCIDA | PARCIAL | QUITADA
    }
    class PagamentoMensalidade {
        <<objeto de valor>>
        data
        valor : Dinheiro
        abatidoDeEncargos : Dinheiro
    }
    class PlanoDeCobranca {
        <<raiz do agregado>>
        matriculaId
        planoId
        alteradoEm
    }
    class TrocaDePlano {
        <<objeto de valor>>
        data
        planoAnteriorId
        planoNovoId
    }
    class Matricula {
        <<contexto Matrículas>>
        planoId
        vigenciaAte
    }
    class Cupom {
        percentual
    }
    Mensalidade "1" *-- "N" PagamentoMensalidade : pagamentos
    Mensalidade "N" --> "1" Matricula : matriculaId
    Mensalidade "N" --> "0..1" Cupom : cupom
    PlanoDeCobranca "1" --> "1" Matricula : matriculaId
    PlanoDeCobranca "1" *-- "N" TrocaDePlano : trocas
```

#### Arquitetura

- **Agregados:** `Mensalidade`, `Cupom`, `PlanoDeCobranca`, `Despesa` e `DespesaRecorrente`.
- **Rotinas diárias:** geração das mensalidades que vencem nos próximos 7 dias e lançamento das despesas recorrentes de valor fixo.
- **Padrões:** Strategy (`PoliticaDeEncargos` / `MultaEJurosDeMora`), camada anticorrupção para Matrículas, Repository e Value Objects.
- **REST:** em `/api/financeiro` (`/mensalidades`, `/mensalidades/{id}/pagamentos`, `/mensalidades/{id}/cupom`, `/cupons`, `/despesas`, `/resumo` e outros).

### Aulas

**Descrição do domínio:** A academia oferece **modalidades** (Yoga, Spinning…) em **salas** com capacidade. Uma **aula** junta modalidade, sala, instrutor e horário, sem **choque de horário**. O aluno faz uma **reserva**: fica **confirmada** se há vaga ou vai para a **fila**, que é **promovida** quando uma vaga é liberada. No dia, o **check-in** marca **presente**, e ao fechar a **chamada** quem tinha vaga e não veio fica com **falta**. Três faltas em 30 dias geram **bloqueio por faltas**.

Aba **Aulas** em `index.html` (grade de aulas em `aulas.js`). Código em `br.cesarfit.aulas` (`domain`, `application`, `infrastructure`, `web`, `config`).

**Documentação:**
- **Mapa de histórias:** [mapa-historias.md](docs/ddd/aulas/mapa-historias.md)
- **Linguagem onipresente:** seção [Linguagem ubíqua](docs/ddd/aulas.md#linguagem-ubíqua) de aulas.md
- **DDD:** [aulas.md](docs/ddd/aulas.md) traz a linguagem ubíqua, o modelo, o mapa de contexto, as camadas e as decisões
- **BDD:** [agendamento.feature](src/test/resources/features/aulas/agendamento.feature), [reservas.feature](src/test/resources/features/aulas/reservas.feature), [presenca.feature](src/test/resources/features/aulas/presenca.feature)

#### Funcionalidades

O módulo tem **4 funcionalidades**: 1 alta, 1 média e 2 baixas. Os cenários de cada regra estão em [agendamento.feature](src/test/resources/features/aulas/agendamento.feature) e [reservas.feature](src/test/resources/features/aulas/reservas.feature).

##### 1. Reservas, check-in e faltas: **Alta**
Reservar vaga, entrar na fila de espera, cancelar a reserva, fazer check-in, fechar a chamada e bloquear quem falta demais, acompanhando a ocupação de cada aula na grade.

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
        estado : ABERTA | CANCELADA | REALIZADA
    }
    class Reserva {
        <<entidade>>
        alunoId
        estado : CONFIRMADA | FILA | PRESENTE | FALTA | CANCELADA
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
   - No **check-in**, a vaga confirmada vira `PRESENTE`. Ao **fechar a chamada**, quem tinha vaga e não fez check-in vira `FALTA`, quem ainda estava na fila tem a reserva encerrada, e a aula passa a `REALIZADA`.
2. **Regras de tempo.**
   - As reservas encerram quando a aula começa.
   - Uma vaga confirmada só pode ser cancelada até **30 minutos antes**; quem está na fila pode sair até o início.
   - O check-in abre **15 minutos antes** do início, e a chamada só fecha depois que a aula começa.
   - **3 faltas nos últimos 30 dias** bloqueiam novas reservas por **7 dias**, contados da falta mais recente.
   - A hora vem de uma porta `Relogio`, que os testes controlam.
3. **Regras cruzando entidades e contextos.**
   - **Aluno (Matrículas):** precisa estar **ativo**, ter **matrícula vigente** e o **plano** precisa incluir aulas coletivas (Completo e Premium; o Essencial não).
   - **Instrutor (Treino):** se for inativado, a aula para de aceitar reservas.
   - **Outras aulas:** o aluno não pode ter reserva ativa em **duas aulas que se sobrepõem** no mesmo dia (serviço de domínio `GradeDeAulas`).
4. **Fila de espera ordenada.** A fila segue a ordem de chegada, mostra a posição de cada aluno e não permite reserva duplicada (nem confirmada nem na fila).
5. **Padrões de projeto** (detalhes em Arquitetura, abaixo): State nos estados da reserva, Observer no cancelamento da aula e Strategy nas políticas de cancelamento e de faltas.

##### 2. Agendamento de aulas: **Média**
Agendar, editar e cancelar aulas. O instrutor precisa estar ativo e ter a modalidade entre as especialidades (sem diferenciar maiúsculas e acentos). O mesmo instrutor e a mesma sala não podem ter duas aulas que se sobrepõem no mesmo dia. As vagas não passam da capacidade da sala nem ficam abaixo das reservas confirmadas, e a aula precisa ser no futuro, com duração de 15 minutos a 4 horas. É média porque valida várias entidades, mas só altera a própria aula (o efeito sobre as reservas é da funcionalidade 1).

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Aula {
        <<raiz do agregado>>
        data
        periodo : PeriodoAula
        capacidade
        estado : ABERTA | CANCELADA | REALIZADA
    }
    class GradeDeAulas {
        <<serviço de domínio>>
        choques de horário
        especialidade do instrutor
    }
    class Modalidade {
        nome
        duracaoMinutos
    }
    class Sala {
        capacidade
    }
    class Instrutor {
        <<contexto Treino>>
        especialidade
        ativo
    }
    Aula "N" --> "1" Modalidade : modalidadeId
    Aula "N" --> "1" Sala : salaId
    Aula "N" --> "1" Instrutor : instrutorId
    GradeDeAulas ..> Aula : confere
```

##### 3. Modalidades: **Baixa**
Cadastrar, editar e excluir. Nome único e duração opcional de 15 a 240 minutos, que sugere o término ao agendar. A exclusão é bloqueada se houver aula da modalidade.

**Por que é baixa:** é um cadastro com validação de campos (nome único e duração) e um vínculo, a aula que usa a modalidade.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Modalidade {
        <<entidade>>
        nome
        descricao
        duracaoMinutos (15 a 240)
    }
    class Aula {
        modalidadeId
    }
    Aula "N" --> "1" Modalidade : modalidadeId
```

##### 4. Salas: **Baixa**
Cadastrar, editar e excluir. Nome único e capacidade de 1 a 200. A capacidade não pode ficar abaixo das vagas de aulas futuras já agendadas, e a exclusão é bloqueada se houver aula na sala.

**Por que é baixa:** é um cadastro com validação de campos (nome único e capacidade) e um vínculo, as aulas da sala, que limitam a capacidade e a exclusão.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Sala {
        <<entidade>>
        nome
        capacidade (1 a 200)
    }
    class Aula {
        salaId
        capacidade
    }
    Aula "N" --> "1" Sala : salaId
```

#### Arquitetura

- **Domínio (Java puro):**
  - agregado `Aula`, com as reservas;
  - entidades `Modalidade` e `Sala`;
  - objeto de valor `PeriodoAula` e serviço de domínio `GradeDeAulas` (choques de horário e especialidade do instrutor).
- **Casos de uso:** `ConsultarAulas` (leitura), `AgendarAula`, `CancelarAula`, `ReservarVaga`, `CancelarReserva`, `SalvarModalidade`, `ExcluirModalidade`, `SalvarSala` e `ExcluirSala`.
- **Portas e adaptadores:**
  - os repositórios gravam na tabela `registro`, no formato que já existia, por isso não houve migração de dados;
  - camadas anticorrupção para Matrículas (aluno, matrícula e plano) e Treino (instrutores);
  - relógio como porta, para os testes controlarem a hora.
- **Padrões de projeto (3):**
  - **State:** `EstadoReserva` decide as transições permitidas (fila → confirmada → presente ou falta, e o cancelamento) e recusa as que não fazem sentido, como check-in de quem está na fila.
  - **Observer:** `OuvinteDaAula` / `CancelamentoDasReservas`; os casos de uso `CancelarAula` e `FecharChamada` avisam os ouvintes da aula.
  - **Strategy:** `PoliticaDeCancelamento` / `PrazoAntesDoInicio` (prazo de 30 minutos) e `PoliticaDeFaltas` / `LimiteDeFaltasNoPeriodo` (3 faltas em 30 dias bloqueiam 7 dias). Trocar a regra não mexe na `Aula`.
- **REST:** `GET/POST/PUT/DELETE` em `/api/aulas/modalidades` e `/api/aulas/salas`; `GET/POST/PUT` em `/api/aulas/aulas`, mais `POST /api/aulas/aulas/{id}/cancelamento` e `POST /api/aulas/aulas/{id}/chamada`; `GET/POST` em `/api/aulas/reservas`, mais `POST /api/aulas/reservas/{id}/cancelamento` e `POST /api/aulas/reservas/{id}/presenca` (check-in).

### Treinos

**Descrição do domínio:** O **professor** (instrutor com **CREF**) prescreve a **ficha de treino** do aluno: os **exercícios** do catálogo distribuídos em **divisões** (Treino A, B…), com séries, repetições, descanso e carga (ou **duração**, no cardio), e uma **vigência**. O aluno pode ter mais de uma ficha **vigente**, desde que não repitam divisão. Quando uma repete, a nova **substitui** a anterior. O aluno também pode fazer um **pedido de ficha**, que o professor **aprova** ou **recusa**. No dia a dia, ele **executa** a divisão do dia, anotando as **cargas**, e o professor acompanha a **frequência**.

Abas **Meus alunos**, **Exercícios**, **Instrutores** e **Fichas** em `index.html` (`treino.js` e `treino.css`) e a **Minha área** do aluno (`aluno.html`). Código em `br.cesarfit.treino` (`domain`, `application`, `infrastructure`, `web`, `config`), em arquitetura limpa.

**Documentação:**
- **Mapa de histórias:** [mapa-historias.md](docs/ddd/treino/mapa-historias.md)
- **Linguagem onipresente:** seção [Linguagem ubíqua](docs/ddd/treino.md#linguagem-ubíqua) de treino.md
- **DDD:** [treino.md](docs/ddd/treino.md) organiza o módulo nos quatro níveis do DDD (preliminar, estratégico, tático e operacional), e o [modelo CML](docs/ddd/treino/cesarfit-treino.cml)
- **BDD:** [ficha.feature](src/test/resources/features/treino/ficha.feature), [catalogo.feature](src/test/resources/features/treino/catalogo.feature), [registro.feature](src/test/resources/features/treino/registro.feature), [solicitacao.feature](src/test/resources/features/treino/solicitacao.feature), automatizados com Cucumber

#### Funcionalidades

O módulo tem **3 funcionalidades**: 1 média e 2 baixas.

##### 1. Ficha de treino: **Média**
É a funcionalidade central do módulo. Reúne tudo o que acontece com a ficha, do pedido à execução:

- **Prescrição pelo professor:** criar, ver, editar, imprimir e renovar a ficha (a renovação copia a atual como ponto de partida, com a vigência recalculada), além de consultar o histórico de fichas do aluno.
- **Pedido do aluno:** na **Minha área**, em **Montar treino**, o aluno escolhe o professor, o objetivo e os exercícios de cada divisão e envia o pedido. O professor vê os pedidos em **Fichas > Pedidos dos alunos**: **Aprovar** abre o formulário de ficha já preenchido, e **Recusar** pede um motivo, que o aluno vê.
- **Execução pelo aluno:** na **Minha área**, em **Treino de hoje**, o aluno abre a divisão do dia, marca os exercícios feitos, anota a carga e conclui o treino. Ele vê a última carga com a variação, o histórico, a semana, a sequência de semanas treinadas e a próxima divisão sugerida.
- **Acompanhamento pelo professor:** em **Meus alunos**, cada aluno aparece uma vez, com as fichas vigentes, a validade, o último treino e a situação (em dia, sumido há 7 dias, nunca treinou ou ficha vencida). O **Ver** mostra a frequência dos últimos 30 dias e os últimos treinos.
- **Aviso de vencimento:** quando faltam 7 dias ou menos para a ficha vencer, o aluno vê um aviso no Treino de hoje, e o professor vê o selo "Vence em N dias" em Meus alunos e em Fichas.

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
    }
    class ItemPrescrito {
        <<objeto de valor>>
        exercicioId
        divisao : Divisao
        series
        repeticoes : Repeticoes
        duracaoMinutos
        descansoSegundos
        carga
    }
    class ExecucaoDeTreino {
        <<raiz do agregado>>
        alunoId
        fichaId
        divisao
        data
    }
    class SolicitacaoDeFicha {
        <<raiz do agregado>>
        alunoId
        instrutorId
        objetivo
        estado : PENDENTE | APROVADA | RECUSADA | CANCELADA
        fichaId
    }
    class Exercicio {
        nome
        grupo : GrupoMuscular
        equipamentoId
        demonstracao : Demonstracao
    }
    class Instrutor {
        nome
        cref : Cref
        ativo
    }
    class Aluno {
        <<contexto Matrículas>>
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
    ExecucaoDeTreino "N" --> "1" Ficha : fichaId
    SolicitacaoDeFicha "0..1" --> "1" Ficha : aprovada vira
```

As relações são **por id**. `Ficha`, `ExecucaoDeTreino`, `SolicitacaoDeFicha`, `Exercicio` e `Instrutor` são classes do domínio do Treino (`treino/domain`). **Aluno** e **Equipamento** pertencem a outros contextos e são acessados pelas portas `AlunosDoTreino` e `EquipamentosDoTreino`.

**Regras da prescrição (agregado `Ficha`):**
- **Estados:** a ficha nasce `VIGENTE`; `VENCIDA` é calculada pela vigência; a substituída não pode ser editada, e a vigente não pode ser excluída.
- **Várias fichas vigentes:** o aluno pode ter mais de uma ao mesmo tempo, desde que não repitam o mesmo treino (duas com Treino A, por exemplo). Se a nova repete, o professor escolhe substituir a antiga (que passa a `SUBSTITUÍDA`) ou mudar as divisões. Na edição, também não é possível repetir o treino de outra ficha vigente.
- **Vigência:** 4, 6, 8 ou 12 semanas, uma data escolhida (no máximo 180 dias) ou sem prazo. A validade é calculada pelo domínio e não pode estar no passado.
- **Vínculos:** instrutor **ativo** (na edição pode continuar o atual, mesmo inativo); aluno **inativo** não recebe ficha; equipamento **em manutenção** gera um aviso na ficha (integração com o contexto de Manutenção).
- **Composição:** divisões de A a E, até 10 exercícios cada, sem repetir; séries de 1 a 20, repetições como número ou faixa (`8-12`), descanso de 0 a 600 s e carga de 0 a 1000 kg. Exercícios de **Cardio** são prescritos por **duração** (1 a 180 min), sem séries, repetições nem carga.

**Regras do pedido (agregado `SolicitacaoDeFicha`):**
- aluno e professor ativos, objetivo obrigatório, ao menos um exercício, sem repetir, no máximo 10 por divisão, mensagem de até 300 caracteres;
- só um pedido pendente por aluno, que pode ser cancelado enquanto está pendente;
- a recusa exige motivo e só pode ser feita pelo professor escolhido (ou pela gestão);
- a aprovação cria a ficha pelo caso de uso `CriarFicha` (com todas as regras acima) e, na mesma transação, marca o pedido como aprovado.

**Regras da execução (agregado `ExecucaoDeTreino`):**
- só registra em ficha **vigente e não vencida** do próprio aluno, na ficha que tem aquela divisão;
- os exercícios precisam ser da divisão, sem repetir, pelo menos um; carga de 0 a 1000 kg (opcional) e observação de até 200 caracteres;
- cada divisão só pode ser registrada **uma vez por dia**, e o registro só pode ser desfeito no mesmo dia;
- uma ficha com treinos registrados **não pode ser excluída** (preserva o histórico).

**Por que é média:** cruza várias entidades (aluno, instrutor, exercícios, equipamento) e muda o estado de outras: a ficha nova substitui a anterior, a aprovação do pedido cria a ficha, e o registro de treino bloqueia a exclusão da ficha.

##### 2. Cadastro de exercícios: **Baixa**
Cadastrar, editar, ver e excluir um exercício. Tem nome único (a comparação ignora maiúsculas e acentos), grupo muscular de uma lista fixa, equipamento opcional, detalhes e a **demonstração da execução**: um arquivo enviado (GIF, PNG, JPG ou WEBP, até 5 MB, com o tipo conferido pelo conteúdo) ou um link http(s). O sistema já começa com um catálogo de 46 exercícios com animação. A única regra de vínculo é que a exclusão fica bloqueada se o exercício estiver em alguma ficha. É baixa porque não altera nenhuma outra entidade.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Exercicio {
        <<entidade>>
        nome
        grupo : GrupoMuscular
        equipamentoId
        detalhes
        demonstracao : Demonstracao
    }
    class Equipamento {
        <<contexto Manutenção>>
        emManutencao
    }
    class ItemPrescrito {
        exercicioId
    }
    Exercicio "N" --> "0..1" Equipamento : equipamentoId
    ItemPrescrito "N" --> "1" Exercicio : exercicioId
```

##### 3. Cadastro de instrutores: **Baixa**
Cadastrar, editar, ver e excluir um instrutor. O CREF segue o formato `000000-G/UF` e não pode se repetir. Todo instrutor novo começa **ativo**, e a situação só muda na edição. A exclusão é bloqueada se ele tiver fichas ou pedidos, e nesse caso o sistema orienta a marcar como inativo. É baixa porque só valida campos e um vínculo, sem mudar o estado de outras entidades.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Instrutor {
        <<entidade>>
        nome
        cref : Cref
        especialidade
        telefone
        ativo
    }
    class Ficha {
        instrutorId
    }
    class SolicitacaoDeFicha {
        instrutorId
    }
    Ficha "N" --> "1" Instrutor : instrutorId
    SolicitacaoDeFicha "N" --> "1" Instrutor : instrutorId
```

#### Arquitetura

- **Domínio (Java puro):**
  - agregados `Ficha`, `ExecucaoDeTreino` (registro de treino do aluno) e `SolicitacaoDeFicha` (pedido de treino do aluno);
  - entidades `Exercicio` e `Instrutor`;
  - objetos de valor `Vigencia`, `ItemPrescrito`, `Repeticoes`, `Cref`, `Demonstracao`, `CargaRealizada`, `ResumoDosTreinos` e outros.
- **Casos de uso:** `ConsultarTreino` (leitura), `CriarFicha`, `AlterarFicha`, `ExcluirFicha`, `SalvarExercicio`, `ExcluirExercicio`, `SalvarInstrutor`, `ExcluirInstrutor`, `RegistrarTreino`, `DesfazerRegistroDeTreino`, `ConsultarTreinosDoAluno`, `SolicitarFicha` e `ResponderSolicitacao` (aprovar, recusar e cancelar).
- **Persistência (JPA):** tabelas próprias `ficha`, `item_prescrito`, `exercicio`, `instrutor`, `execucao_treino`, `carga_realizada`, `solicitacao_ficha` e `exercicio_solicitado`, com chaves estrangeiras entre ficha, itens, exercícios, instrutor e registros de treino. Os dados antigos (da tabela genérica `registro`) são migrados automaticamente na primeira execução.
- **Portas e adaptadores:** adaptadores JPA para os repositórios do domínio e camadas anticorrupção para Matrículas e Manutenção.
- **REST:** `GET/POST/PUT/DELETE` em `/api/treino/exercicios`, `/api/treino/instrutores` e `/api/treino/fichas`; `GET/POST /api/treino/alunos/{alunoId}/treinos` e `DELETE .../treinos/{id}` para o registro de treino; `GET /api/treino/solicitacoes`, `GET/POST /api/treino/alunos/{alunoId}/solicitacoes`, `DELETE .../solicitacoes/{id}` (cancelar) e `POST /api/treino/solicitacoes/{id}/recusa`; a aprovação é o `POST /api/treino/fichas` com `campos.solicitacaoId`. Leitura e escrita passam pelos casos de uso, e a tela não recalcula regras de negócio.
- **Catálogo inicial:** na primeira execução, `CatalogoInicialDeExercicios` cadastra 46 exercícios (todos os grupos musculares), cada um com a animação de execução e uma orientação curta. Roda uma vez só; nomes já cadastrados são mantidos, e a gestão associa os equipamentos depois.
- **Animações de execução:** ao cadastrar ou editar um exercício, é possível **enviar um arquivo** (GIF, PNG, JPG ou WEBP, até 5 MB, salvo em `data/midias`) ou **colar um link**. A animação aparece no Ver do exercício, no botão "Como fazer" de cada item da ficha e na Minha área do aluno. As do catálogo ficam em `static/exercicios/`.
- **Telas:** a lista de Instrutores mostra até 10 resultados (a busca encontra os demais); Exercícios e Fichas são paginados de 10 em 10. O professor tem a aba **Meus alunos**, com cada aluno que ele prescreveu, a situação e a frequência. O aluno tem a **Minha área**, com as abas Treino de hoje, Histórico, Montar treino e Evolução.

### Avaliação

**Descrição do domínio:** O **avaliador** registra **avaliações** de uma **medida** do aluno (peso, % de gordura, carga…) e deixa **feedbacks** sobre elas. A partir de uma avaliação, ele cria uma **meta**, com **valor inicial** e **valor alvo**. Cada nova avaliação atualiza o **progresso**, e a meta passa de **ativa** a **atingida** quando chega a 100%.

Tela própria em `avaliacoes.html` (Avaliações e Metas). Código em `br.cesarfit.avaliacao`.

**Documentação:**
- **Mapa de histórias:** [mapa-historias.md](docs/ddd/mapa-historias.md)
- **Linguagem onipresente:** [glossario.md](docs/ddd/glossario.md)
- **DDD:** [contextos.md](docs/ddd/contextos.md) e [modelo CML](docs/ddd/cesarfit-avaliacao.cml)
- **BDD:** [feedback.feature](src/test/resources/features/avaliacao/feedback.feature), [metas.feature](src/test/resources/features/avaliacao/metas.feature)

#### Funcionalidades

O módulo tem **3 funcionalidades**: 1 alta e 2 baixas.

##### 1. Registrar e consultar avaliações: **Baixa**
Registrar e consultar as avaliações do aluno.

**Por que é baixa:** é um registro com validação de campos (medida, unidade e valor), ligado ao aluno por id, sem mudar outras entidades.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Avaliacao {
        <<raiz do agregado>>
        alunoId
        medida : Medida
        valor : Valor
        registradaEm
    }
    class Medida {
        <<objeto de valor>>
        nome
        unidade
    }
    class Aluno {
        <<contexto Matrículas>>
    }
    Aluno "1" <-- "N" Avaliacao : alunoId
    Avaliacao *-- Medida
```

##### 2. Feedback do avaliador: **Baixa**
Feedback do avaliador sobre uma avaliação.

**Por que é baixa:** só valida o texto e o vincula a uma avaliação existente.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Avaliacao {
        <<raiz do agregado>>
        medida
        valor
    }
    class Feedback {
        <<entidade>>
        texto
    }
    Avaliacao "1" *-- "N" Feedback : feedbacks
```

##### 3. Metas e progresso: **Alta**
Cálculo do progresso, estado ativa/atingida, alerta de regressão e eventos.

**Por que é alta:** envolve dois agregados (Avaliação e Meta), com estado que muda sozinho (`ATIVA` → `ATINGIDA` ao chegar a 100%), cálculo do progresso por estratégia, alerta de regressão (Decorator), histórico percorrido por Iterator e eventos de domínio (`MetaCriada`, `ProgressoRegistrado`, `MetaAtingida` e `FeedbackRegistrado`).

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Meta {
        <<raiz do agregado>>
        alunoId
        medida : Medida
        avaliacaoInicialId
        estado : ATIVA | ATINGIDA
        progresso : Progresso
    }
    class ProgressoMeta {
        <<entidade>>
        avaliacaoId
        progresso : Progresso
        registradoEm
    }
    class Avaliacao {
        <<raiz do agregado>>
        valor
    }
    class CalculoProgresso {
        <<strategy>>
        ProgressoLinear
        AlertaRegressaoDecorator
    }
    Meta "1" *-- "N" ProgressoMeta : historico
    Meta "N" --> "1" Avaliacao : avaliacaoInicialId
    ProgressoMeta "N" --> "1" Avaliacao : avaliacaoId
    Meta ..> CalculoProgresso : calcula com
```

#### Arquitetura

- **Camadas:** `domain` (Java puro), `application` (casos de uso), `infrastructure` (JPA, eventos, ACL e migração), `web` (REST) e `config`.
- **Padrões de projeto:** Strategy, Template Method, Observer, Decorator e Iterator.
- **REST:** `POST /api/avaliacoes`, `GET /api/alunos/{id}/avaliacoes`, `POST /api/avaliacoes/{id}/feedbacks`, `POST /api/metas`, `GET /api/alunos/{id}/metas` e `POST /api/metas/{id}/progressos`.

### Manutenção

**Descrição do domínio:** Cada **equipamento** tem um **patrimônio** único. Um **defeito** relatado tem **gravidade**, e a partir dele se abre uma **ordem de manutenção**, com **responsável** e **prioridade**. Abrir a ordem **bloqueia** o equipamento: o Treino avisa nas fichas que o usam. As **intervenções** vão para o **histórico**, e concluir a ordem **libera** o equipamento e resolve o defeito.

Tela própria em `manutencao.html`. Código em `br.cesarfit.manutencao` (`domain`, `application`, `infrastructure`, `web`). Os dados ficam na tabela `registro`, então não há migração e o Treino continua vendo o equipamento bloqueado.

**Documentação:**
- **Mapa de histórias:** [mapa-historias.md](docs/ddd/manutencao/mapa-historias.md)
- **Linguagem onipresente:** [glossario.md](docs/ddd/manutencao/glossario.md)
- **DDD:** [modelo CML](docs/ddd/manutencao/cesarfit-manutencao.cml)
- **BDD:** [manutencao.feature](src/test/resources/features/manutencao/manutencao.feature)

#### Funcionalidades

O módulo tem **3 funcionalidades**: 1 média e 2 baixas.

##### 1. Cadastro de equipamentos: **Baixa**
Cadastrar, editar e excluir; patrimônio único; não exclui se tiver defeito ou exercício ligado.

**Por que é baixa:** é um cadastro com validação de campos (patrimônio único). Os vínculos só bloqueiam a exclusão.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Equipamento {
        <<entidade>>
        nome
        patrimonio
        local
        situacao : DISPONIVEL | BLOQUEADO
    }
    class Defeito {
        equipamentoId
    }
    class Exercicio {
        <<contexto Treino>>
        equipamentoId
    }
    Defeito "N" --> "1" Equipamento : equipamentoId
    Exercicio "N" --> "0..1" Equipamento : equipamentoId
```

##### 2. Registro de defeitos: **Baixa**
Descrição e gravidade em um equipamento existente.

**Por que é baixa:** valida os campos e um vínculo, o equipamento existente, sem mudar outras entidades.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class Defeito {
        <<entidade>>
        equipamentoId
        descricao
        gravidade : BAIXA | MEDIA | ALTA
        situacao : REGISTRADO | EM_ORDEM | RESOLVIDO
    }
    class Equipamento {
        patrimonio
    }
    Defeito "N" --> "1" Equipamento : equipamentoId
```

##### 3. Ordens de manutenção: **Média**
Abre a ordem a partir do defeito com responsável e prioridade; **bloqueia o equipamento**; estados *Aberta → Em andamento → Concluída*; registra intervenções no histórico; ao concluir **libera o equipamento e resolve o defeito**. Muda o estado de outras entidades, por isso é média.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class OrdemDeManutencao {
        <<raiz do agregado>>
        defeitoId
        equipamentoId
        responsavel
        prioridade : BAIXA | MEDIA | ALTA
        estado : ABERTA | EM_ANDAMENTO | CONCLUIDA
        historico
    }
    class Defeito {
        gravidade
        situacao
    }
    class Equipamento {
        situacao
    }
    OrdemDeManutencao "N" --> "1" Defeito : defeitoId
    OrdemDeManutencao "N" --> "1" Equipamento : equipamentoId
```

#### Arquitetura

- **Padrões de projeto (4):**
  - **State:** `EstadoOrdem` decide as transições permitidas.
  - **Strategy:** `RegraDePrioridade` / `PrioridadePorGravidade`.
  - **Observer:** `OuvinteDaOrdem` / `BloqueioDoEquipamento` reage à abertura e à conclusão.
  - **Template Method:** `AcaoNaOrdem` (carregar → aplicar → salvar → avisar) com `Iniciar`, `RegistrarIntervencao` e `Concluir`.
- **REST:** `/api/manutencao/equipamentos`, `/defeitos`, `/ordens`, `/ordens/{id}/iniciar`, `/ordens/{id}/intervencoes`, `/ordens/{id}/concluir`.

### Acesso

**Descrição do domínio:** Cada pessoa entra com um **usuário** e uma **senha** e vê as telas do seu **perfil** (aluno, professor ou gestão). O usuário é o **CPF** para aluno, o **CREF** para professor e `gestao` para a gestão. Aluno e professor criam a senha no **primeiro acesso**, confirmando um **dado do cadastro**. Depois, podem **trocar a senha**. Quem esquece faz um **pedido de nova senha**, que a gestão **libera** depois de conferir a identidade (a pessoa refaz o primeiro acesso) ou **recusa**. A gestão também pode **redefinir o acesso** de alguém pelo cadastro.

Tela `login.html` e o menu lateral de todas as telas (`sessao.js`). Código em `br.cesarfit.acesso`. O uso está em [Login e perfis](#login-e-perfis).

**Documentação:**
- **Mapa de histórias:** [mapa-historias.md](docs/ddd/acesso/mapa-historias.md)
- **Linguagem onipresente:** seção [Linguagem onipresente](docs/ddd/acesso.md#linguagem-onipresente) de acesso.md
- **DDD:** [acesso.md](docs/ddd/acesso.md) organiza o módulo nos quatro níveis do DDD
- **BDD:** [conta.feature](src/test/resources/features/acesso/conta.feature)

#### Funcionalidades

O módulo tem **1 funcionalidade** baixa.

##### 1. Conta de acesso: **Baixa**
Login único com senha, primeiro acesso confirmando um dado do cadastro, senha cifrada e troca de senha. No **esqueci minha senha**, a pessoa informa o usuário e nasce um **pedido de redefinição** para a gestão: a senha não muda na hora. A gestão vê os pedidos pendentes com um contador no menu lateral, confere a identidade da pessoa e **libera** (a conta é apagada e a pessoa refaz o primeiro acesso) ou **recusa** (a senha atual continua valendo). A gestão também pode redefinir o acesso pelo Ver do aluno ou do instrutor, o que atende o pedido pendente.

**Regras (agregados `ContaDeAcesso` e `PedidoDeRedefinicao`):**
- só aluno e professor têm conta e pedem nova senha; uma conta por pessoa; professor inativo não entra;
- senha de 6 a 64 caracteres, com letra e número, guardada só cifrada (PBKDF2);
- a troca exige a senha atual correta e uma senha nova diferente;
- o pedido nasce `PENDENTE` e é respondido uma vez só (`LIBERADO` ou `RECUSADO`); só um pedido pendente por pessoa;
- quem nunca criou senha é orientado ao primeiro acesso, sem gerar pedido.

**Por que é baixa:** é o cadastro da conta de acesso e do pedido de nova senha, com regras simples dentro do próprio módulo. Aluno e instrutor só são lidos, pela camada anticorrupção, e não mudam.

**Entidades e relações envolvidas:**

```mermaid
classDiagram
    direction LR
    class ContaDeAcesso {
        <<raiz do agregado>>
        perfil : ALUNO | PROFESSOR
        pessoaId
        senhaCifrada
        criadaEm
        senhaAlteradaEm
    }
    class NovaSenha {
        <<objeto de valor>>
        6 a 64 caracteres
        letra e número
    }
    class Aluno {
        <<contexto Matrículas>>
        cpf
        nascimento
    }
    class Instrutor {
        <<contexto Treino>>
        cref
        telefone
        ativo
    }
    class PedidoDeRedefinicao {
        <<raiz do agregado>>
        perfil : ALUNO | PROFESSOR
        pessoaId
        estado : PENDENTE | LIBERADO | RECUSADO
        pedidoEm
        respondidoEm
    }
    ContaDeAcesso ..> NovaSenha : cria e troca com
    PedidoDeRedefinicao ..> ContaDeAcesso : liberado apaga
    ContaDeAcesso "0..1" --> "1" Aluno : pessoaId (perfil ALUNO)
    ContaDeAcesso "0..1" --> "1" Instrutor : pessoaId (perfil PROFESSOR)
```

#### Arquitetura

- **Camadas:** domínio (`ContaDeAcesso`, `PedidoDeRedefinicao`, `NovaSenha`), casos de uso (`EntrarNoSistema`, `CriarPrimeiroAcesso`, `TrocarSenha`, `PedirRedefinicaoDeSenha`, `ResponderPedidoDeRedefinicao`, `RedefinirAcesso`), persistência JPA nas tabelas `conta_acesso` e `pedido_redefinicao_senha` e camada anticorrupção para aluno e professor (`PessoasDoAcessoAcl`).
- **REST:** `POST /api/login`, `POST /api/conta/primeiro-acesso`, `PUT /api/conta/senha`, `POST /api/conta/esqueci` (pedido de nova senha), `GET /api/conta/pedidos-redefinicao`, `POST /api/conta/pedidos-redefinicao/{id}/liberacao` e `.../recusa`, `GET` e `DELETE /api/conta/{perfil}/{id}` (situação e redefinição). A sessão fica no navegador e a separação por perfil é feita nas telas (`sessao.js`); a API ainda não exige login.

## Roteiro de demonstração

1. **Login:** entre como **Gestão** (`gestao` / `gestao123`).
2. **Alunos:** cadastre um aluno e matricule-o em um plano.
3. **Treinos:**
   - Na aba **Instrutores**, cadastre um instrutor (CREF no formato `000000-G/UF`).
   - Na aba **Exercícios**, veja o catálogo inicial (use **Ver** para a animação) e cadastre um exercício novo enviando uma imagem ou colando um link.
   - Na aba **Fichas**, crie uma ficha para o aluno **João Silva** com duas divisões. Depois use **Ver** (botão **Como fazer** em cada exercício) e **Renovar**.
4. **Aulas:**
   - Cadastre uma modalidade e uma sala. Em **Treinos > Instrutores**, garanta que o instrutor tem a modalidade nas especialidades.
   - Em **Agendar aula**, crie uma aula com 1 vaga. Tente outra aula no mesmo horário e na mesma sala para ver o choque.
   - Pelo cartão da aula, reserve para dois alunos de plano Completo: o segundo vai para a fila. Cancele a primeira reserva e confira a promoção da fila.
   - Tente reservar com um aluno do plano Essencial para ver a recusa.
   - A partir de 15 minutos antes da aula, use **Check-in** no cartão. Depois do início, use **Fechar chamada**: quem não fez check-in fica com falta (os cenários de [presenca.feature](src/test/resources/features/aulas/presenca.feature) mostram o bloqueio por 3 faltas).
5. **Financeiro:** gere uma mensalidade avulsa com vencimento no passado, confira multa e juros, faça pagamentos parciais até quitar e aplique um cupom em outra mensalidade.
6. **Avaliações:** registre uma avaliação e um feedback. Crie uma meta a partir dela, registre progressos e veja o histórico.
7. **Manutenção:** cadastre um equipamento, registre um defeito, abra uma ordem e conclua. Se o equipamento estiver ligado a um exercício, a ficha mostra o aviso enquanto a ordem estiver aberta.
8. **Outros perfis:** clique em **Sair** e entre com o CREF `123456-G/PE` (Professor, que abre em **Meus alunos**) e depois com o CPF `529.982.247-25` (Aluno, que vê a ficha por divisão, marca os exercícios feitos com a carga e conclui o treino; o registro aparece no histórico e na coluna **Último treino** do professor; em **Montar meu treino** ele envia um pedido, que o professor aprova ou recusa em **Fichas > Pedidos dos alunos**); a senha das duas contas é `cesar123`. Para ver o **primeiro acesso**, cadastre um aluno novo e entre com o CPF dele deixando a senha em branco. Para ver o **pedido de nova senha**, digite o CPF do João no login, clique em **Esqueci minha senha** e, como Gestão, responda em **Pedidos de senha** no menu lateral.

## Testes

`mvn test` roda todos:

- **Matrículas:** 12 cenários Cucumber de planos, alunos, matrícula (contratar, renovar, cancelar) e convidados ([features/matriculas](src/test/resources/features/matriculas)).
- **Aulas:** [AulaTest](src/test/java/br/cesarfit/aulas/domain/AulaTest.java), [GradeDeAulasTest](src/test/java/br/cesarfit/aulas/domain/GradeDeAulasTest.java) e [PresencaEFaltasTest](src/test/java/br/cesarfit/aulas/domain/PresencaEFaltasTest.java) (32 testes do agregado, da fila, dos choques de horário, dos estados e das políticas, sem Spring) e 38 cenários Cucumber de agendamento, reservas e presença ([features/aulas](src/test/resources/features/aulas)), com os adaptadores reais e um relógio fixo.
- **Treino:** [FichaTest](src/test/java/br/cesarfit/treino/domain/FichaTest.java) e [ExecucaoDeTreinoTest](src/test/java/br/cesarfit/treino/domain/ExecucaoDeTreinoTest.java) (regras dos agregados, sem Spring), [TreinoIntegracaoTest](src/test/java/br/cesarfit/treino/integracao/TreinoIntegracaoTest.java) (casos de uso com o banco), [MigracaoTreinoTest](src/test/java/br/cesarfit/treino/integracao/MigracaoTreinoTest.java) (migração dos dados antigos), [DemonstracaoTest](src/test/java/br/cesarfit/treino/integracao/DemonstracaoTest.java) (catálogo inicial, upload e link das animações) e 46 cenários Cucumber da ficha e dos cadastros, incluindo 9 da execução do treino pelo aluno e 10 do pedido de ficha ([features/treino](src/test/resources/features/treino)).
- **Avaliação:** testes de domínio, de integração e cenários Cucumber ([features/avaliacao](src/test/resources/features/avaliacao)).
- **Financeiro:** testes de domínio e cenários Cucumber de cupons, despesas, edição, geração e regularização ([features/financeiro](src/test/resources/features/financeiro)).
- **Manutenção:** `OrdemDeManutencaoTest` e cenários Cucumber ([features/manutencao](src/test/resources/features/manutencao)).
- **Acesso:** [ContaDeAcessoTest](src/test/java/br/cesarfit/acesso/domain/ContaDeAcessoTest.java) (regras da senha, sem Spring), [PedidoDeRedefinicaoTest](src/test/java/br/cesarfit/acesso/domain/PedidoDeRedefinicaoTest.java) (ciclo do pedido de nova senha), [EntrarNoSistemaTest](src/test/java/br/cesarfit/acesso/EntrarNoSistemaTest.java) (primeiro acesso, login, pedido de nova senha, troca e redefinição), 17 cenários Cucumber ([features/acesso](src/test/resources/features/acesso)) e [DadosDeDemonstracaoTest](src/test/java/br/cesarfit/DadosDeDemonstracaoTest.java) (contas de demonstração).

## O que falta / limitações conhecidas

- **Login:** a sessão fica só no navegador e a separação por perfil é feita nas telas (`sessao.js`); a API ainda não exige login. A senha da gestão fica em `application.properties`.
- **Área do aluno:** mostra o treino do dia com registro de cargas, o histórico, o pedido de treino, as avaliações e as metas. Mensalidades, reservas de aulas e plano aparecem como "em breve".
- **Arquitetura:** Matrículas ainda usa o modelo genérico (`Registro`, com campos chave-valor) e a classe de serviço `Operacoes`; os demais módulos estão em camadas DDD.
- **Testes:** Matrículas tem só os cenários BDD, sem testes de unidade (as regras ficam no serviço `Operacoes`).
- **Documentação:** todos os módulos têm descrição do domínio, linguagem onipresente, documentação DDD, mapa de histórias e cenários BDD. Não há protótipo formal de telas.
- **Alterar avaliação:** o caso de uso existe (`AlterarAvaliacao`), mas não tem endpoint nem tela.
- **Dados antigos:** exercícios com nome repetido cadastrados antes da regra de nome único continuam no banco, e fichas antigas não têm vigência nem objetivo até serem editadas.
- **Aulas antigas:** aulas criadas antes do módulo Aulas em camadas não têm data, horário, sala nem instrutor. Elas continuam no histórico, mas só aceitam reservas depois de editadas.

## Créditos

Animações dos exercícios: **© Gym visual — https://gymvisual.com/**. Os arquivos foram obtidos do [exercises-dataset](https://github.com/hasaneyldrm/exercises-dataset), que os redistribui com permissão em 180×180 e exige este crédito. Uso apenas acadêmico, sem fins comerciais.
