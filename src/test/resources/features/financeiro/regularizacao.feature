# language: pt
Funcionalidade: Regularização de mensalidades em atraso
  Para recuperar o que a academia tem a receber
  Como atendente do financeiro
  Quero identificar mensalidades vencidas, calcular multa e juros e receber pagamentos parciais ou integrais

  Contexto:
    Dado que o aluno "Bruno" está matriculado no plano "Mensal" de R$ 100,00

  Cenário: Mensalidade no prazo não tem multa nem juros
    Dado que foi gerada a mensalidade com vencimento daqui a 5 dias
    Então o saldo devedor da mensalidade deve ser "R$ 100,00"
    E a situação da mensalidade deve ser "EM_ABERTO"

  Cenário: Mensalidade vencida é identificada e cobra multa de 2% e juros de 1% ao mês
    Dado que foi gerada a mensalidade com vencimento há 10 dias
    Então a mensalidade deve aparecer na lista de vencidas
    E a multa deve ser "R$ 2,00"
    E os juros devem ser "R$ 0,33"
    E o saldo devedor da mensalidade deve ser "R$ 102,33"
    E a situação do aluno deve ser "INADIMPLENTE"

  Cenário: Pagamento parcial abate primeiro os encargos e atualiza o saldo
    Dado que foi gerada a mensalidade com vencimento há 10 dias
    Quando eu registro um pagamento de "50,00"
    Então a situação da mensalidade deve ser "PARCIAL"
    E o último pagamento deve abater "R$ 2,33" de encargos e "R$ 47,67" do principal
    E o saldo devedor da mensalidade deve ser "R$ 52,33"

  Cenário: Quitar o saldo regulariza a situação do aluno
    Dado que foi gerada a mensalidade com vencimento há 10 dias
    E eu registro um pagamento de "50,00"
    Quando eu registro um pagamento de "52,33"
    Então a situação da mensalidade deve ser "QUITADA"
    E a mensalidade não deve mais aparecer na lista de vencidas
    E a situação do aluno deve ser "EM_DIA"

  Cenário: Não é possível pagar mais que o saldo devedor
    Dado que foi gerada a mensalidade com vencimento há 10 dias
    Quando eu tento registrar um pagamento de "200,00"
    Então devo ver o erro "O valor pago (R$ 200,00) é maior que o saldo devedor de R$ 102,33"

  Cenário: Mensalidade quitada não aceita novos pagamentos
    Dado que foi gerada a mensalidade com vencimento daqui a 5 dias
    E eu registro um pagamento de "100,00"
    Quando eu tento registrar um pagamento de "10,00"
    Então devo ver o erro "Esta mensalidade já está quitada"

  Cenário: Pagamento com data futura é recusado
    Dado que foi gerada a mensalidade com vencimento há 10 dias
    Quando eu tento registrar um pagamento de "50,00" com data daqui a 1 dia
    Então devo ver o erro "A data do pagamento não pode estar no futuro"

  Cenário: Uma única mensalidade por matrícula e competência
    Dado que foi gerada a mensalidade com vencimento há 10 dias
    Quando eu tento gerar outra mensalidade para a mesma competência
    Então devo ver um erro contendo "já tem mensalidade para"

  Cenário: Matrícula cancelada não gera mensalidade
    Dado que a matrícula do aluno foi cancelada
    Quando eu tento gerar a mensalidade com vencimento hoje
    Então devo ver o erro "Matrícula cancelada não gera mensalidade"
