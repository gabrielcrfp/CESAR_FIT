# language: pt
Funcionalidade: Avaliação e feedback
  Para orientar o aluno
  Como avaliador
  Quero registrar avaliações e feedbacks

  Cenário: Registrar avaliação válida
    Dado que o aluno "Ana" está cadastrado
    Quando eu registro uma avaliação de "Peso" com valor 80 kg
    Então a avaliação fica salva para "Ana"

  Cenário: Rejeitar avaliação com valor negativo
    Dado que o aluno "Ana" está cadastrado
    Quando eu registro uma avaliação de "Peso" com valor -1 kg
    Então vejo a mensagem "Dados inválidos"

  Cenário: Registrar feedback vinculado à avaliação
    Dado que existe uma avaliação de "Peso" para "Ana"
    Quando eu registro o feedback "Manter a dieta e aumentar o cardio"
    Então o feedback aparece na avaliação de "Peso"

  Cenário: Rejeitar feedback vazio
    Dado que existe uma avaliação de "Peso" para "Ana"
    Quando eu registro um feedback em branco
    Então vejo a mensagem "Texto do feedback é obrigatório"

  Cenário: Bloquear alteração de avaliação já usada em meta
    Dado que existe a meta de "Peso" com valor inicial 80 e alvo 70
    Quando eu altero o valor da avaliação inicial para 90 kg
    Então vejo a mensagem "Avaliação vinculada a meta não pode ser alterada"
