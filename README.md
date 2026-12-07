# CESARFIT

Sistema de gestão de academia: planos, alunos e matrículas, financeiro, aulas, treinos, avaliações e manutenção de equipamentos. É um protótipo acadêmico para demonstração local, com login simples por tipo de conta (aluno, professor e gestão).

## Como executar

Requisitos: **JDK 17** e **Maven**.

```bash
mvn spring-boot:run      # abre em http://localhost:8081
mvn test                 # testes unitários, de integração e cenários Cucumber
```

Os dados ficam em um banco H2 em arquivo (`data/cesarfit`). Para começar do zero, apague a pasta `data/` com o app parado. Na primeira execução, o app cadastra três planos (Essencial, Completo e Premium), um catálogo de 46 exercícios com animação de execução, um professor e um aluno de demonstração, e ajusta automaticamente os dados de versões anteriores. Imagens enviadas pela tela ficam em `data/midias/`.

## Acesso (conta de acesso com senha)

Ao abrir o sistema, a tela `login.html` pede o **usuário** e a **senha**; o tipo de conta é reconhecido pelo que foi digitado:

| Conta | Usuário | Telas |
|---|---|---|
| **Aluno** | CPF cadastrado na matrícula + senha própria | Minha área (`aluno.html`): ficha de treino vigente, avaliações e metas |
| **Professor** | CREF de um instrutor **ativo** + senha própria | Treinos (Meus alunos, Exercícios e Fichas) e Avaliações |
| **Gestão** | Usuário `gestao` e senha `gestao123` (em `application.properties`) | Todos os módulos |

- **Primeiro acesso:** quem ainda não tem senha deixa o campo em branco e clica em Entrar. O sistema pede um dado do cadastro (aluno: data de nascimento; professor: telefone) e a pessoa cria a senha (6 a 64 caracteres, com letra e número).
- **Senha cifrada:** só o resultado do PBKDF2 (com sal aleatório) é gravado, na tabela `conta_acesso`.
- **Esqueci minha senha:** link no login; a pessoa confirma o mesmo dado do cadastro do primeiro acesso e cria uma senha nova.
- **Trocar senha:** botão no menu lateral, pedindo a senha atual.
- **Redefinir acesso:** a gestão vê no **Ver** do aluno ou do instrutor se a pessoa já criou senha e pode redefinir; no próximo login, ela faz o primeiro acesso de novo.

**Contas de demonstração** (criadas na primeira execução, uma vez só):

| Perfil | Usuário | Senha |
|---|---|---|
| Professor | `123456-G/PE` (Carla Mendes) | `cesar123` |
| Aluno | `529.982.247-25` (João Silva, matriculado no plano Completo) | `cesar123` |
| Gestão | `gestao` | `gestao123` |

