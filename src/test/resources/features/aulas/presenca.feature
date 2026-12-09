# language: pt
Funcionalidade: Check-in e controle de faltas
  Como recepção da academia
  Quero registrar a presença nas aulas e fechar a chamada
  Para que quem reserva e não aparece pare de prender vagas de outros alunos

  Contexto:
    Dado que agora é "10/11/2026 09:00"
    E a modalidade "Funcional"
    E a sala "Sala 1" com capacidade para 20 pessoas
    E o instrutor "Carlos Lima" com as especialidades "Funcional"
    E o plano "Completo" com aulas coletivas
    E o aluno "Mariana" matriculado no plano "Completo"
    E o aluno "Rafael" matriculado no plano "Completo"
    E o aluno "Júlia" matriculado no plano "Completo"
    E que a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 2 vagas já está agendada

  Cenário: Check-in de quem tem vaga confirmada
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que agora é "12/11/2026 18:50"
    Quando "Mariana" faz check-in
    Então a reserva de "Mariana" fica "PRESENTE"

  Cenário: Check-in só abre 15 minutos antes do início
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que agora é "12/11/2026 18:30"
    Quando "Mariana" faz check-in
    Então a operação é recusada com a mensagem "O check-in só abre 15 minutos antes do início da aula"

  Cenário: Quem está na fila de espera não faz check-in
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    E que "Júlia" reservou a aula "Funcional da noite"
    E que agora é "12/11/2026 19:00"
    Quando "Júlia" faz check-in
    Então a operação é recusada com a mensagem "Quem está na fila de espera não tem vaga para registrar presença"

  Cenário: Fechar a chamada dá falta para quem tinha vaga e não fez check-in
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    E que "Júlia" reservou a aula "Funcional da noite"
    E que agora é "12/11/2026 19:05"
    E que "Mariana" fez check-in
    Quando o gestor fecha a chamada da aula "Funcional da noite"
    Então a aula "Funcional da noite" fica realizada
    E a reserva de "Mariana" fica "PRESENTE"
    E a reserva de "Rafael" fica "FALTA"
    E a reserva de "Júlia" fica "CANCELADA"

  Cenário: A chamada só fecha depois que a aula começa
    Dado que agora é "12/11/2026 18:55"
    Quando o gestor fecha a chamada da aula "Funcional da noite"
    Então a operação é recusada com a mensagem "A chamada só pode ser fechada depois que a aula começa"

  Cenário: Quem já fez check-in não cancela a reserva
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que agora é "12/11/2026 18:50"
    E que "Mariana" fez check-in
    Quando "Mariana" cancela a reserva
    Então a operação é recusada com a mensagem "A presença já foi registrada; a reserva não pode ser cancelada"

  Cenário: Três faltas em 30 dias bloqueiam as reservas por 7 dias
    Dado que "Rafael" ficou com falta numa aula em "02/11/2026"
    E que "Rafael" ficou com falta numa aula em "05/11/2026"
    E que "Rafael" ficou com falta numa aula em "09/11/2026"
    Quando "Rafael" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "Rafael está com as reservas bloqueadas por 3 faltas nos últimos 30 dias. Pode voltar a reservar em 16/11/2026"

  Cenário: Duas faltas ainda não bloqueiam
    Dado que "Rafael" ficou com falta numa aula em "05/11/2026"
    E que "Rafael" ficou com falta numa aula em "09/11/2026"
    Quando "Rafael" reserva a aula "Funcional da noite"
    Então a reserva de "Rafael" fica "CONFIRMADA"

  Cenário: O bloqueio acaba depois de 7 dias
    Dado que a aula "Funcional de sábado" de "Funcional" na "Sala 1" com "Carlos Lima" em "21/11/2026" das "09:00" às "10:00" com 10 vagas já está agendada
    E que "Rafael" ficou com falta numa aula em "02/11/2026"
    E que "Rafael" ficou com falta numa aula em "05/11/2026"
    E que "Rafael" ficou com falta numa aula em "09/11/2026"
    E que agora é "16/11/2026 08:00"
    Quando "Rafael" reserva a aula "Funcional de sábado"
    Então a reserva de "Rafael" fica "CONFIRMADA"
