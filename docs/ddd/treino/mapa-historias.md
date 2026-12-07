# Mapa de histórias — Treino

A jornada vai da esquerda para a direita (atividades). Cada atividade tem as histórias que a compõem, em ordem de prioridade. A coluna **Versão** separa o que já está entregue do que fica para depois.

| Atividade | História | Funcionalidade | Versão |
|---|---|---|---|
| **Preparar o catálogo** | Como gestor, quero cadastrar exercícios com nome, grupo muscular e equipamento, para montar fichas com eles. | Cadastro de exercícios (baixa) | Entregue |
| | Como gestor, quero ser impedido de cadastrar um exercício com nome repetido (sem diferenciar maiúsculas e acentos). | Cadastro de exercícios (baixa) | Entregue |
| | Como gestor, quero ser impedido de excluir um exercício que está em alguma ficha. | Cadastro de exercícios (baixa) | Entregue |
| | Como gestor, quero que o sistema já comece com um catálogo de exercícios comuns, para não cadastrar tudo do zero. | Cadastro de exercícios (baixa) | Entregue |
| | Como professor, quero anexar a demonstração da execução (enviando a imagem ou colando um link), para orientar o aluno. | Cadastro de exercícios (baixa) | Entregue |
| **Gerir os professores** | Como gestor, quero cadastrar instrutores com CREF válido e único. | Cadastro de instrutores (baixa) | Entregue |
| | Como gestor, quero marcar um instrutor como inativo, para que ele não receba fichas novas sem perder as atuais. | Cadastro de instrutores (baixa) | Entregue |
| | Como gestor, quero ser impedido de excluir um instrutor que tem fichas. | Cadastro de instrutores (baixa) | Entregue |
| **Prescrever o treino** | Como professor, quero criar a ficha do aluno com título, objetivo e instrutor responsável. | Ficha de treino (alta) | Entregue |
| | Como professor, quero distribuir os exercícios nas divisões A a E (até 10 por divisão, sem repetir), com séries, repetições ou faixa (8-12), descanso, carga e observação. | Ficha de treino (alta) | Entregue |
| | Como professor, quero definir a vigência (4 a 24 semanas, uma data até 180 dias ou sem prazo) e ver a validade calculada. | Ficha de treino (alta) | Entregue |
| | Como professor, quero dar ao aluno mais de uma ficha vigente (cada uma com treinos diferentes) e, quando a nova repetir um treino, escolher se ela substitui a anterior. | Ficha de treino (alta) | Entregue |
| | Como professor, quero ser impedido de prescrever para aluno inativo ou com instrutor inativo. | Ficha de treino (alta) | Entregue |
| **Acompanhar a ficha** | Como professor, quero ver a ficha por divisão, imprimir e consultar o histórico de fichas do aluno. | Ficha de treino (alta) | Entregue |
| | Como professor, quero saber quando a ficha venceu e quando um equipamento dela está em manutenção. | Ficha de treino (alta) | Entregue |
| | Como professor, quero ver em "Meus alunos" a ficha atual de cada aluno que prescrevi e saber quais precisam ser renovadas. | Ficha de treino (alta) | Entregue |
| | Como professor, quero editar a ficha vigente; a substituída não pode mais ser alterada. | Ficha de treino (alta) | Entregue |
| | Como gestor, quero excluir fichas substituídas, mas nunca a vigente. | Ficha de treino (alta) | Entregue |
| **Renovar** | Como professor, quero criar a próxima ficha a partir de uma existente, com a vigência recalculada a partir de hoje. | Ficha de treino (alta) | Entregue |
| **Treinar** | Como aluno, quero entrar com meu CPF e ver minha ficha vigente. | Área do aluno | Entregue |
| | Como aluno, quero ver a animação de cada exercício da ficha, para executar corretamente. | Cadastro de exercícios (baixa) | Entregue |
| | Como aluno, quero abrir a divisão do dia, marcar os exercícios feitos com a carga usada e concluir o treino. | Registro de treino (média) | Entregue |
| | Como aluno, quero ver minha última carga em cada exercício, o histórico e quantos treinos fiz na semana. | Registro de treino (média) | Entregue |
| | Como aluno, quero que o sistema sugira a próxima divisão e me deixe desfazer um registro feito por engano no mesmo dia. | Registro de treino (média) | Entregue |
| **Montar o próprio treino** | Como aluno, quero escolher os exercícios e as divisões do meu treino e enviar ao professor. | Pedido de treino (média) | Entregue |
| | Como aluno, quero acompanhar se o pedido foi aprovado ou recusado (com o motivo) e cancelar enquanto está pendente. | Pedido de treino (média) | Entregue |
| | Como professor, quero aprovar o pedido ajustando séries, repetições e vigência, ou recusar explicando o motivo. | Pedido de treino (média) | Entregue |
| **Acompanhar a frequência** | Como professor, quero ver em "Meus alunos" quando cada aluno treinou pela última vez e quem está sem treinar há 7 dias ou mais. | Registro de treino (média) | Entregue |

Cenários BDD: [`ficha.feature`](../../../src/test/resources/features/treino/ficha.feature), [`catalogo.feature`](../../../src/test/resources/features/treino/catalogo.feature), [`registro.feature`](../../../src/test/resources/features/treino/registro.feature) e [`solicitacao.feature`](../../../src/test/resources/features/treino/solicitacao.feature).