Código em `br.cesarfit.acesso`: domínio (`ContaDeAcesso`, `NovaSenha`), casos de uso (`EntrarNoSistema`, `CriarPrimeiroAcesso`, `RecuperarSenha`, `TrocarSenha`, `RedefinirAcesso`), camada anticorrupção para aluno e professor (`PessoasDoAcessoAcl`) e API em `/api/login` e `/api/conta/...`. A sessão fica no navegador e a separação por perfil é feita nas telas (`sessao.js`); a API ainda não exige login.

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
docs/ddd/                                        # documentação DDD (Avaliação, Treino, Financeiro, Manutenção, Aulas)
```

## Funcionalidades

A classificação de complexidade é uma proposta e **ainda não foi validada pelo professor**.

| Módulo | Funcionalidade | Nível |
|---|---|---|
| **Matrículas** | Cadastro de planos | Baixa |
| | Cadastro de alunos (CPF validado e único) | Baixa |
| | Matrícula: contratar, renovar emendando a vigência, cancelar | Média |
| | Convidados do plano Premium (até 5 visitas por mês) | Média |
| **Financeiro** | Cupons: código único, desconto de 1% a 50%, validade, limite de usos e aplicação na mensalidade | Baixa |
| | Despesas: por categoria, sem duplicidade, com repetição mensal ou em parcelas | Baixa |
| | Regularização de mensalidades: geração (automática e avulsa), multa de 2% e juros de 1% ao mês, pagamento parcial, quitação e troca de plano | Média |
| **Aulas** | Modalidades (nome único, duração) | Baixa |
| | Salas (nome único, capacidade) | Baixa |
| | Agendamento de aulas: instrutor ativo que atende a modalidade, choques de instrutor e de sala, vagas até a capacidade da sala, editar e cancelar | Média |
| | Reservas, check-in e faltas (justificativa abaixo) | Alta |
| **Treinos** | Cadastro de exercícios (nome único, grupo muscular, equipamento, demonstração por arquivo ou link, catálogo inicial) | Baixa |
| | Cadastro de instrutores (CREF validado, situação ativo/inativo) | Baixa |
| | Ficha de treino, com renovação a partir de outra (justificativa abaixo) | Alta |
| | Registro de treino pelo aluno: marcar exercícios feitos com a carga usada, um registro por divisão ao dia, desfazer no mesmo dia, resumo da semana e próxima divisão sugerida | Média |
| | Pedido de treino montado pelo aluno: escolhe exercícios e divisões, envia ao professor, que aprova (vira ficha) ou recusa com motivo; o aluno pode cancelar | Média |
| **Avaliação** | Registrar e consultar avaliações | Baixa |
| | Feedback do avaliador | Baixa |
| | Metas e progresso: cálculo, estado ativa/atingida, alerta de regressão, eventos | Alta |
| **Manutenção** | Cadastro de equipamentos (patrimônio único) | Baixa |
| | Registro de defeitos (gravidade) | Baixa |
| | Ordem de manutenção: prioridade, responsável, estados, histórico, bloqueia e libera o equipamento | Média |
| **Acesso** | Conta de acesso: login único com senha, primeiro acesso e "esqueci minha senha" confirmando um dado do cadastro, senha cifrada, troca de senha e redefinição pela gestão | Baixa |

Total: **23 funcionalidades** (13 baixas, 7 médias e 3 altas).

### Treinos: funcionalidades e justificativa de complexidade

O módulo tem **5 funcionalidades**: 1 alta, 2 médias e 2 baixas.

**Critério usado:**
- **Baixa:** cadastro com validação de campos e, no máximo, uma verificação de vínculo.
- **Média:** regra que cruza entidades ou muda o estado de outra entidade.
- **Alta:** várias regras e estados ligados, envolvendo vários agregados e contextos.

#### 1. Ficha de treino: **Alta**
Criar, ver, editar, imprimir, renovar (copiar a ficha atual como ponto de partida da próxima, com a vigência recalculada) e consultar o histórico de fichas do aluno. O professor tem ainda a lista **Meus alunos**, com a ficha atual de cada aluno que ele prescreveu.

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
        descansoSegundos
        carga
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
```

As relações são **por id**: a ficha guarda `alunoId` e `instrutorId`, o item guarda `exercicioId` e o exercício guarda `equipamentoId`. `Ficha`, `ItemPrescrito`, `Exercicio` e `Instrutor` são classes do domínio do Treino (`treino/domain`). **Aluno** e **Equipamento** pertencem a outros contextos e são acessados pelas portas `AlunosDoTreino` e `EquipamentosDoTreino`.

- **`Ficha`** é a raiz do agregado. Contém os **itens prescritos** e os objetos de valor **`Vigencia`**, **`Repeticoes`**, **`Divisao`** e **`Objetivo`**.
- **Aluno:** vem do contexto de Matrículas, por uma camada anticorrupção. A ficha precisa da **situação** dele (ativo/inativo).
- **Instrutor:** precisa estar **ativo** para receber uma ficha nova.
- **Exercício:** traz o **grupo muscular** e o **equipamento**. O equipamento vem do contexto de Manutenção, que informa se está em manutenção.

**Por que é alta:**
1. **Estado e ciclo de vida.**
   - A ficha nasce `VIGENTE`.
   - O aluno pode ter **várias fichas vigentes ao mesmo tempo, desde que não repitam o mesmo treino** (duas com Treino A, por exemplo). Se a ficha nova repete um treino de outra vigente, o professor escolhe: confirma a substituição (a antiga passa a `SUBSTITUÍDA`, ou seja, a operação altera **outro registro do mesmo agregado**) ou volta e muda as divisões. Sem a confirmação, a ficha é recusada; na edição, também não é possível repetir o treino de outra ficha vigente.
   - `VENCIDA` é calculada pela vigência.
   - Uma ficha substituída não pode ser editada, e a vigente não pode ser excluída.
