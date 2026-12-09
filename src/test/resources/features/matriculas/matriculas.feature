# language: pt
Funcionalidade: Planos, alunos, matrículas e convidados

  Contexto:
    Dado um plano "Completo" de R$ 150 com duração de 30 dias
    E um plano "Premium" de R$ 250 com duração de 30 dias que permite convidados

  Cenário: Cadastrar aluno com CPF válido
    Quando cadastro o aluno "Ana" com o CPF "529.982.247-25"
    Então o aluno "Ana" fica cadastrado com o CPF "52998224725"

  Cenário: CPF inválido é recusado
    Quando cadastro o aluno "Ana" com o CPF "123.456.789-00"
    Então a operação é recusada com a mensagem "CPF inválido"

  Cenário: CPF não pode se repetir
    Dado o aluno "Ana" cadastrado com o CPF "529.982.247-25"
    Quando cadastro o aluno "Bruno" com o CPF "52998224725"
    Então a operação é recusada com a mensagem "CPF já cadastrado"

  Cenário: Plano precisa de duração de pelo menos 1 dia
    Quando cadastro um plano "Relâmpago" de R$ 50 com duração de 0 dias
    Então a operação é recusada com a mensagem "Informe uma duração de pelo menos 1 dia"

  Cenário: Matrícula vale pela duração do plano
    Dado o aluno "Ana" cadastrado
    Quando matriculo "Ana" no plano "Completo"
    Então a matrícula de "Ana" fica ativa até daqui a 30 dias

  Cenário: Renovar emenda a nova vigência no fim da atual
    Dado o aluno "Ana" cadastrado
    E "Ana" matriculada no plano "Completo"
    Quando matriculo "Ana" no plano "Completo"
    Então a matrícula de "Ana" fica ativa até daqui a 60 dias
    E a matrícula anterior de "Ana" fica "RENOVADA"

  Cenário: Aluno inativo não é matriculado
    Dado o aluno inativo "Ana" cadastrado
    Quando matriculo "Ana" no plano "Completo"
    Então a operação é recusada com a mensagem "Aluno inativo"

  Cenário: Cancelar uma matrícula vigente
    Dado o aluno "Ana" cadastrado
    E "Ana" matriculada no plano "Completo"
    Quando cancelo a matrícula de "Ana"
    Então a matrícula de "Ana" fica "CANCELADA"

  Cenário: Matrícula cancelada não é cancelada de novo
    Dado o aluno "Ana" cadastrado
    E "Ana" matriculada no plano "Completo"
    E a matrícula de "Ana" cancelada
    Quando cancelo a matrícula de "Ana"
    Então a operação é recusada com a mensagem "Somente matrículas vigentes podem ser canceladas"

  Cenário: Aluno do plano Premium inclui convidados
    Dado o aluno "Ana" cadastrado
    E "Ana" matriculada no plano "Premium"
    Quando incluo o convidado "Bia" para "Ana"
    Então "Ana" tem 1 convidado

  Cenário: Plano sem o benefício não inclui convidados
    Dado o aluno "Ana" cadastrado
    E "Ana" matriculada no plano "Completo"
    Quando incluo o convidado "Bia" para "Ana"
    Então a operação é recusada com a mensagem "É necessário ter uma matrícula Premium vigente para incluir ou editar convidados"

  Cenário: Convidados têm até 5 visitas por mês
    Dado o aluno "Ana" cadastrado
    E "Ana" matriculada no plano "Premium"
    E o convidado "Bia" incluído para "Ana"
    Quando registro 6 visitas do convidado "Bia" de "Ana"
    Então "Ana" tem 5 visitas no mês
    E a operação é recusada com a mensagem "O aluno já usou as cinco visitas deste mês"
