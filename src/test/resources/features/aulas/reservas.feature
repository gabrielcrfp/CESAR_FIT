# language: pt
Funcionalidade: Reservar vagas em aulas coletivas
  Como recepção da academia
  Quero reservar vagas para os alunos e controlar a fila de espera
  Para que só quem tem direito ocupe as vagas e ninguém fique com duas aulas ao mesmo tempo

  Contexto:
    Dado que agora é "10/11/2026 09:00"
    E a modalidade "Funcional"
    E a sala "Sala 1" com capacidade para 20 pessoas
    E a sala "Sala 2" com capacidade para 10 pessoas
    E o instrutor "Carlos Lima" com as especialidades "Funcional"
    E o instrutor "Ana Paula" com as especialidades "Funcional"
    E o plano "Essencial" sem aulas coletivas
    E o plano "Completo" com aulas coletivas
    E o aluno "Mariana" matriculado no plano "Completo"
    E o aluno "Rafael" matriculado no plano "Completo"
    E o aluno "Júlia" matriculado no plano "Completo"
    E que a aula "Funcional da noite" de "Funcional" na "Sala 1" com "Carlos Lima" em "12/11/2026" das "19:00" às "20:00" com 2 vagas já está agendada

  Cenário: Reserva com vaga é confirmada
    Quando "Mariana" reserva a aula "Funcional da noite"
    Então a reserva de "Mariana" fica "CONFIRMADA"
    E a aula "Funcional da noite" tem 1 vaga livre

  Cenário: Aula lotada coloca o aluno na fila de espera
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    Quando "Júlia" reserva a aula "Funcional da noite"
    Então a reserva de "Júlia" fica "FILA"
    E "Júlia" está na posição 1 da fila

  Cenário: Cancelar uma vaga confirmada promove o primeiro da fila
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    E que "Júlia" reservou a aula "Funcional da noite"
    Quando "Mariana" cancela a reserva
    Então a reserva de "Mariana" fica "CANCELADA"
    E a reserva de "Júlia" fica "CONFIRMADA"

  Cenário: Aluno não reserva duas vezes a mesma aula
    Dado que "Mariana" reservou a aula "Funcional da noite"
    Quando "Mariana" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "Mariana já tem vaga confirmada nesta aula"

  Cenário: Plano sem aulas coletivas não reserva
    Dado o aluno "Pedro" matriculado no plano "Essencial"
    Quando "Pedro" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "O plano Essencial de Pedro não inclui aulas coletivas"

  Cenário: Aluno sem matrícula não reserva
    Dado o aluno "Lucas" sem matrícula
    Quando "Lucas" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "Lucas não tem matrícula vigente"

  Cenário: Matrícula vencida não reserva
    Dado o aluno "Bruna" com matrícula do plano "Completo" vencida em "01/11/2026"
    Quando "Bruna" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "Bruna não tem matrícula vigente"

  Cenário: Aluno inativo não reserva
    Dado o aluno "Caio" inativo e matriculado no plano "Completo"
    Quando "Caio" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "Caio está inativo e não pode reservar aulas"

  Cenário: Aluno não fica com duas aulas ao mesmo tempo
    Dado que a aula "Funcional extra" de "Funcional" na "Sala 2" com "Ana Paula" em "12/11/2026" das "19:30" às "20:30" com 5 vagas já está agendada
    E que "Mariana" reservou a aula "Funcional extra"
    Quando "Mariana" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "Mariana já tem reserva em outra aula nesse horário: Funcional extra (12/11/2026, 19:30–20:30)"

  Cenário: Reservas encerram quando a aula começa
    Dado que agora é "12/11/2026 19:05"
    Quando "Mariana" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "As reservas desta aula estão encerradas: ela já começou"

  Cenário: Vaga confirmada só pode ser cancelada até 30 minutos antes
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que agora é "12/11/2026 18:45"
    Quando "Mariana" cancela a reserva
    Então a operação é recusada com a mensagem "A vaga confirmada só pode ser cancelada até 30 minutos antes do início da aula"

  Cenário: Quem está na fila pode sair até o início da aula
    Dado que "Mariana" reservou a aula "Funcional da noite"
    E que "Rafael" reservou a aula "Funcional da noite"
    E que "Júlia" reservou a aula "Funcional da noite"
    E que agora é "12/11/2026 18:50"
    Quando "Júlia" cancela a reserva
    Então a reserva de "Júlia" fica "CANCELADA"

  Cenário: Instrutor inativado encerra as reservas da aula
    Dado que o instrutor "Carlos Lima" foi inativado
    Quando "Mariana" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "O instrutor desta aula está inativo; as reservas estão encerradas"

  Cenário: Aula cancelada não aceita reservas
    Dado que o gestor cancelou a aula "Funcional da noite"
    Quando "Mariana" reserva a aula "Funcional da noite"
    Então a operação é recusada com a mensagem "Esta aula foi cancelada"
