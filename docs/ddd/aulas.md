# DDD — Contexto de Aulas coletivas

## Linguagem ubíqua
| Termo | Significado |
|---|---|
| **Modalidade** | Tipo de aula oferecida (Yoga, Spinning, Funcional...), com duração sugerida |
| **Sala** | Espaço onde a aula acontece; a capacidade dela limita as vagas da aula |
| **Aula** | Turma agendada: modalidade, sala, instrutor, data, início, término e vagas |
| **Choque de horário** | Duas aulas no mesmo dia cujos horários se sobrepõem (aulas em sequência não se chocam) |
| **Reserva** | A vaga (ou o lugar na fila) de um aluno em uma aula |
| **Confirmada / Fila / Presente / Falta / Cancelada** | Ocupa uma vaga; aguarda vaga por ordem de chegada; compareceu; tinha vaga e não compareceu; cancelada pelo aluno, junto com a aula ou fila que não teve vaga |
| **Promoção da fila** | Quando uma vaga é liberada, o primeiro da fila passa a confirmado |
| **Prazo de cancelamento** | Vaga confirmada só pode ser cancelada até 30 minutos antes do início |
| **Check-in / Presente** | Registro de que o aluno com vaga confirmada compareceu; abre 15 minutos antes do início |
| **Chamada** | Fechada depois que a aula começa: quem tinha vaga e não fez check-in fica com **Falta**, e a aula passa a **Realizada** |
| **Bloqueio por faltas** | 3 faltas nos últimos 30 dias deixam o aluno 7 dias sem reservar, contados da falta mais recente |
| **Aberta / Lotada / Em andamento / Chamada pendente / Realizada / Cancelada** | Situação da aula mostrada na tela, calculada a partir da hora atual e do estado da aula |

## Modelo
- **Agregado `Aula`** (raiz) com as **entidades `Reserva`**. Invariantes:
  - nome, modalidade, sala, instrutor, data e horário obrigatórios; agendada para o futuro;
  - vagas inteiras, maiores que zero e no máximo a capacidade da sala;
  - aluno sem reserva ativa duplicada na mesma aula;
  - com vaga a reserva é confirmada, sem vaga vai para o fim da fila;
  - reservas encerram quando a aula começa; aula cancelada não aceita reservas;
  - vaga confirmada só é cancelada até 30 minutos antes; a vaga liberada vai para o primeiro da fila;
  - as vagas não ficam abaixo das confirmadas; aumentar as vagas chama a fila;
  - cancelar a aula cancela todas as reservas ativas; aula iniciada não é alterada nem cancelada;
  - check-in só de vaga confirmada, a partir de 15 minutos antes; a chamada fecha uma vez, depois do início;
  - aula realizada não aceita reserva, check-in, cancelamento nem alteração.
- **Entidades:** `Modalidade` (nome único, duração de 15 a 240 min) e `Sala` (nome único, capacidade de 1 a 200).
- **Objeto de valor:** `PeriodoAula` (início e término, 15 min a 4 h, `sobrepoe`).
- **Padrões de projeto:**
  - **State** — `EstadoReserva`: cada estado diz para onde a reserva pode ir (`aoCancelar`, `aoRegistrarPresenca`, `aoFecharChamada`, `aoConfirmar`) e recusa o resto com a mensagem de negócio.
  - **Observer** — `OuvinteDaAula` (`aulaCancelada`, `chamadaFechada`), implementado por `CancelamentoDasReservas`; os casos de uso avisam os ouvintes na mesma transação.
  - **Strategy** — `PoliticaDeCancelamento` (`PrazoAntesDoInicio`, 30 min) e `PoliticaDeFaltas` (`LimiteDeFaltasNoPeriodo`, 3 em 30 dias → 7 dias), escolhidas em `AulasConfig`.
- **Serviço de domínio:** `GradeDeAulas` — regras que envolvem mais de uma aula: choque do instrutor, choque da sala, choque do aluno, e se o instrutor atende a modalidade.
- **Repositórios (portas do domínio):** `AulaRepository` (carrega e grava a aula junto com as reservas), `ModalidadeRepository`, `SalaRepository`.

## Contextos vizinhos (mapa de contexto)
- **Matrículas → Aulas:** Aulas precisa saber se o aluno está ativo, se tem matrícula vigente e se o plano dela inclui aulas coletivas. Porta `AlunosDasAulas`, implementada pela camada anticorrupção `MatriculasDasAulasAcl`. O plano dá direito quando tem o campo `permiteAulasColetivas` ou quando os benefícios citam "aulas coletivas" (Completo e Premium). A mesma ACL impede excluir um aluno que tem reservas (`VinculosDeAluno`).
- **Treino → Aulas:** os instrutores são cadastrados no Treino. Porta `InstrutoresDasAulas`, implementada por `InstrutoresDasAulasAcl`: nome, situação e especialidades.

## Camadas (`br.cesarfit.aulas`)
| Camada | Conteúdo | Depende de |
|---|---|---|
| `domain` | Agregado `Aula`, entidades, `PeriodoAula`, `GradeDeAulas`, interfaces de repositório | nada (Java puro) |
| `application` | Casos de uso (`AgendarAula`, `CancelarAula`, `ReservarVaga`, `CancelarReserva`, `RegistrarPresenca`, `FecharChamada`, `SalvarModalidade`, `ExcluirModalidade`, `SalvarSala`, `ExcluirSala`, `ConsultarAulas`), comandos e portas (`AlunosDasAulas`, `InstrutoresDasAulas`, `Relogio`, `Transacao`) | domain |
| `infrastructure` | Adaptadores dos repositórios sobre a tabela `registro`, ACLs, relógio e transação Spring | application, domain |
| `web` | `AulasController` (`/api/aulas/...`): traduz o formulário em comandos | application |
| `config` | `AulasConfig`: monta os casos de uso | todas |

## Decisões
- **Persistência:** os adaptadores gravam na tabela genérica `registro` (tipos `modalidade`, `sala`, `aula` e `reserva`), no mesmo formato que já existia. Aulas antigas continuam aparecendo; as que não têm data e horário não aceitam reservas até serem editadas.
- **Relógio como porta:** as regras dependem da hora atual (aula no futuro, reservas encerradas, prazo de 30 minutos). O relógio entra pela porta `Relogio`; nos cenários Cucumber ele é substituído por um relógio fixo.
- **Concorrência:** a transação de Aulas é sincronizada, para que duas reservas ao mesmo tempo não ocupem a mesma última vaga.
- **Situação calculada:** Lotada, Em andamento e Encerrada não são gravadas; `ConsultarAulas` calcula pela hora atual e a tela só exibe.
