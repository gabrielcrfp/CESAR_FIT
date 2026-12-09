# language: pt
Funcionalidade: Ficha de treino — pedido de ficha pelo aluno
  Como aluno
  Quero montar meu treino escolhendo os exercícios
  Para que o professor aprove e transforme em ficha

  Contexto:
    Dado o aluno ativo "João"
    E o instrutor "Carla" com CREF "123456-G/PE"
    E o instrutor "Bruno" com CREF "654321-G/PE"
    E o exercício "Supino reto" do grupo "Peitoral"
    E o exercício "Agachamento" do grupo "Quadríceps"

  Cenário: O aluno envia o pedido para o professor
    Quando "João" pede um treino a "Carla" com "Supino reto" no treino "A" e "Agachamento" no treino "B"
    Então o pedido de "João" fica "PENDENTE"

  Cenário: O professor aprova e o pedido vira a ficha vigente
    Dado que "João" já pediu um treino a "Carla" com "Supino reto" no treino "A"
    Quando "Carla" aprova o pedido de "João" com o título "Meu treino"
    Então "João" tem a ficha "Meu treino" vigente
    E o pedido de "João" fica "APROVADA"

  Cenário: O professor recusa explicando o motivo
    Dado que "João" já pediu um treino a "Carla" com "Supino reto" no treino "A"
    Quando "Carla" recusa o pedido de "João" dizendo "Inclua um exercício de pernas"
    Então o pedido de "João" fica "RECUSADA"
    E a resposta ao pedido de "João" é "Inclua um exercício de pernas"

  Cenário: A recusa precisa de motivo
    Dado que "João" já pediu um treino a "Carla" com "Supino reto" no treino "A"
    Quando "Carla" recusa o pedido de "João" dizendo ""
    Então vejo o erro contendo "motivo da recusa"

  Cenário: Outro professor não responde pelo professor escolhido
    Dado que "João" já pediu um treino a "Carla" com "Supino reto" no treino "A"
    Quando "Bruno" recusa o pedido de "João" dizendo "Não"
    Então vejo o erro contendo "outro professor"

  Cenário: Só um pedido pendente por vez
    Dado que "João" já pediu um treino a "Carla" com "Supino reto" no treino "A"
    Quando "João" pede um treino a "Carla" com "Agachamento" no treino "A"
    Então vejo o erro contendo "já tem um pedido aguardando"

  Cenário: O aluno cancela e pode pedir de novo
    Dado que "João" já pediu um treino a "Carla" com "Supino reto" no treino "A"
    Quando "João" cancela o pedido
    E "João" pede um treino a "Bruno" com "Agachamento" no treino "A"
    Então o pedido de "João" fica "PENDENTE"

  Cenário: Pedido já respondido não é aprovado de novo
    Dado que "João" já pediu um treino a "Carla" com "Supino reto" no treino "A"
    E "Carla" recusa o pedido de "João" dizendo "Fale comigo na academia"
    Quando "Carla" aprova o pedido de "João" com o título "Meu treino"
    Então vejo o erro contendo "já foi respondido"

  Cenário: Professor inativo não recebe pedidos
    Dado a instrutora "Carla" fica inativa
    Quando "João" pede um treino a "Carla" com "Supino reto" no treino "A"
    Então vejo o erro contendo "não está recebendo pedidos"

  Cenário: Aluno inativo não envia pedido
    Dado o aluno inativo "Ana"
    Quando "Ana" pede um treino a "Carla" com "Supino reto" no treino "A"
    Então vejo o erro contendo "matrícula está inativa"
