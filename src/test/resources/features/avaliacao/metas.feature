# language: pt
Funcionalidade: Metas de avaliação
  Para acompanhar o objetivo físico do aluno
  Como avaliador
  Quero criar metas e registrar progresso

  Contexto:
    Dado que o aluno "Ana" está cadastrado
    E existe uma avaliação inicial de "Peso" com valor 80 kg

  Cenário: Criar meta com valor alvo diferente da avaliação inicial
    Quando eu crio a meta de "Peso" com valor alvo 70 kg
    Então a meta fica com estado "ATIVA"
    E o progresso da meta é 0%

  Cenário: Rejeitar meta com valor alvo igual ao inicial
    Quando eu crio a meta de "Peso" com valor alvo 80 kg
    Então vejo a mensagem "Avaliação inicial incompatível ou igual ao alvo"

  Cenário: Progresso parcial
    Dado que existe a meta de "Peso" com valor inicial 80 e alvo 70
    Quando eu registro uma avaliação de "Peso" com valor 75 kg
    Então o progresso da meta é 50%
    E a meta fica com estado "ATIVA"

  Cenário: Meta atingida
    Dado que existe a meta de "Peso" com valor inicial 80 e alvo 70
    Quando eu registro uma avaliação de "Peso" com valor 70 kg
    Então o progresso da meta é 100%
    E a meta fica com estado "ATINGIDA"

  Cenário: Rejeitar progresso com avaliação anterior à base
    Dado que existe a meta de "Peso" com valor inicial 80 e alvo 70
    Quando eu registro um progresso usando uma avaliação anterior à avaliação inicial
    Então vejo a mensagem "Selecione avaliação posterior da mesma medida e aluno"

  Cenário: Rejeitar avaliação de medida diferente da meta
    Dado que existe a meta de "Peso" com valor inicial 80 e alvo 70
    Quando eu registro um progresso de "Gordura" com valor 18
    Então vejo a mensagem "Selecione avaliação posterior da mesma medida e aluno"
