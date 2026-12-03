# language: pt
Funcionalidade: Registro de despesas da academia
  Para saber quanto a academia gasta e o resultado do mês
  Como gestor da academia
  Quero registrar despesas por categoria com regras de valor, data e competência

  Cenário: Registrar despesa e ver no resumo do mês
    Quando eu registro a despesa "Conta de luz" de "450,00" na categoria "ENERGIA" com data de hoje
    Então o total de despesas do mês deve ser "R$ 450,00"

  Cenário: Despesa com valor zero é recusada
    Quando eu tento registrar a despesa "Conta de luz" de "0,00" na categoria "ENERGIA" com data de hoje
    Então devo ver o erro "O valor da despesa deve ser maior que zero"

  Cenário: Despesa com data futura é recusada
    Quando eu tento registrar a despesa "Aluguel" de "2500,00" na categoria "ALUGUEL" com data daqui a 3 dias
    Então devo ver o erro "A data da despesa não pode estar no futuro"

  Cenário: Manutenção exige fornecedor
    Quando eu tento registrar a despesa "Troca do cabo da polia" de "180,00" na categoria "MANUTENCAO" com data de hoje
    Então devo ver o erro "Despesa de manutenção exige o fornecedor que prestou o serviço"

  Cenário: Lançamento duplicado é recusado
    Dado que eu registro a despesa "Conta de água" de "120,00" na categoria "AGUA" com data de hoje
    Quando eu tento registrar a despesa "conta de água" de "120,00" na categoria "AGUA" com data de hoje
    Então devo ver o erro "Já existe uma despesa com a mesma descrição, valor e data (lançamento duplicado)"

  Cenário: Despesa do mês anterior fica com a competência fechada
    Dado que eu registro a despesa "Internet" de "99,90" na categoria "OUTROS" com data no mês passado
    Quando eu tento excluir a despesa
    Então devo ver um erro contendo "está fechada"

  Cenário: Resultado do mês é o recebido menos as despesas
    Dado que o aluno "Hugo" está matriculado no plano "Mensal" de R$ 100,00
    E que foi gerada a mensalidade com vencimento daqui a 5 dias
    E eu registro um pagamento de "100,00"
    E que eu registro a despesa "Material de limpeza" de "30,00" na categoria "OUTROS" com data de hoje
    Então o resultado do mês deve ser "R$ 70,00"

  Cenário: Despesa de valor fixo que se repete é lançada sozinha no mês seguinte
    Dado que eu registro a despesa "Aluguel do galpão" de "3.500,00" na categoria "ALUGUEL" no dia 1 do mês passado, repetindo todo mês
    Quando a rotina de despesas que se repetem roda
    Então o mês atual deve ter 1 despesa
    E o total de despesas do mês deve ser "R$ 3.500,00"
    E a despesa lançada neste mês deve ser a "Todo mês"

  Cenário: Rodar a rotina de novo não lança em dobro
    Dado que eu registro a despesa "Aluguel do galpão" de "3.500,00" na categoria "ALUGUEL" no dia 1 do mês passado, repetindo todo mês
    E a rotina de despesas que se repetem roda
    Quando a rotina de despesas que se repetem roda
    Então o mês atual deve ter 1 despesa

  Cenário: Despesa de valor variável espera o valor da conta
    Dado que eu registro a despesa "Conta de luz" de "820,50" na categoria "ENERGIA" no dia 1 do mês passado, repetindo todo mês com valor variável
    Quando a rotina de despesas que se repetem roda
    Então o mês atual deve ter 0 despesas
    E a despesa "Conta de luz" deve estar a lançar neste mês
    Quando eu lanço "Conta de luz" com o valor "910,30"
    Então o mês atual deve ter 1 despesa
    E o total de despesas do mês deve ser "R$ 910,30"

  Cenário: Parcelas mostram o número e terminam no prazo
    Dado que eu registro a despesa "Esteira nova" de "500,00" na categoria "OUTROS" no dia 1 do mês passado, repetindo por 2 meses
    Quando a rotina de despesas que se repetem roda
    Então a despesa lançada neste mês deve ser a "Parcela 2 de 2"

  Cenário: Repetir por menos de 2 meses é recusado
    Quando eu tento registrar a despesa "Esteira nova" de "500,00" na categoria "OUTROS" hoje, repetindo por 1 meses
    Então devo ver o erro "Informe de 2 a 60 meses para repetir a despesa"

  Cenário: Repetição encerrada não é mais lançada
    Dado que eu registro a despesa "Internet" de "150,00" na categoria "OUTROS" no dia 1 do mês passado, repetindo todo mês
    E eu encerro a repetição de "Internet"
    Quando a rotina de despesas que se repetem roda
    Então o mês atual deve ter 0 despesas
