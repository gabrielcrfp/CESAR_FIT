# language: pt
Funcionalidade: Agendar aulas coletivas
  Como gestor da academia
  Quero montar a grade de aulas com modalidade, sala, instrutor, horário e vagas
  Para que as turmas não tenham choques de horário e respeitem o espaço disponível

  Contexto:
    Dado que agora é "10/11/2026 09:00"
    E a modalidade "Funcional"
    E a modalidade "Pilates"
    E a sala "Sala 1" com capacidade para 20 pessoas
    E a sala "Sala 2" com capacidade para 10 pessoas
    E o instrutor "Carlos Lima" com as especialidades "Funcional, Pilates"
    E o instrutor "Ana Paula" com as especialidades "Pilates"
    E o plano "Completo" com aulas coletivas
    E o aluno "Mariana" matriculado no plano "Completo"
    E o aluno "Rafael" matriculado no plano "Completo"

  Cenário: Agendar uma aula com instrutor que atende a modalidade
    Quando o gestor agenda a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 12 vagas
    Então a aula "Funcional da noite" fica aberta com 12 vagas livres

  Cenário: Instrutor não dá duas aulas ao mesmo tempo
    Dado que a aula "Pilates" de "Pilates" na "Sala 2" com "Carlos Lima" em "12/11/2026" das "19:30" às "20:30" com 8 vagas já está agendada
    Quando o gestor agenda a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 12 vagas
    Então a operação é recusada com a mensagem "O instrutor já tem outra aula nesse horário: Pilates (12/11/2026, 19:30–20:30)"

  Cenário: Sala não recebe duas aulas ao mesmo tempo
    Dado que a aula "Pilates" de "Pilates" na "Sala 1" com "Ana Paula" em "12/11/2026" das "19:30" às "20:30" com 8 vagas já está agendada
    Quando o gestor agenda a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 12 vagas
    Então a operação é recusada com a mensagem "A sala já está ocupada nesse horário: Pilates (12/11/2026, 19:30–20:30)"

  Cenário: Aulas em sequência são permitidas
    Dado que a aula "Pilates" de "Pilates" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "18:00" às "19:00" com 8 vagas já está agendada
    Quando o gestor agenda a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 12 vagas
    Então a aula "Funcional da noite" fica aberta com 12 vagas livres

  Cenário: Instrutor só dá aula de modalidade que atende
    Quando o gestor agenda a aula "Funcional com Ana" de "Funcional" na "Sala 1" com "Ana Paula" em "12/11/2026" das "19:00" às "20:00" com 12 vagas
    Então a operação é recusada com a mensagem "O instrutor Ana Paula não atende a modalidade Funcional. Cadastre a modalidade nas especialidades dele"

  Cenário: Especialidade reconhecida sem diferenciar maiúsculas e acentos
    Dado o instrutor "Bia Souza" com as especialidades "pilátes"
    Quando o gestor agenda a aula "Pilates da Bia" de "Pilates" na "Sala 2" com "Bia Souza" em "12/11/2026" das "07:00" às "08:00" com 10 vagas
    Então a aula "Pilates da Bia" fica aberta com 10 vagas livres

  Cenário: Instrutor inativo não recebe aulas
    Dado que o instrutor "Carlos Lima" foi inativado
    Quando o gestor agenda a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 12 vagas
    Então a operação é recusada com a mensagem "O instrutor Carlos Lima está inativo e não pode dar aulas"

  Cenário: Capacidade não passa do limite da sala
    Quando o gestor agenda a aula "Pilates lotado" de "Pilates" na "Sala 2" com "Ana Paula" em "12/11/2026" das "19:00" às "20:00" com 15 vagas
    Então a operação é recusada com a mensagem "A capacidade não pode passar do limite da sala (10 pessoas)"

  Cenário: Aula precisa ser agendada para o futuro
    Quando o gestor agenda a aula "Funcional de ontem" de "Funcional" na "Sala 1" com "Carlos Lima" em "09/11/2026" das "19:00" às "20:00" com 12 vagas
    Então a operação é recusada com a mensagem "A aula precisa ser agendada para uma data e horário futuros"

  Esquema do Cenário: Horário da aula precisa ser válido
    Quando o gestor agenda a aula "Funcional" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "<inicio>" às "<fim>" com 12 vagas
    Então a operação é recusada com a mensagem "<mensagem>"

    Exemplos:
      | inicio | fim   | mensagem                                     |
      | 20:00  | 19:00 | O término da aula deve ser depois do início  |
      | 19:00  | 19:10 | A aula deve durar entre 15 minutos e 4 horas |

  Cenário: Cancelar a aula cancela as reservas
    Dado que a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 1 vagas já está agendada
    E que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    Quando o gestor cancela a aula "Funcional da noite"
    Então a aula "Funcional da noite" fica cancelada
    E a reserva de "Mariana" fica "CANCELADA"
    E a reserva de "Rafael" fica "CANCELADA"

  Cenário: Capacidade não fica abaixo das vagas já confirmadas
    Dado que a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 2 vagas já está agendada
    E que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    Quando o gestor altera a capacidade da aula "Funcional da noite" para 1
    Então a operação é recusada com a mensagem "A capacidade não pode ficar abaixo das 2 vagas já confirmadas"

  Cenário: Aumentar a capacidade chama quem está na fila
    Dado que a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 1 vagas já está agendada
    E que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    Quando o gestor altera a capacidade da aula "Funcional da noite" para 2
    Então a reserva de "Rafael" fica "CONFIRMADA"

  Cenário: Sala com aulas agendadas não pode ser excluída
    Dado que a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 12 vagas já está agendada
    Quando o gestor exclui a sala "Sala 1"
    Então a operação é recusada com a mensagem "A sala Sala 1 já tem aulas agendadas e não pode ser excluída"
