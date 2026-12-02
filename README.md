# CESARFIT 2.0

Sistema de gestão de academia: planos, alunos e matrículas, financeiro, aulas, treinos, avaliações e manutenção de equipamentos. É um protótipo acadêmico para demonstração local e não tem autenticação.

## Como executar

Requisitos: **JDK 17** e **Maven**.

```bash
mvn spring-boot:run      # abre em http://localhost:8081
mvn test                 # testes unitários, de integração e cenários Cucumber
```

Os dados ficam em um banco H2 em arquivo (`data/cesarfit`). Para começar do zero, apague a pasta `data/` com o app parado. Na primeira execução, o app cadastra três planos (Essencial, Completo e Premium) e ajusta automaticamente os dados de versões anteriores.

## Tecnologias

Java 17, Spring Boot 3.4 (Web e Data JPA), H2, HTML/CSS/JavaScript puro no front-end, JUnit 5, AssertJ e Cucumber 7.

## Estrutura

```
src/main/java/br/cesarfit/
├── Api.java, Operacoes.java, Registro.java …   # módulos gerais (modelo genérico "Registro")
├── PlanosIniciais.java                          # carga inicial e ajustes de dados
├── avaliacao/                                   # módulo Avaliação em camadas (DDD)
│   └── domain/  application/  infrastructure/  web/  config/
└── treino/                                      # módulo Treino em camadas (DDD)
    └── domain/  application/  infrastructure/  web/  config/
src/main/resources/static/
├── index.html                                   # tela principal (todos os módulos)
├── treino.js, treino.css                        # tela do módulo Treinos
└── avaliacoes.html                              # tela de Avaliações e Metas
docs/ddd/                                        # documentação DDD (Avaliação e Treino)
```

## Funcionalidades

A classificação de complexidade é uma proposta e **ainda não foi validada pelo professor**.

| Módulo | Funcionalidade | Nível |
|---|---|---|
| **Matrículas** | Cadastro de planos | Baixa |
| | Cadastro de alunos (CPF validado e único, nível de treino) | Baixa |
| | Matrícula: contratar, renovar emendando a vigência, cancelar | Média |
| | Convidados do plano Premium (até 5 visitas por mês) | Média |
| **Financeiro** | Cupons | Baixa |
| | Despesas | Baixa |
| | Mensalidade atrasada: multa de 2%, negociação de até 20%, pagamento parcial e quitação | Média |
| **Aulas** | Modalidades | Baixa |
| | Salas | Baixa |
| | Criar aula | Baixa |
| | Reservas: capacidade, duplicidade, fila de espera e promoção ao cancelar | Média |
| **Treinos** | Cadastro de exercícios (nome único, grupo muscular, nível, equipamento) | Baixa |
| | Cadastro de instrutores (CREF validado, situação ativo/inativo) | Baixa |
| | Ficha de treino (detalhes abaixo) | Alta |
| | Renovar ficha a partir de outra | Baixa |
| **Avaliação** | Registrar e consultar avaliações | Baixa |
| | Feedback do avaliador | Baixa |
| | Metas e progresso: cálculo, estado ativa/atingida, alerta de regressão, eventos | Alta |
| **Manutenção** | Equipamentos | Baixa |
| | Defeitos | Baixa |
| | Ordem de manutenção: bloqueia o equipamento e o libera ao concluir | Média |

Total: **21 funcionalidades** (14 baixas, 5 médias e 2 altas).

### Ficha de treino

- **Vigência:** 4, 6, 8 ou 12 semanas, outra data (até 180 dias) ou sem prazo.
- **Substituição:** uma ficha nova substitui automaticamente a anterior do aluno. Os estados são `VIGENTE`, `VENCIDA` e `SUBSTITUÍDA`.
- **Divisões:** treinos A a E, com até 10 exercícios cada, na ordem definida pelo instrutor.
- **Parâmetros por exercício:** séries, repetições (número ou faixa, como `8-12`), descanso, carga e observação.
- **Dados da ficha:** objetivo, observações gerais e instrutor responsável, que precisa estar ativo.
- **Nível:** um exercício acima do nível do aluno exige justificativa.
- **Manutenção:** se o equipamento de um exercício estiver em manutenção, a ficha mostra um aviso.
- **Exclusão:** a ficha vigente não pode ser excluída. Edite-a ou substitua por uma nova.
- **Visualização:** pode ser impressa e mostra o histórico de fichas anteriores do aluno. Também abre pelo botão **Ficha** na linha do aluno.

## Roteiro de demonstração

