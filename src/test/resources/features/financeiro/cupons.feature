# language: pt
Funcionalidade: Cadastro de cupons de desconto
  Para atrair e manter alunos
  Como gestor da academia
  Quero cadastrar cupons com regras de validade e uso, e aplicá-los nas mensalidades

  Cenário: Cadastrar cupom com código normalizado
    Quando eu cadastro o cupom "bemvindo10" de 10% válido por 30 dias com limite de 5 usos
    Então o cupom "BEMVINDO10" deve estar "ATIVO"

  Cenário: Código de cupom não pode se repetir
    Dado que existe o cupom "BEMVINDO10" de 10% válido por 30 dias com limite de 5 usos
    Quando eu tento cadastrar o cupom "bemvindo10" de 15% válido por 30 dias com limite de 5 usos
    Então devo ver o erro "Já existe um cupom com o código BEMVINDO10"

  Cenário: Validade no passado é recusada
    Quando eu tento cadastrar o cupom "VELHO10" de 10% válido até ontem com limite de 5 usos
    Então devo ver o erro "A validade deve ser hoje ou uma data futura"

  Cenário: Desconto acima de 50% é recusado
    Quando eu tento cadastrar o cupom "METADE60" de 60% válido por 30 dias com limite de 5 usos
    Então devo ver o erro "O desconto deve ser de 1% a 50%"

  Cenário: Cupom aplicado reduz o valor da mensalidade
    Dado que o aluno "Carla" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento daqui a 5 dias
    E que existe o cupom "BEMVINDO10" de 10% válido por 30 dias com limite de 5 usos
    Quando eu aplico o cupom "BEMVINDO10" na mensalidade
    Então o saldo devedor da mensalidade deve ser "R$ 90,00"
    E o cupom "BEMVINDO10" deve ter 1 uso

  Cenário: Cupom esgotado não pode ser usado
    Dado que existe o cupom "UNICO" de 10% válido por 30 dias com limite de 1 usos
    E que o aluno "Davi" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento daqui a 5 dias
    E eu aplico o cupom "UNICO" na mensalidade
    E que o aluno "Elis" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento daqui a 5 dias
    Quando eu tento aplicar o cupom "UNICO" na mensalidade
    Então devo ver o erro "O cupom UNICO já atingiu o limite de 1 uso(s)"

  Cenário: Cupom não vale para mensalidade vencida
    Dado que o aluno "Fabio" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento há 10 dias
    E que existe o cupom "BEMVINDO10" de 10% válido por 30 dias com limite de 5 usos
    Quando eu tento aplicar o cupom "BEMVINDO10" na mensalidade
    Então devo ver o erro "Cupom não vale para mensalidade vencida: regularize antes"

  Cenário: Cupom desativado não pode ser usado
    Dado que existe o cupom "PAUSADO" de 10% válido por 30 dias com limite de 5 usos
    E que o cupom "PAUSADO" foi desativado
    E que o aluno "Gil" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento daqui a 5 dias
    Quando eu tento aplicar o cupom "PAUSADO" na mensalidade
    Então devo ver o erro "O cupom PAUSADO está desativado"

  Cenário: Aluno com mensalidade vencida não pode usar cupom
    Dado que o aluno "Diego" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento há 40 dias
    E que foi gerada outra mensalidade no próximo mês
    E que existe o cupom "BEMVINDO10" de 10% válido por 60 dias com limite de 5 usos
    Quando eu tento aplicar o cupom "BEMVINDO10" na mensalidade
    Então devo ver o erro "Aluno com mensalidade vencida não pode usar cupom: regularize antes"
    E o cupom "BEMVINDO10" deve ter 0 uso

  Cenário: Alterar desconto e limite de um cupom ainda não usado
    Dado que existe o cupom "VERAO25" de 25% válido por 30 dias com limite de 5 usos
    Quando eu altero o cupom "VERAO25" para 20% com limite de 10 usos
    Então o cupom "VERAO25" deve ter desconto de 20% e limite de 10 usos

  Cenário: O desconto não muda depois que o cupom foi usado
    Dado que o aluno "Carla" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento daqui a 5 dias
    E que existe o cupom "BEMVINDO10" de 10% válido por 30 dias com limite de 5 usos
    E eu aplico o cupom "BEMVINDO10" na mensalidade
    Quando eu tento alterar o cupom "BEMVINDO10" para 20% com limite de 5 usos
    Então devo ver o erro "O desconto não pode mudar depois que o cupom foi usado"

  Cenário: Excluir cupom que nunca foi usado
    Dado que existe o cupom "TESTE10" de 10% válido por 30 dias com limite de 5 usos
    Quando eu excluo o cupom "TESTE10"
    Então o cupom "TESTE10" não deve mais existir

  Cenário: Cupom já usado não pode ser excluído
    Dado que o aluno "Carla" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento daqui a 5 dias
    E que existe o cupom "BEMVINDO10" de 10% válido por 30 dias com limite de 5 usos
    E eu aplico o cupom "BEMVINDO10" na mensalidade
    Quando eu tento excluir o cupom "BEMVINDO10"
    Então devo ver o erro "Cupom já usado não pode ser excluído: desative-o"
