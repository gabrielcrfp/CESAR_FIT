# Mapa de histórias — Treino

O módulo tem **3 funcionalidades**: Ficha de treino (média), Cadastro de exercícios (baixa) e Cadastro de instrutores (baixa). Cada seção abaixo é uma funcionalidade. Dentro dela, a jornada vai de cima para baixo (atividades), e cada atividade tem as histórias que a compõem, em ordem de prioridade. A coluna **Versão** separa o que já está entregue do que fica para depois.

Espinha dorsal: **Preparar o catálogo → Gerir os professores → Prescrever ou pedir a ficha → Treinar → Acompanhar**

## 1. Cadastro de exercícios (baixa)

| Atividade | História | Versão |
|---|---|---|
| **Preparar o catálogo** | Como gestor, quero cadastrar exercícios com nome, grupo muscular e equipamento, para montar fichas com eles. | Entregue |
| | Como gestor, quero ser impedido de cadastrar um exercício com nome repetido (sem diferenciar maiúsculas e acentos). | Entregue |
| | Como gestor, quero ser impedido de excluir um exercício que está em alguma ficha. | Entregue |
| | Como gestor, quero que o sistema já comece com um catálogo de exercícios comuns, para não cadastrar tudo do zero. | Entregue |
| **Demonstrar a execução** | Como professor, quero anexar a demonstração da execução (enviando a imagem ou colando um link), para orientar o aluno. | Entregue |
| | Como aluno, quero ver a animação de cada exercício da ficha, para executar corretamente. | Entregue |

## 2. Cadastro de instrutores (baixa)

| Atividade | História | Versão |
|---|---|---|
| **Gerir os professores** | Como gestor, quero cadastrar instrutores com CREF válido e único. | Entregue |
| | Como gestor, quero marcar um instrutor como inativo, para que ele não receba fichas novas sem perder as atuais. | Entregue |
| | Como gestor, quero ser impedido de excluir um instrutor que tem fichas ou pedidos de treino. | Entregue |

## 3. Ficha de treino (média)

| Atividade | História | Versão |
|---|---|---|
| **Prescrever** | Como professor, quero criar a ficha do aluno com título, objetivo e instrutor responsável. | Entregue |
| | Como professor, quero distribuir os exercícios nas divisões A a E (até 10 por divisão, sem repetir), com séries, repetições ou faixa (8-12), descanso, carga e observação. | Entregue |
| | Como professor, quero prescrever exercícios de cardio por duração, sem séries nem carga. | Entregue |
| | Como professor, quero definir a vigência (4 a 12 semanas, uma data até 180 dias ou sem prazo) e ver a validade calculada. | Entregue |
| | Como professor, quero dar ao aluno mais de uma ficha vigente (cada uma com treinos diferentes) e, quando a nova repetir um treino, escolher se ela substitui a anterior. | Entregue |
| | Como professor, quero ser impedido de prescrever para aluno inativo ou com instrutor inativo. | Entregue |
| **Pedir a ficha** | Como aluno, quero escolher os exercícios e as divisões do meu treino e enviar ao professor. | Entregue |
| | Como aluno, quero acompanhar se o pedido foi aprovado ou recusado (com o motivo) e cancelar enquanto está pendente. | Entregue |
| | Como professor, quero aprovar o pedido ajustando séries, repetições e vigência, ou recusar explicando o motivo. | Entregue |
| **Treinar** | Como aluno, quero entrar na Minha área e ver minha ficha vigente, divisão por divisão. | Entregue |
| | Como aluno, quero abrir a divisão do dia, marcar os exercícios feitos com a carga usada e concluir o treino. | Entregue |
| | Como aluno, quero ver minha última carga em cada exercício, o histórico com a evolução e os dias que treinei na semana. | Entregue |
| | Como aluno, quero que o sistema sugira a próxima divisão e me deixe desfazer um registro feito por engano no mesmo dia. | Entregue |
| | Como aluno, quero ver quantas semanas seguidas treinei, para me manter motivado. | Entregue |
| **Acompanhar** | Como professor, quero ver a ficha por divisão, imprimir e consultar o histórico de fichas do aluno. | Entregue |
| | Como professor, quero saber quando a ficha venceu e quando um equipamento dela está em manutenção. | Entregue |
| | Como professor e como aluno, quero ser avisado quando faltarem 7 dias ou menos para a ficha vencer. | Entregue |
| | Como professor, quero ver em "Meus alunos" cada aluno que prescrevi, com as fichas, o último treino e quem está sem treinar há 7 dias ou mais. | Entregue |
| | Como professor, quero editar a ficha vigente; a substituída não pode mais ser alterada. | Entregue |
| | Como gestor, quero excluir fichas substituídas, mas nunca a vigente nem uma ficha com treinos registrados. | Entregue |
| **Renovar** | Como professor, quero criar a próxima ficha a partir de uma existente, com a vigência recalculada a partir de hoje. | Entregue |
| | Como aluno, quero corrigir a carga de um treino já concluído sem precisar desfazê-lo. | Depois |

Cenários BDD: [`catalogo.feature`](../../../src/test/resources/features/treino/catalogo.feature) (exercícios e instrutores), [`ficha.feature`](../../../src/test/resources/features/treino/ficha.feature), [`solicitacao.feature`](../../../src/test/resources/features/treino/solicitacao.feature) e [`registro.feature`](../../../src/test/resources/features/treino/registro.feature) (ficha de treino).
