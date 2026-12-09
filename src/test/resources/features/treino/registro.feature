# language: pt
Funcionalidade: Ficha de treino — execução do treino pelo aluno
  Como aluno
  Quero registrar o treino que fiz e a carga que usei
  Para acompanhar minha frequência e a evolução das cargas

  Contexto:
    Dado o aluno ativo "João"
    E o instrutor "Carla" com CREF "123456-G/PE"
    E o exercício "Supino reto" do grupo "Peitoral"
    E o exercício "Agachamento" do grupo "Quadríceps"
    E que "João" tem a ficha "Hipertrofia" com "Supino reto" no treino "A" e "Agachamento" no treino "B"

  Cenário: Registrar o treino do dia com a carga usada
    Quando "João" registra o treino "A" com "Supino reto" a 40 kg
    Então "João" tem 1 treino registrado
    E a carga de "Supino reto" no último treino de "João" é 40 kg

  Cenário: O próximo treino sugerido segue a ordem da ficha
    Então o próximo treino sugerido para "João" é "A"
    Quando "João" registra o treino "A" com "Supino reto" a 40 kg
    Então o próximo treino sugerido para "João" é "B"

  Cenário: Treinos da semana
    Quando "João" registra o treino "A" com "Supino reto" a 40 kg
    E "João" registra o treino "B" com "Agachamento" a 60 kg
    Então "João" fez 2 treinos nesta semana

  Cenário: O mesmo treino não é registrado duas vezes no dia
    Dado que "João" já registrou o treino "A" com "Supino reto" a 40 kg
    Quando "João" registra o treino "A" com "Supino reto" a 42 kg
    Então vejo o erro contendo "já foi registrado hoje"

  Cenário: Exercício de outro treino é recusado
    Quando "João" registra o treino "A" com "Agachamento" a 60 kg
    Então vejo o erro contendo "não faz parte do treino A"

  Cenário: Carga fora do limite é recusada
    Quando "João" registra o treino "A" com "Supino reto" a 1500 kg
    Então vejo o erro contendo "entre 0 e 1000 kg"

  Cenário: Aluno sem ficha vigente não registra treino
    Dado o aluno ativo "Maria"
    Quando "Maria" registra o treino "A" com "Supino reto" a 40 kg
    Então vejo o erro contendo "não tem uma ficha vigente"

  Cenário: Desfazer um registro feito por engano no mesmo dia
    Dado que "João" já registrou o treino "A" com "Supino reto" a 40 kg
    Quando "João" desfaz o último treino registrado
    Então "João" tem 0 treinos registrados

  Cenário: Ficha com treinos registrados fica guardada no histórico
    Dado que "João" já registrou o treino "A" com "Supino reto" a 40 kg
    Quando renovo a ficha "Hipertrofia" com o título "Hipertrofia 2"
    E excluo a ficha "Hipertrofia"
    Então vejo o erro contendo "treinos registrados"

  Cenário: Com duas fichas vigentes, o treino vale para a ficha que tem a divisão
    Dado o exercício "Rosca direta" do grupo "Bíceps"
    E a instrutora "Carla" prescreve sem substituir a ficha "Braços" para "João" com "Rosca direta" no treino "C"
    Quando "João" registra o treino "C" com "Rosca direta" a 12 kg
    Então "João" tem 1 treino registrado
    E o próximo treino sugerido para "João" é "A"
