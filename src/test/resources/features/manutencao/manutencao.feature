# language: pt
Funcionalidade: Manutenção de equipamentos
  Como gestor da academia
  Quero registrar defeitos e controlar ordens de manutenção
  Para que nenhum aluno use um equipamento quebrado

  Cenário: Cadastro de equipamento com patrimônio único
    Dado o equipamento "Esteira 1" com patrimônio "PAT-001"
    Quando eu cadastro o equipamento "Esteira 2" com patrimônio "PAT-001"
    Então vejo o erro "Patrimônio já cadastrado"

  Cenário: Defeito exige equipamento existente
    Quando eu registro um defeito "Barulho" de gravidade "ALTA" no equipamento 9999
    Então vejo o erro "Equipamento não encontrado"

  Cenário: Ciclo completo da ordem de manutenção
    Dado o equipamento "Esteira 1" com patrimônio "PAT-001"
    E um defeito "Correia rasgada" de gravidade "ALTA" nesse equipamento
    Quando eu abro uma ordem para "João"
    Então a ordem tem prioridade "ALTA" e estado "ABERTA"
    E o equipamento fica "BLOQUEADO"
    Quando eu inicio a ordem
    E registro a intervenção "Troca da correia"
    E concluo a ordem
    Então a ordem tem prioridade "ALTA" e estado "CONCLUIDA"
    E o equipamento fica "DISPONIVEL"
    E o defeito fica "RESOLVIDO"

  Cenário: Não é possível concluir sem iniciar
    Dado o equipamento "Bike" com patrimônio "PAT-002"
    E um defeito "Pedal solto" de gravidade "BAIXA" nesse equipamento
    Quando eu abro uma ordem para "Ana"
    E tento concluir a ordem
    Então vejo o erro "Inicie a ordem antes de concluir"
