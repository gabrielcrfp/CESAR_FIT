# Mapa de histórias — Aulas

O módulo tem **4 funcionalidades**: Modalidades (baixa), Salas (baixa), Agendamento de aulas (média) e Reservas, check-in e faltas (alta). Cada seção abaixo é uma funcionalidade. A coluna **Versão** separa o que já está entregue do que fica para depois.

Espinha dorsal: **Preparar a grade → Agendar → Reservar → Fazer a aula**

## 1. Modalidades (baixa)

| Atividade | História | Versão |
|---|---|---|
| **Preparar a grade** | Como gestor, quero cadastrar modalidades com nome único e duração, para sugerir o término ao agendar. | Entregue |
| | Como gestor, quero ser impedido de excluir uma modalidade que tem aulas. | Entregue |

## 2. Salas (baixa)

| Atividade | História | Versão |
|---|---|---|
| **Preparar a grade** | Como gestor, quero cadastrar salas com nome único e capacidade de 1 a 200. | Entregue |
| | Como gestor, quero ser impedido de reduzir a capacidade abaixo das vagas de aulas já agendadas ou de excluir uma sala com aulas. | Entregue |

## 3. Agendamento de aulas (média)

| Atividade | História | Versão |
|---|---|---|
| **Agendar** | Como gestor, quero agendar uma aula com instrutor ativo que atende a modalidade, em data futura, com duração de 15 minutos a 4 horas. | Entregue |
| | Como gestor, quero ser impedido de colocar o mesmo instrutor ou a mesma sala em duas aulas ao mesmo tempo. | Entregue |
| | Como gestor, quero definir as vagas sem passar da capacidade da sala nem ficar abaixo das reservas confirmadas. | Entregue |
| | Como gestor, quero editar a aula e, ao aumentar as vagas, chamar quem está na fila. | Entregue |
| | Como gestor, quero cancelar a aula e cancelar junto as reservas. | Entregue |

## 4. Reservas, check-in e faltas (alta)

| Atividade | História | Versão |
|---|---|---|
| **Reservar** | Como aluno, quero reservar uma vaga e, se a aula estiver lotada, entrar na fila de espera. | Entregue |
| | Como aluno, quero ser promovido automaticamente quando alguém cancelar uma vaga confirmada. | Entregue |
| | Como gestor, quero que só reservem alunos ativos, com matrícula vigente e plano com aulas coletivas, sem duas aulas no mesmo horário. | Entregue |
| | Como aluno, quero cancelar minha vaga até 30 minutos antes ou sair da fila até o início. | Entregue |
| **Fazer a aula** | Como professor, quero fazer o check-in a partir de 15 minutos antes do início. | Entregue |
| | Como professor, quero fechar a chamada depois do início: quem tinha vaga e não veio fica com falta. | Entregue |
| | Como gestor, quero que 3 faltas em 30 dias bloqueiem novas reservas por 7 dias. | Entregue |
| | Como aluno, quero reservar aulas pela Minha área. | Depois |

Cenários BDD: [`agendamento.feature`](../../../src/test/resources/features/aulas/agendamento.feature), [`reservas.feature`](../../../src/test/resources/features/aulas/reservas.feature) e [`presenca.feature`](../../../src/test/resources/features/aulas/presenca.feature).
