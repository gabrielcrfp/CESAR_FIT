# Mapa de histórias — Acesso

O módulo tem **1 funcionalidade**: Conta de acesso (baixa). A coluna **Versão** separa o que já está entregue do que fica para depois.

Espinha dorsal: **Criar a senha → Entrar → Recuperar o acesso**

## 1. Conta de acesso (baixa)

| Atividade | História | Versão |
|---|---|---|
| **Criar a senha** | Como aluno ou professor, quero fazer o primeiro acesso confirmando um dado do meu cadastro e criar minha senha. | Entregue |
| **Entrar** | Como usuário, quero entrar com um único campo de usuário (CPF, CREF ou `gestao`) e a senha, e cair na tela do meu perfil. | Entregue |
| | Como usuário, quero que minha senha seja guardada cifrada. | Entregue |
| | Como aluno ou professor, quero trocar minha senha informando a atual. | Entregue |
| **Recuperar o acesso** | Como aluno ou professor, quero pedir uma nova senha pelo "esqueci minha senha", sem que ninguém consiga trocar minha senha só sabendo meus dados. | Entregue |
| | Como gestor, quero ver os pedidos de nova senha com um contador no menu, conferir a identidade e liberar ou recusar cada um. | Entregue |
| | Como gestor, quero redefinir o acesso de uma pessoa, para que ela faça o primeiro acesso de novo. | Entregue |
| | Como gestor, quero que a API também exija login, e não só as telas. | Depois |

Cenários BDD: [`conta.feature`](../../../src/test/resources/features/acesso/conta.feature).
