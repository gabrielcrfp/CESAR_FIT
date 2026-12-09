# language: pt
Funcionalidade: Ficha de treino
  Como professor da academia
  Quero prescrever e manter a ficha de treino de cada aluno
  Para que o aluno saiba o que executar, em que divisões e por quanto tempo

  Contexto:
    Dado o aluno ativo "João"
    E o instrutor "Carla" com CREF "123456-G/PE"
    E o exercício "Supino reto" do grupo "Peitoral"
    E o exercício "Remada curvada" do grupo "Costas"

  Cenário: Prescrever uma ficha nova
    Quando a instrutora "Carla" prescreve a ficha "Treino A" para "João" com "Supino reto" no treino "A" por "8" semanas
    Então "João" tem a ficha "Treino A" vigente
    E a ficha "Treino A" vale até 8 semanas depois de hoje

  Cenário: A nova ficha com o mesmo treino substitui a vigente
    Dado que "João" já tem a ficha "Treino A" com "Supino reto" no treino "A"
    Quando a instrutora "Carla" prescreve a ficha "Treino A novo" para "João" com "Remada curvada" no treino "A" por "8" semanas
    Então "João" tem a ficha "Treino A novo" vigente
    E a ficha "Treino A" fica "SUBSTITUIDA"

  Cenário: Fichas com treinos diferentes ficam vigentes ao mesmo tempo
    Dado que "João" já tem a ficha "Peito" com "Supino reto" no treino "A"
    Quando a instrutora "Carla" prescreve sem substituir a ficha "Costas" para "João" com "Remada curvada" no treino "B"
    Então "João" tem as fichas "Peito" e "Costas" vigentes

  Cenário: Sem confirmar a substituição, a ficha com treino repetido é recusada
    Dado que "João" já tem a ficha "Peito" com "Supino reto" no treino "A"
    Quando a instrutora "Carla" prescreve sem substituir a ficha "Costas" para "João" com "Remada curvada" no treino "A"
    Então vejo o erro contendo "já tem Treino A na ficha \"Peito\""
    E a ficha "Peito" fica "VIGENTE"

  Cenário: Na edição, a ficha não pode repetir o treino de outra ficha vigente
    Dado que "João" já tem a ficha "Peito" com "Supino reto" no treino "A"
    E a instrutora "Carla" prescreve sem substituir a ficha "Costas" para "João" com "Remada curvada" no treino "B"
    Quando passo os exercícios da ficha "Costas" para o treino "A"
    Então vejo o erro contendo "já tem Treino A na ficha \"Peito\""

  Cenário: Renovar a ficha a partir de uma existente
    Dado que "João" já tem a ficha "Treino A" com "Supino reto" no treino "A"
    Quando renovo a ficha "Treino A" com o título "Treino A - renovada"
    Então "João" tem a ficha "Treino A - renovada" vigente
    E a ficha "Treino A - renovada" tem os mesmos exercícios da ficha "Treino A"

  Cenário: Ficha substituída não pode ser alterada
    Dado que "João" já tem a ficha "Treino A" com "Supino reto" no treino "A"
    E que "João" já tem a ficha "Treino B" com "Remada curvada" no treino "A"
    Quando altero o título da ficha "Treino A" para "Treino A ajustado"
    Então vejo o erro contendo "Ficha substituída não pode ser alterada"

  Cenário: Ficha vigente não pode ser excluída, a substituída pode
    Dado que "João" já tem a ficha "Treino A" com "Supino reto" no treino "A"
    E que "João" já tem a ficha "Treino B" com "Remada curvada" no treino "A"
    Quando excluo a ficha "Treino B"
    Então vejo o erro contendo "A ficha vigente do aluno não pode ser excluída"
    Quando excluo a ficha "Treino A"
    Então a ficha "Treino A" não existe mais

  Cenário: Aluno inativo não recebe ficha
    Dado o aluno inativo "Pedro"
    Quando a instrutora "Carla" prescreve a ficha "Treino A" para "Pedro" com "Supino reto" no treino "A" por "8" semanas
    Então vejo o erro contendo "Aluno inativo não pode receber ficha"

  Cenário: Instrutor inativo mantém as fichas, mas não prescreve novas
    Dado que "João" já tem a ficha "Treino A" com "Supino reto" no treino "A"
    E a instrutora "Carla" fica inativa
    Quando altero o título da ficha "Treino A" para "Treino A ajustado"
    Então a ficha "Treino A ajustado" existe
    Quando a instrutora "Carla" prescreve a ficha "Treino B" para "João" com "Remada curvada" no treino "B" por "8" semanas
    Então vejo o erro contendo "O instrutor Carla está inativo"

  Cenário: Cada divisão aceita no máximo 10 exercícios
    Quando a instrutora "Carla" prescreve para "João" uma ficha com 11 exercícios no treino "A"
    Então vejo o erro contendo "O treino A pode ter no máximo 10 exercícios"

  Cenário: O mesmo exercício não pode aparecer duas vezes na ficha
    Quando a instrutora "Carla" prescreve para "João" uma ficha com "Supino reto" nos treinos "A" e "B"
    Então vejo o erro contendo "foi adicionado mais de uma vez"

  Cenário: Equipamento em manutenção aparece no exercício
    Dado o equipamento "Leg press" em manutenção
    E o exercício "Leg press 45" do grupo "Quadríceps" no equipamento "Leg press"
    Então o exercício "Leg press 45" aparece com o equipamento em manutenção

  Cenário: Exercício de cardio é prescrito por duração, sem séries nem carga
    Dado o exercício "Esteira" do grupo "Cardio"
    Quando a instrutora "Carla" prescreve para "João" a "Esteira" por "20" minutos no treino "A"
    Então a "Esteira" da ficha vigente de "João" dura 20 minutos e não tem carga

  Cenário: Cardio sem duração é recusado
    Dado o exercício "Esteira" do grupo "Cardio"
    Quando a instrutora "Carla" prescreve para "João" a "Esteira" por "" minutos no treino "A"
    Então vejo o erro contendo "Informe a duração de Esteira"
