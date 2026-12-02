# language: pt
Funcionalidade: Edição de mensalidade e troca de plano
  Para corrigir o vencimento antes da cobrança e mudar o plano cobrado do aluno
  Como atendente do financeiro
  Quero editar qualquer mensalidade da lista

  Contexto:
    Dado que o aluno "Bruno" está matriculado no plano "Mensal" de R$ 100,00
    E que existe o plano "Completo" de R$ 129,90

  Cenário: Alterar o dia de vencimento de uma mensalidade em aberto
    Dado que foi gerada a mensalidade com vencimento no último dia do mês
    Quando eu altero o vencimento da mensalidade para hoje
    Então o vencimento da mensalidade deve ser hoje
    E a situação da mensalidade deve ser "EM_ABERTO"

  Cenário: A troca de plano vale a partir da próxima fatura
    Dado que foi gerada a mensalidade com vencimento no último dia do mês
    Quando eu troco a mensalidade para o plano "Completo"
    Então o saldo devedor da mensalidade deve ser "R$ 100,00"
    Dado que foi gerada outra mensalidade no próximo mês
    Então o saldo devedor da mensalidade deve ser "R$ 129,90"

  Cenário: Mensalidade quitada também permite trocar o plano
    Dado que foi gerada a mensalidade com vencimento no último dia do mês
    E eu registro um pagamento de "100,00"
    Quando eu troco a mensalidade para o plano "Completo"
    Então a situação da mensalidade deve ser "QUITADA"
    Dado que foi gerada outra mensalidade no próximo mês
    Então o saldo devedor da mensalidade deve ser "R$ 129,90"

  Cenário: Trocar para o plano que já é cobrado é recusado
    Dado que foi gerada a mensalidade com vencimento no último dia do mês
    E eu troco a mensalidade para o plano "Completo"
    Quando eu tento trocar a mensalidade para o plano "Completo"
    Então devo ver o erro "O aluno já é cobrado no plano Completo"

  Cenário: Mensalidade com pagamento não muda de vencimento
    Dado que foi gerada a mensalidade com vencimento no último dia do mês
    E eu registro um pagamento de "50,00"
    Quando eu tento alterar o vencimento da mensalidade para hoje
    Então devo ver o erro "Mensalidade com pagamento não pode ser alterada"

  Cenário: Mensalidade vencida não muda de vencimento
    Dado que foi gerada a mensalidade com vencimento há 10 dias
    Quando eu tento alterar o vencimento da mensalidade para hoje
    Então devo ver o erro "Mensalidade vencida não pode ser alterada: regularize antes"

  Cenário: O novo vencimento fica no mesmo mês
    Dado que foi gerada a mensalidade com vencimento no último dia do mês
    Quando eu tento alterar o vencimento da mensalidade para o mês seguinte
    Então devo ver um erro contendo "dentro da competência"

  Cenário: A troca de plano fica no histórico e no plano da próxima mensalidade
    Dado que foi gerada a mensalidade com vencimento no último dia do mês
    E que existe o plano "Premium" de R$ 159,90
    Quando eu troco a mensalidade para o plano "Completo"
    E eu troco a mensalidade para o plano "Premium"
    Então o histórico do aluno deve ter 2 trocas de plano, a última para "Premium"
    E a mensalidade deve ter sido gerada no plano "Mensal"
    Dado que foi gerada outra mensalidade no próximo mês
    Então a mensalidade deve ter sido gerada no plano "Premium"
    E o saldo devedor da mensalidade deve ser "R$ 159,90"