1. **Alunos:** cadastre um aluno (com nível de treino) e matricule-o em um plano.
2. **Treinos:**
   - Na aba **Instrutores**, cadastre um instrutor (CREF no formato `000000-G/UF`).
   - Na aba **Exercícios**, cadastre exercícios.
   - Na aba **Fichas**, crie uma ficha com duas divisões. Depois use **Ver**, **Renovar** e o botão **Ficha** do aluno.
3. **Aulas:** crie uma aula com capacidade 1, reserve para dois alunos, cancele a primeira reserva e confira a promoção da fila.
4. **Financeiro:** abra uma mensalidade atrasada, negocie e faça pagamentos parciais até quitar.
5. **Avaliações:** registre uma avaliação e um feedback. Crie uma meta a partir dela, registre progressos e veja o histórico.
6. **Manutenção:** cadastre um equipamento, registre um defeito, abra uma ordem e conclua. Se o equipamento estiver ligado a um exercício, a ficha mostra o aviso enquanto a ordem estiver aberta.

## Módulo Treino (arquitetura limpa e DDD)

- **Documentação:** [docs/ddd/treino.md](docs/ddd/treino.md) traz a linguagem ubíqua, o modelo, o mapa de contexto, as camadas e as decisões.
- **Domínio (Java puro):**
  - agregado `Ficha`;
  - entidades `Exercicio` e `Instrutor`;
  - objetos de valor `Vigencia`, `ItemPrescrito`, `Repeticoes`, `Cref` e outros.
- **Casos de uso:** `ConsultarTreino` (leitura), `CriarFicha`, `AlterarFicha`, `ExcluirFicha`, `SalvarExercicio`, `ExcluirExercicio`, `SalvarInstrutor` e `ExcluirInstrutor`.
- **Portas e adaptadores:**
  - os repositórios gravam na tabela `registro`, por isso não houve migração de dados;
  - camadas anticorrupção para Matrículas e Manutenção.
- **REST:** `GET/POST/PUT/DELETE` em `/api/treino/exercicios`, `/api/treino/instrutores` e `/api/treino/fichas`. Leitura e escrita passam pelos casos de uso, e a tela não recalcula regras de negócio.

## Módulo Avaliação (DDD)

- **Documentação:** em [docs/ddd](docs/ddd) estão o glossário, o mapa de histórias, os contextos e o modelo CML.
- **Camadas:** `domain` (Java puro), `application` (casos de uso), `infrastructure` (JPA, eventos, ACL e migração), `web` (REST) e `config`.
- **Padrões de projeto:** Strategy, Template Method, Observer, Decorator e Iterator.
- **REST:** `POST /api/avaliacoes`, `GET /api/alunos/{id}/avaliacoes`, `POST /api/avaliacoes/{id}/feedbacks`, `POST /api/metas`, `GET /api/alunos/{id}/metas` e `POST /api/metas/{id}/progressos`.

## Testes

37 testes no total. `mvn test` roda todos:

- **Treino:**
  - [FichaTest](src/test/java/br/cesarfit/treino/domain/FichaTest.java): regras do agregado e dos objetos de valor, sem Spring.
  - [TreinoIntegracaoTest](src/test/java/br/cesarfit/treino/integracao/TreinoIntegracaoTest.java): casos de uso com o banco.
- **Avaliação:** testes de domínio, de integração e cenários Cucumber ([features](src/test/resources/features/avaliacao)).

## O que falta / limitações conhecidas

- **Autenticação e perfis:** não há login. Por isso o aluno não consegue ver a própria ficha ou as metas, e o mapa de histórias marca essas histórias como fora desta versão.
- **Arquitetura:** só os módulos Avaliação e Treino estão em camadas DDD. Matrículas, Financeiro, Aulas e Manutenção usam um modelo genérico (`Registro`, com campos chave-valor) e uma única classe de serviço (`Operacoes`).
- **Persistência do Treino:** o domínio é independente do banco, mas os adaptadores ainda gravam na tabela genérica `registro`. Tabelas próprias exigiriam mudar só a camada `infrastructure`.
- **Testes:** Matrículas, Financeiro, Aulas e Manutenção não têm testes automatizados.
- **Documentação DDD:** cobre os módulos Avaliação e Treino. Não há protótipo formal de telas.
- **Cupons:** são cadastrados, mas não são aplicados em nenhum pagamento.
- **Alterar avaliação:** o caso de uso existe (`AlterarAvaliacao`), mas não tem endpoint nem tela.
- **Registro de cargas:** não há histórico de cargas por exercício ao longo do tempo. O antigo "registrar execução" foi removido por não fazer sentido no fluxo atual.
- **Dados antigos:** exercícios com nome repetido cadastrados antes da regra de nome único continuam no banco, e fichas antigas não têm vigência nem objetivo até serem editadas.
