# Mapa de histórias — Matrículas

O módulo tem **4 funcionalidades**: Cadastro de planos (baixa), Cadastro de alunos (baixa), Matrícula (média) e Convidados do plano Premium (média). Cada seção abaixo é uma funcionalidade. A coluna **Versão** separa o que já está entregue do que fica para depois.

Espinha dorsal: **Montar os planos → Cadastrar o aluno → Matricular → Receber convidados**

## 1. Cadastro de planos (baixa)

| Atividade | História | Versão |
|---|---|---|
| **Montar os planos** | Como gestor, quero cadastrar planos com valor, duração em dias e benefícios, para oferecer aos alunos. | Entregue |
| | Como gestor, quero que o sistema já comece com os planos Essencial, Completo e Premium. | Entregue |

## 2. Cadastro de alunos (baixa)

| Atividade | História | Versão |
|---|---|---|
| **Cadastrar o aluno** | Como gestor, quero cadastrar o aluno com CPF, nascimento, e-mail, telefone, endereço, contato de emergência e restrições físicas. | Entregue |
| | Como gestor, quero ser impedido de cadastrar um CPF inválido ou já cadastrado. | Entregue |
| | Como gestor, quero marcar o aluno como ativo ou inativo. | Entregue |

## 3. Matrícula (média)

| Atividade | História | Versão |
|---|---|---|
| **Matricular** | Como gestor, quero contratar um plano para o aluno, com a vigência calculada pela duração do plano. | Entregue |
| | Como gestor, quero renovar a matrícula emendando a nova vigência no fim da atual. | Entregue |
| | Como gestor, quero cancelar uma matrícula vigente. | Entregue |
| | Como gestor, quero ver o histórico de matrículas do aluno. | Entregue |

## 4. Convidados do plano Premium (média)

| Atividade | História | Versão |
|---|---|---|
| **Receber convidados** | Como aluno do plano Premium, quero cadastrar convidados para treinar comigo. | Entregue |
| | Como gestor, quero registrar a visita de um convidado, com limite de 5 visitas por mês. | Entregue |

Cenários BDD: [`matriculas.feature`](../../../src/test/resources/features/matriculas/matriculas.feature).
