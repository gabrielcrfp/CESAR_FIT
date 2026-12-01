# DDD em quatro níveis — Avaliação

## Preliminar (visão e descoberta)
- **Visão:** acompanhar objetivos físicos do aluno com métricas comparáveis ao longo do tempo.
- **Event Storming:** `AvaliacaoRegistrada`, `MetaCriada`, `ProgressoRegistrado`, `MetaAtingida`, `FeedbackRegistrado`.
  `AvaliacaoRegistrada` é um evento descoberto; nesta versão não há ouvinte para ele e por isso não existe classe correspondente.
- **Entregáveis:** [glossário](glossario.md), [mapa de histórias](mapa-historias.md) e [protótipo de telas](prototipo-telas.md).

## Estratégico
- **Domínio:** Academia.
- **Subdomínio core:** Avaliação e Progresso (metas e feedback).
- **Subdomínios de apoio:** Matrículas (já existe no projeto) e Treino.
- **Contexto delimitado:** `AvaliacaoContext`.
- **Mapa de contextos:** `AvaliacaoContext` é cliente de `MatriculasContext` por meio de um ACL que apenas confirma a existência do aluno e devolve o ID.
  A porta é `application/AlunosPort`; o adaptador é `infrastructure/acl/MatriculasAcl`.

```
AvaliacaoContext [D, ACL]  <-  [U, OHS] MatriculasContext
```

O modelo está em [cesarfit-avaliacao.cml](cesarfit-avaliacao.cml).

## Tático

| Agregado | Raiz | Entidades/VOs internos | Repositório |
|---|---|---|---|
| AvaliacaoAggregate | `Avaliacao` | `Feedback` (entidade), `Medida` (VO), `Valor` (VO) | `AvaliacaoRepository` |
| MetaAggregate | `Meta` | `ProgressoMeta` (entidade do histórico), `Progresso` (VO percentual), `EstadoMeta` (enum) | `MetaRepository` |

- `Meta` referencia a avaliação inicial **por ID**, não por objeto.
- **Serviço de domínio:** `CalculoProgresso` (Strategy).
- **Eventos de domínio:** `MetaCriada`, `ProgressoRegistrado`, `MetaAtingida`, `FeedbackRegistrado`.

## Operacional
- **Casos de uso:** `RegistrarAvaliacao`, `CriarMeta`, `RegistrarProgresso`, `RegistrarFeedback`, `ConsultarMetas`, `ConsultarAvaliacoes`.
  `AlterarAvaliacao` foi acrescentado porque a regra 6 e o cenário de bloqueio exigem um caminho de alteração.
- **Transações:** uma por caso de uso; `@Transactional` só na camada de aplicação.
- **Adaptadores:** JPA (persistência), `ApplicationEventPublisher` (eventos), REST e página HTML estática (apresentação).

## Padrões de projeto

| Padrão | Onde | Papel |
|---|---|---|
| Strategy | `CalculoProgresso`, `ProgressoLinear` | Regra de cálculo do progresso |
| Template Method | `ProcessoDeRegistro` | validar → carregar → aplicarRegra → persistir → publicarEventos |
| Observer | `RegistrarHistoricoListener`, `MetaAtingidaListener` | Reagem aos eventos de domínio |
| Decorator | `AlertaRegressaoDecorator` | Acrescenta o alerta de regressão sem mudar o cálculo |
| Iterator | `HistoricoProgressoIterator` | Histórico em ordem cronológica |

O Proxy (opcional) não foi implementado: só teria efeito com autenticação, que está fora desta versão.

## Decisão de migração dos dados antigos
Migração por JDBC na inicialização (`infrastructure/migracao/MigracaoRegistrosLegados`), executada uma única vez.

- Avaliações mantêm a ordem dos IDs antigos, da qual a regra 2 depende. Elas não tinham unidade, então recebem `un`; sem data válida, recebem a data da migração.
- Metas sem avaliação inicial identificável (formato anterior a `avaliacaoId|valorInicial|percentual`) não são migradas, nem os progressos delas.
- Feedbacks eram vinculados ao aluno; passam para a última avaliação do aluno registrada antes do feedback. Sem avaliação anterior, não são migrados.
- Nota do feedback e nome do avaliador não existem no novo modelo e não são copiados.
- As linhas antigas **não são apagadas** de `registro`; apenas deixam de aparecer no `/api` genérico. Tudo o que não foi migrado é contado no log.
