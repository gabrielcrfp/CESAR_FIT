# DDD — Contexto de Aulas coletivas

## Linguagem ubíqua
| Termo | Significado |
|---|---|
| **Modalidade** | Tipo de aula oferecida (Yoga, Spinning, Funcional...), com duração sugerida |
| **Sala** | Espaço onde a aula acontece; a capacidade dela limita as vagas da aula |
| **Aula** | Turma agendada: modalidade, sala, instrutor, data, início, término e vagas |
| **Choque de horário** | Duas aulas no mesmo dia cujos horários se sobrepõem (aulas em sequência não se chocam) |
| **Reserva** | A vaga (ou o lugar na fila) de um aluno em uma aula |
| **Confirmada / Fila / Cancelada** | Ocupa uma vaga; aguarda vaga por ordem de chegada; cancelada pelo aluno ou junto com a aula |
| **Promoção da fila** | Quando uma vaga é liberada, o primeiro da fila passa a confirmado |
| **Prazo de cancelamento** | Vaga confirmada só pode ser cancelada até 30 minutos antes do início |
| **Aberta / Lotada / Em andamento / Encerrada / Cancelada** | Situação da aula mostrada na tela, calculada pelo domínio a partir da hora atual |

## Modelo
- **Agregado `Aula`** (raiz) com as **entidades `Reserva`**. Invariantes:
  - nome, modalidade, sala, instrutor, data e horário obrigatórios; agendada para o futuro;
  - vagas inteiras, maiores que zero e no máximo a capacidade da sala;
  - aluno sem reserva ativa duplicada na mesma aula;
  - com vaga a reserva é confirmada, sem vaga vai para o fim da fila;
  - reservas encerram quando a aula começa; aula cancelada não aceita reservas;
  - vaga confirmada só é cancelada até 30 minutos antes; a vaga liberada vai para o primeiro da fila;
  - as vagas não ficam abaixo das confirmadas; aumentar as vagas chama a fila;
  - cancelar a aula cancela todas as reservas ativas; aula iniciada não é alterada nem cancelada.
- **Entidades:** `Modalidade` (nome único, duração de 15 a 240 min) e `Sala` (nome único, capacidade de 1 a 200).
- **Objeto de valor:** `PeriodoAula` (início e término, 15 min a 4 h, `sobrepoe`).
- **Serviço de domínio:** `GradeDeAulas` — regras que envolvem mais de uma aula: choque do instrutor, choque da sala, choque do aluno, e se o instrutor atende a modalidade.
- **Repositórios (portas do domínio):** `AulaRepository` (carrega e grava a aula junto com as reservas), `ModalidadeRepository`, `SalaRepository`.

## Contextos vizinhos (mapa de contexto)
- **Matrículas → Aulas:** Aulas precisa saber se o aluno está ativo, se tem matrícula vigente e se o plano dela inclui aulas coletivas. Porta `AlunosDasAulas`, implementada pela camada anticorrupção `MatriculasDasAulasAcl`. O plano dá direito quando tem o campo `permiteAulasColetivas` ou quando os benefícios citam "aulas coletivas" (Completo e Premium). A mesma ACL impede excluir um aluno que tem reservas (`VinculosDeAluno`).
- **Treino → Aulas:** os instrutores são cadastrados no Treino. Porta `InstrutoresDasAulas`, implementada por `InstrutoresDasAulasAcl`: nome, situação e especialidades.

## Camadas (`br.cesarfit.aulas`)
| Camada | Conteúdo | Depende de |
|---|---|---|
| `domain` | Agregado `Aula`, entidades, `PeriodoAula`, `GradeDeAulas`, interfaces de repositório | nada (Java puro) |
| `application` | Casos de uso (`AgendarAula`, `CancelarAula`, `ReservarVaga`, `CancelarReserva`, `SalvarModalidade`, `ExcluirModalidade`, `SalvarSala`, `ExcluirSala`, `ConsultarAulas`), comandos e portas (`AlunosDasAulas`, `InstrutoresDasAulas`, `Relogio`, `Transacao`) | domain |
| `infrastructure` | Adaptadores dos repositórios sobre a tabela `registro`, ACLs, relógio e transação Spring | application, domain |
| `web` | `AulasController` (`/api/aulas/...`): traduz o formulário em comandos | application |
| `config` | `AulasConfig`: monta os casos de uso | todas |

## Decisões
- **Persistência:** os adaptadores gravam na tabela genérica `registro` (tipos `modalidade`, `sala`, `aula` e `reserva`), no mesmo formato que já existia. Aulas antigas continuam aparecendo; as que não têm data e horário não aceitam reservas até serem editadas.
- **Relógio como porta:** as regras dependem da hora atual (aula no futuro, reservas encerradas, prazo de 30 minutos). O relógio entra pela porta `Relogio`; nos cenários Cucumber ele é substituído por um relógio fixo.
- **Concorrência:** a transação de Aulas é sincronizada, para que duas reservas ao mesmo tempo não ocupem a mesma última vaga.
- **Situação calculada:** Lotada, Em andamento e Encerrada não são gravadas; `ConsultarAulas` calcula pela hora atual e a tela só exibe.
