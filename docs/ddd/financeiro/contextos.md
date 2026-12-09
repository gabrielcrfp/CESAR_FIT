# DDD em quatro níveis — Financeiro

## Preliminar (visão e descoberta)
- **Visão:** a academia sabe quem está devendo, quanto deve hoje e quando a situação foi regularizada; controla descontos e gastos do mês.
- **Event Storming:** `MensalidadeGerada`, `MensalidadeVenceu`, `EncargosCalculados`, `PagamentoRegistrado`, `MensalidadeQuitada`, `AlunoRegularizado`, `CupomCadastrado`, `CupomAplicado`, `CupomEsgotado`, `DespesaRegistrada`.
  Nesta versão os eventos são consequência direta dos casos de uso e aparecem no histórico de pagamentos e nas situações; não há ouvintes, então não viraram classes.
- **Entregáveis:** [glossário](glossario.md), [mapa de histórias](mapa-historias.md) e a tela `financeiro.html`.

## Estratégico
- **Domínio:** Academia.
- **Subdomínio de apoio:** Gestão Financeira (mensalidades, cupons, despesas).
- **Subdomínio relacionado:** Matrículas (já existe no projeto, modelo genérico `Registro`).
- **Contexto delimitado:** `FinanceiroContext`.
- **Mapa de contextos:** `FinanceiroContext` consome `MatriculasContext` por um ACL que traduz os registros genéricos (`matricula`, `aluno`, `plano`) em `MatriculaInfo` (aluno, plano, valor, situação).
  A porta é `application/MatriculasPort`; o adaptador é `infrastructure/acl/MatriculasFinanceiroAcl`.
  O mesmo adaptador implementa `VinculosDeAluno`, que o cadastro de alunos já consulta antes de excluir.

```
FinanceiroContext [D, ACL]  <-  [U, OHS] MatriculasContext
```

O modelo está em [cesarfit-financeiro.cml](cesarfit-financeiro.cml).

## Tático

| Agregado | Raiz | Entidades/VOs internos | Repositório |
|---|---|---|---|
| MensalidadeAggregate | `Mensalidade` | `PagamentoMensalidade` (histórico), `Dinheiro` (VO), `PrevisaoDeSaldo` (VO), `DiaDeVencimento` (VO), `SituacaoMensalidade` | `MensalidadeRepository` |
| CupomAggregate | `Cupom` | `SituacaoCupom` | `CupomRepository` |
| PlanoDeCobrancaAggregate | `PlanoDeCobranca` | `TrocaDePlano` (VO, histórico) | `PlanoDeCobrancaRepository` |
| DespesaAggregate | `Despesa` | `CategoriaDespesa`, `Dinheiro` | `DespesaRepository` |
| DespesaRecorrenteAggregate | `DespesaRecorrente` | `Repeticao` (VO) | `DespesaRecorrenteRepository` |

- `Mensalidade` referencia aluno e matrícula **por ID**.
- `Cupom` é aplicado pela mensalidade, mas cada agregado guarda as próprias regras: o cupom controla validade e usos, a mensalidade controla se ainda pode receber desconto.
- **Value Object `Dinheiro`:** `BigDecimal` com 2 casas, sem `double`, para evitar erros de arredondamento.
- **Serviço de domínio:** `PoliticaDeEncargos` (Strategy), implementada por `MultaEJurosDeMora`.

## Operacional
- **Casos de uso:** `GerarMensalidade`, `GerarProximasMensalidades` (vencimentos dos próximos 7 dias), `AlterarMensalidade` (vencimento), `TrocarPlanoDaCobranca`, `RegistrarPagamentoDeMensalidade`, `AplicarCupom`, `GerenciarCupons`, `GerenciarDespesas`, `ConsultarFinanceiro`.
- **Transações:** uma por caso de uso, por meio da porta `TransacaoFinanceira` (implementada com Spring em `TransacaoSpring`). O domínio e a aplicação não dependem do Spring.
- **Agendamento:** `infrastructure/agendamento/GeracaoAutomaticaDeMensalidades` gera todo dia às 06:00 (`@Scheduled`) as mensalidades que vencem nos próximos 7 dias. A antecedência é configurável (`financeiro.geracao-automatica.antecedencia-dias`) e a rotina pode ser desligada com `financeiro.geracao-automatica.habilitada=false`. Cada mensalidade gerada tem a sua transação: uma recusa não desfaz as outras. Cada geração, da rotina ou do botão "Gerar agora", fica registrada em `fin_geracao_mensalidades`, e a tela mostra o horário padrão e quando foi a última.
- **Despesas que se repetem:** `infrastructure/agendamento/LancamentoAutomaticoDeDespesas` roda no mesmo horário e lança as de valor fixo cujo dia chegou.
- **Relógio:** `java.time.Clock` injetado (fuso America/Recife), o que permite testar atrasos com datas fixas.
- **Adaptadores:** JPA (tabelas `fin_mensalidade`, `fin_pagamento_mensalidade`, `fin_cupom`, `fin_despesa`, `fin_plano_cobranca`, `fin_troca_plano`, `fin_despesa_recorrente`, `fin_geracao_mensalidades`), REST (`/api/financeiro`) e página estática `financeiro.html`.

## Padrões de projeto

| Padrão | Onde | Papel |
|---|---|---|
| Strategy | `PoliticaDeEncargos`, `MultaEJurosDeMora` | Trocar a regra de multa e juros sem mexer na mensalidade |
| Anti-Corruption Layer | `MatriculasFinanceiroAcl` | Isolar o modelo genérico antigo |
| Repository | `*Repository` no domínio, `RepositoriosFinanceiroJpa` na infraestrutura | Persistência fora do domínio |
| Factory | `Mensalidade.gerar`, `Cupom` / `Despesa` com validação na criação | Objeto só nasce válido |
| Value Object | `Dinheiro`, `PrevisaoDeSaldo`, `PagamentoMensalidade`, `DiaDeVencimento` | Valores imutáveis e comparáveis |

## Testes
- **Unidade:** `MensalidadeTest`, `DiaDeVencimentoTest` e `CupomEDespesaTest` (domínio puro).
- **BDD (Cucumber):** `features/financeiro/regularizacao.feature`, `lote.feature`, `edicao.feature`, `cupons.feature`, `despesas.feature`, rodando com a aplicação Spring e o banco H2.