2. **Vigência com regras próprias.** A duração pode ser de 4, 6, 8 ou 12 semanas, numa data escolhida (no máximo 180 dias) ou sem prazo. A validade é calculada pelo domínio e não pode estar no passado.
3. **Regras cruzando entidades.**
   - **Instrutor:** precisa estar **ativo**. Na edição, pode continuar o atual mesmo que tenha ficado inativo.
   - **Aluno:** se estiver **inativo**, não recebe ficha.
   - **Equipamento:** se estiver em **manutenção**, a ficha mostra um aviso (integração com outro contexto).
4. **Composição da prescrição.**
   - Divisões de A a E, com até 10 exercícios cada e sem repetir exercício.
   - Repetições como número ou faixa (`8-12`), séries de 1 a 20, descanso de 0 a 600 s e carga de 0 a 1000 kg.
   - Exercícios de **Cardio** são prescritos por **duração** (1 a 180 min), sem séries, repetições nem carga.
   - Observação por exercício e ordem de execução definida pelo instrutor.

#### 2. Registro de treino pelo aluno: **Média**
Na **Minha área**, o aluno abre a divisão do dia (A, B, C...), marca os exercícios que fez, informa a carga usada e conclui o treino. A tela mostra a última carga de cada exercício com a variação, o histórico, os treinos da semana e a próxima divisão sugerida. O professor vê em **Meus alunos** a data do último treino de cada aluno e o selo "Sumido" depois de 7 dias sem treinar.

**Regras (agregado `ExecucaoDeTreino`):**
- só registra na ficha **vigente e não vencida** do próprio aluno;
- a divisão precisa existir na ficha, e os exercícios precisam ser dessa divisão, sem repetir, pelo menos um;
- carga de 0 a 1000 kg (opcional) e observação de até 200 caracteres;
- cada divisão só pode ser registrada **uma vez por dia**;
- desfazer só no mesmo dia e só pelo dono do registro;
- uma ficha com treinos registrados **não pode ser excluída** (preserva o histórico do aluno).

É média porque cruza entidades (ficha, divisões, itens e aluno) e o registro passa a interferir em outra entidade: bloqueia a exclusão da ficha e alimenta a sugestão da próxima divisão.

#### 3. Pedido de treino montado pelo aluno: **Média**
Na **Minha área**, em **Montar meu treino**, o aluno escolhe o professor e o objetivo, toca nos exercícios do catálogo (com as animações) para colocá-los nos treinos A a E e envia o pedido. O professor vê os pedidos na aba **Pedidos dos alunos**: **Aprovar** abre o formulário de ficha já preenchido com os exercícios escolhidos para ele definir séries, repetições, carga e vigência; **Recusar** pede o motivo, que o aluno vê na Minha área.

**Regras (agregado `SolicitacaoDeFicha`, estados `PENDENTE`, `APROVADA`, `RECUSADA` e `CANCELADA`):**
- aluno ativo e professor ativo; objetivo obrigatório;
- ao menos um exercício, sem repetir, no máximo 10 por divisão; mensagem de até 300 caracteres;
- só um pedido pendente por aluno; o aluno pode cancelar enquanto está pendente;
- a recusa exige motivo e só pode ser feita pelo professor escolhido (ou pela gestão);
- a aprovação cria a ficha pelo caso de uso `CriarFicha` (todas as regras da funcionalidade 1, inclusive substituir a ficha vigente) e, na mesma transação, marca o pedido como aprovado; pedido já respondido não é aprovado de novo;
- instrutor com pedidos não pode ser excluído.

É média porque tem ciclo de estados próprio e a aprovação altera outro agregado (cria a ficha e substitui a anterior).

#### 4. Cadastro de exercícios: **Baixa**
Cadastrar, editar, ver e excluir um exercício. Tem nome único (a comparação ignora maiúsculas e acentos), grupo muscular de uma lista fixa, equipamento opcional, detalhes e a **demonstração da execução**: um arquivo enviado (GIF, PNG, JPG ou WEBP, até 5 MB, com o tipo conferido pelo conteúdo) ou um link http(s). O sistema já começa com um catálogo de 46 exercícios com animação. A única regra de vínculo é que a exclusão fica bloqueada se o exercício estiver em alguma ficha. É baixa porque não altera nenhuma outra entidade.

#### 5. Cadastro de instrutores: **Baixa**
Cadastrar, editar, ver e excluir um instrutor. O CREF segue o formato `000000-G/UF` e não pode se repetir. Todo instrutor novo começa **ativo**, e a situação só muda na edição. A exclusão é bloqueada se ele tiver fichas, e nesse caso o sistema orienta a marcar como inativo. É baixa porque só valida campos e um vínculo, sem mudar o estado de outras entidades.

