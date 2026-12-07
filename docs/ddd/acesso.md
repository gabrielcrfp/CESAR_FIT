# DDD em quatro níveis — Acesso

## Preliminar (visão e descoberta)

- **Visão:** cada pessoa entra no sistema com **um único campo de usuário** e uma **senha**, e cai nas telas do seu **perfil**. Aluno e professor criam a própria senha no **primeiro acesso**, confirmando um dado do cadastro, sem depender da gestão.
- **Event Storming (eventos do domínio):** `PrimeiroAcessoFeito`, `LoginRealizado`, `LoginRecusado`, `SenhaTrocada`, `SenhaRecuperada`, `AcessoRedefinido`. Nesta versão os eventos aparecem como mudanças de estado da conta; não há classes de evento publicadas.
- **Entregáveis:** linguagem onipresente (abaixo), [mapa de histórias](acesso/mapa-historias.md) e cenários BDD ([`conta.feature`](../../src/test/resources/features/acesso/conta.feature)).

### Linguagem onipresente

| Termo | Significado |
|---|---|
| **Perfil** | Tipo de conta: `ALUNO`, `PROFESSOR` ou `GESTAO`. Define quais telas aparecem. |
| **Usuário (identificação)** | O que a pessoa digita para entrar: **CPF** → aluno; **CREF** → professor; qualquer outro texto → gestão. |
| **Conta de acesso** | Senha cifrada de um aluno ou de um professor, ligada à pessoa do cadastro. A gestão usa usuário e senha fixos da configuração. |
| **Primeiro acesso** | Criação da senha por quem ainda não tem conta: deixa a senha em branco e confirma um **dado do cadastro**. |
| **Dado do cadastro** | Confirmação de identidade: data de nascimento (aluno) ou telefone (professor). |
| **Nova senha** | De 6 a 64 caracteres, com pelo menos uma letra e um número, digitada duas vezes iguais. |
| **Senha cifrada** | Resultado do PBKDF2 com sal aleatório; a senha em si nunca é gravada. |
| **Trocar senha** | Aluno ou professor muda a senha informando a atual; a nova precisa ser diferente. |
| **Esqueci minha senha** | Recuperação pela própria pessoa, confirmando o mesmo dado do primeiro acesso. |
| **Redefinir acesso** | A gestão apaga a conta da pessoa, que faz o primeiro acesso de novo. |
| **Sessão** | Perfil, id e nome de quem entrou, guardados no navegador. |

## Estratégico

- **Subdomínio:** genérico (autenticação), feito sob medida por ser um protótipo.
- **Contexto delimitado:** `AcessoContext`.
- **Mapa de contextos:** Acesso é **cliente** (downstream) de Matrículas (aluno: CPF, nascimento, situação) e de Treino (instrutor: CREF, telefone, ativo), pela camada anticorrupção `PessoasDoAcessoAcl`. Os outros contextos não dependem do Acesso; a separação por perfil é feita nas telas.

## Tático

- **Agregado:** `ContaDeAcesso` (raiz), com perfil, pessoa, senha cifrada e datas de criação e de troca.
- **Objeto de valor:** `NovaSenha` (regras de tamanho, letra e número, e a confirmação).
- **Serviço de domínio (porta):** `CifradorDeSenha`, implementado por `Pbkdf2CifradorDeSenha`.
- **Exceção de domínio:** `RegraDeAcessoViolada`.
- **Regras (invariantes):**
  - só aluno e professor têm conta de acesso;
  - uma conta por pessoa;
  - professor inativo não entra;
  - a troca exige a senha atual correta e uma senha nova diferente;
  - primeiro acesso e recuperação exigem o dado do cadastro correto.

## Operacional

- **Camadas:** `domain` (Java puro), casos de uso (`EntrarNoSistema`, `CriarPrimeiroAcesso`, `RecuperarSenha`, `TrocarSenha`, `RedefinirAcesso`), `infrastructure` (JPA na tabela `conta_acesso`, PBKDF2 e a camada anticorrupção) e `LoginController` (REST em `/api/login` e `/api/conta/...`).
- **Telas:** `login.html` (login, primeiro acesso e esqueci minha senha) e o menu lateral de todas as telas (`sessao.js`: Trocar senha e Sair).
- **Testes:** `ContaDeAcessoTest` (domínio), `EntrarNoSistemaTest` (casos de uso) e [`conta.feature`](../../src/test/resources/features/acesso/conta.feature) (13 cenários, `CucumberAcessoTest`).
- **Limitação conhecida:** a API ainda não exige login; a sessão fica no navegador.