### Aulas: funcionalidades e justificativa de complexidade

O módulo tem **4 funcionalidades**: 1 alta, 1 média e 2 baixas. Os cenários de cada regra estão em [agendamento.feature](src/test/resources/features/aulas/agendamento.feature) e [reservas.feature](src/test/resources/features/aulas/reservas.feature).

#### 1. Reservas, check-in e faltas: **Alta**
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
5. **Padrões de projeto** (detalhes em [Módulo Aulas](#módulo-aulas-ddd)): State nos estados da reserva, Observer no cancelamento da aula e Strategy nas políticas de cancelamento e de faltas.

#### 2. Agendamento de aulas: **Média**
Agendar, editar e cancelar aulas. O instrutor precisa estar ativo e ter a modalidade entre as especialidades (sem diferenciar maiúsculas e acentos). O mesmo instrutor e a mesma sala não podem ter duas aulas que se sobrepõem no mesmo dia. As vagas não passam da capacidade da sala nem ficam abaixo das reservas confirmadas, e a aula precisa ser no futuro, com duração de 15 minutos a 4 horas. É média porque valida várias entidades, mas só altera a própria aula (o efeito sobre as reservas é da funcionalidade 1).

#### 3. Modalidades: **Baixa**
Cadastrar, editar e excluir. Nome único e duração opcional de 15 a 240 minutos, que sugere o término ao agendar. A exclusão é bloqueada se houver aula da modalidade.

#### 4. Salas: **Baixa**
Cadastrar, editar e excluir. Nome único e capacidade de 1 a 200. A capacidade não pode ficar abaixo das vagas de aulas futuras já agendadas, e a exclusão é bloqueada se houver aula na sala.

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
8. **Outros perfis:** clique em **Sair** e entre com o CREF `123456-G/PE` (Professor, que abre em **Meus alunos**) e depois com o CPF `529.982.247-25` (Aluno, que vê a ficha por divisão, marca os exercícios feitos com a carga e conclui o treino; o registro aparece no histórico e na coluna **Último treino** do professor; em **Montar meu treino** ele envia um pedido, que o professor aprova ou recusa na aba **Pedidos dos alunos**); a senha das duas contas é `cesar123`. Para ver o **primeiro acesso**, cadastre um aluno novo e entre com o CPF dele deixando a senha em branco.

## Módulo Treino (arquitetura limpa e DDD)

- **Documentação:** [docs/ddd/treino.md](docs/ddd/treino.md) organiza o módulo nos quatro níveis do DDD (preliminar, estratégico, tático e operacional), com a linguagem ubíqua. Em [docs/ddd/treino](docs/ddd/treino) estão o [mapa de histórias](docs/ddd/treino/mapa-historias.md) e o [modelo CML](docs/ddd/treino/cesarfit-treino.cml).
- **Domínio (Java puro):**
  - agregados `Ficha`, `ExecucaoDeTreino` (registro de treino do aluno) e `SolicitacaoDeFicha` (pedido de treino do aluno);
  - entidades `Exercicio` e `Instrutor`;
  - objetos de valor `Vigencia`, `ItemPrescrito`, `Repeticoes`, `Cref`, `Demonstracao`, `CargaRealizada`, `ResumoDosTreinos` e outros.
- **Casos de uso:** `ConsultarTreino` (leitura), `CriarFicha`, `AlterarFicha`, `ExcluirFicha`, `SalvarExercicio`, `ExcluirExercicio`, `SalvarInstrutor`, `ExcluirInstrutor`, `RegistrarTreino`, `DesfazerRegistroDeTreino`, `ConsultarTreinosDoAluno`, `SolicitarFicha` e `ResponderSolicitacao` (aprovar, recusar e cancelar).
- **Persistência (JPA):** tabelas próprias `ficha`, `item_prescrito`, `exercicio`, `instrutor`, `execucao_treino`, `carga_realizada`, `solicitacao_ficha` e `exercicio_solicitado`, com chaves estrangeiras entre ficha, itens, exercícios, instrutor e registros de treino. Os dados antigos (da tabela genérica `registro`) são migrados automaticamente na primeira execução.
- **Portas e adaptadores:** adaptadores JPA para os repositórios do domínio e camadas anticorrupção para Matrículas e Manutenção.
- **BDD:** cenários em [features/treino](src/test/resources/features/treino), automatizados com Cucumber.
- **REST:** `GET/POST/PUT/DELETE` em `/api/treino/exercicios`, `/api/treino/instrutores` e `/api/treino/fichas`; `GET/POST /api/treino/alunos/{alunoId}/treinos` e `DELETE .../treinos/{id}` para o registro de treino; `GET /api/treino/solicitacoes`, `GET/POST /api/treino/alunos/{alunoId}/solicitacoes`, `DELETE .../solicitacoes/{id}` (cancelar) e `POST /api/treino/solicitacoes/{id}/recusa`; a aprovação é o `POST /api/treino/fichas` com `campos.solicitacaoId`. Leitura e escrita passam pelos casos de uso, e a tela não recalcula regras de negócio.
- **Catálogo inicial:** na primeira execução, `CatalogoInicialDeExercicios` cadastra 46 exercícios (todos os grupos musculares), cada um com a animação de execução e uma orientação curta. Roda uma vez só; nomes já cadastrados são mantidos, e a gestão associa os equipamentos depois.
- **Animações de execução:** ao cadastrar ou editar um exercício, é possível **enviar um arquivo** (GIF, PNG, JPG ou WEBP, até 5 MB, salvo em `data/midias`) ou **colar um link**. A animação aparece no Ver do exercício, no botão "Como fazer" de cada item da ficha e na Minha área do aluno. As do catálogo ficam em `static/exercicios/`.
- **Telas:** a lista de Instrutores mostra até 10 resultados (a busca encontra os demais); Exercícios e Fichas são paginados de 10 em 10. O professor tem a aba **Meus alunos**, com a ficha atual de cada aluno que ele prescreveu.

## Módulo Financeiro (DDD)

Tela própria em `financeiro.html`. Código em `br.cesarfit.financeiro` (`domain`, `application`, `infrastructure`, `web`, `config`).

- **Documentação:** [docs/ddd/financeiro](docs/ddd/financeiro) (contextos nos quatro níveis do DDD, glossário, mapa de histórias, CML e modelo de classes).
- **Agregados:** `Mensalidade`, `Cupom`, `PlanoDeCobranca`, `Despesa` e `DespesaRecorrente`.
- **Rotinas diárias:** geração das mensalidades que vencem nos próximos 7 dias e lançamento das despesas recorrentes de valor fixo.
- **Padrões:** Strategy (`PoliticaDeEncargos` / `MultaEJurosDeMora`), camada anticorrupção para Matrículas, Repository e Value Objects.
- **REST:** em `/api/financeiro` (`/mensalidades`, `/mensalidades/{id}/pagamentos`, `/mensalidades/{id}/cupom`, `/cupons`, `/despesas`, `/resumo` e outros).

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
- **Padrões de projeto (3):**
  - **State:** `EstadoReserva` decide as transições permitidas (fila → confirmada → presente ou falta, e o cancelamento) e recusa as que não fazem sentido, como check-in de quem está na fila.
  - **Observer:** `OuvinteDaAula` / `CancelamentoDasReservas`; os casos de uso `CancelarAula` e `FecharChamada` avisam os ouvintes da aula.
  - **Strategy:** `PoliticaDeCancelamento` / `PrazoAntesDoInicio` (prazo de 30 minutos) e `PoliticaDeFaltas` / `LimiteDeFaltasNoPeriodo` (3 faltas em 30 dias bloqueiam 7 dias). Trocar a regra não mexe na `Aula`.
- **REST:** `GET/POST/PUT/DELETE` em `/api/aulas/modalidades` e `/api/aulas/salas`; `GET/POST/PUT` em `/api/aulas/aulas`, mais `POST /api/aulas/aulas/{id}/cancelamento` e `POST /api/aulas/aulas/{id}/chamada`; `GET/POST` em `/api/aulas/reservas`, mais `POST /api/aulas/reservas/{id}/cancelamento` e `POST /api/aulas/reservas/{id}/presenca` (check-in).

## Módulo Avaliação (DDD)

- **Documentação:** em [docs/ddd](docs/ddd) estão o glossário, o mapa de histórias, os contextos e o modelo CML.
- **Camadas:** `domain` (Java puro), `application` (casos de uso), `infrastructure` (JPA, eventos, ACL e migração), `web` (REST) e `config`.
- **Padrões de projeto:** Strategy, Template Method, Observer, Decorator e Iterator.
- **REST:** `POST /api/avaliacoes`, `GET /api/alunos/{id}/avaliacoes`, `POST /api/avaliacoes/{id}/feedbacks`, `POST /api/metas`, `GET /api/alunos/{id}/metas` e `POST /api/metas/{id}/progressos`.

## Módulo Manutenção (DDD)

Tela própria em `manutencao.html`. Código em `br.cesarfit.manutencao` (`domain`, `application`, `infrastructure`, `web`). Os dados ficam na tabela `registro`, então não há migração e o Treino continua vendo o equipamento bloqueado.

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

- **Aulas:** [AulaTest](src/test/java/br/cesarfit/aulas/domain/AulaTest.java), [GradeDeAulasTest](src/test/java/br/cesarfit/aulas/domain/GradeDeAulasTest.java) e [PresencaEFaltasTest](src/test/java/br/cesarfit/aulas/domain/PresencaEFaltasTest.java) (32 testes do agregado, da fila, dos choques de horário, dos estados e das políticas, sem Spring) e 38 cenários Cucumber de agendamento, reservas e presença ([features/aulas](src/test/resources/features/aulas)), com os adaptadores reais e um relógio fixo.
- **Treino:** [FichaTest](src/test/java/br/cesarfit/treino/domain/FichaTest.java) e [ExecucaoDeTreinoTest](src/test/java/br/cesarfit/treino/domain/ExecucaoDeTreinoTest.java) (regras dos agregados, sem Spring), [TreinoIntegracaoTest](src/test/java/br/cesarfit/treino/integracao/TreinoIntegracaoTest.java) (casos de uso com o banco), [MigracaoTreinoTest](src/test/java/br/cesarfit/treino/integracao/MigracaoTreinoTest.java) (migração dos dados antigos), [DemonstracaoTest](src/test/java/br/cesarfit/treino/integracao/DemonstracaoTest.java) (catálogo inicial, upload e link das animações) e 40 cenários Cucumber, 9 do registro de treino e 10 do pedido de treino ([features/treino](src/test/resources/features/treino)).
- **Avaliação:** testes de domínio, de integração e cenários Cucumber ([features/avaliacao](src/test/resources/features/avaliacao)).
- **Financeiro:** testes de domínio e cenários Cucumber de cupons, despesas, edição, geração e regularização ([features/financeiro](src/test/resources/features/financeiro)).
- **Manutenção:** `OrdemDeManutencaoTest` e cenários Cucumber ([features/manutencao](src/test/resources/features/manutencao)).
- **Acesso:** [ContaDeAcessoTest](src/test/java/br/cesarfit/acesso/domain/ContaDeAcessoTest.java) (regras da senha, sem Spring), [EntrarNoSistemaTest](src/test/java/br/cesarfit/acesso/EntrarNoSistemaTest.java) (primeiro acesso, login, esqueci a senha, troca e redefinição), 13 cenários Cucumber ([features/acesso](src/test/resources/features/acesso)) e [DadosDeDemonstracaoTest](src/test/java/br/cesarfit/DadosDeDemonstracaoTest.java) (contas de demonstração).

## O que falta / limitações conhecidas

- **Login:** a sessão fica só no navegador e a separação por perfil é feita nas telas (`sessao.js`); a API ainda não exige login. A senha da gestão fica em `application.properties`.
- **Área do aluno:** mostra ficha, avaliações e metas. Mensalidades, reservas de aulas e plano aparecem como "em breve".
- **Arquitetura:** Matrículas ainda usa o modelo genérico (`Registro`, com campos chave-valor) e a classe de serviço `Operacoes`; os demais módulos estão em camadas DDD.
- **Testes:** Matrículas não tem testes automatizados.
- **Documentação DDD:** cobre Avaliação, Treino, Financeiro, Manutenção e Aulas. Não há protótipo formal de telas.
- **Alterar avaliação:** o caso de uso existe (`AlterarAvaliacao`), mas não tem endpoint nem tela.
- **Registro de cargas:** não há histórico de cargas por exercício ao longo do tempo.
- **Dados antigos:** exercícios com nome repetido cadastrados antes da regra de nome único continuam no banco, e fichas antigas não têm vigência nem objetivo até serem editadas.
- **Aulas antigas:** aulas criadas antes do módulo Aulas em camadas não têm data, horário, sala nem instrutor. Elas continuam no histórico, mas só aceitam reservas depois de editadas.

## Créditos

Animações dos exercícios: **© Gym visual — https://gymvisual.com/**. Os arquivos foram obtidos do [exercises-dataset](https://github.com/hasaneyldrm/exercises-dataset), que os redistribui com permissão em 180×180 e exige este crédito. Uso apenas acadêmico, sem fins comerciais.
