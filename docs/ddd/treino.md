# DDD — Contexto de Treino

## Linguagem ubíqua
| Termo | Significado |
|---|---|
| **Ficha** | Prescrição de treino de um aluno, feita por um instrutor, com objetivo e vigência |
| **Item prescrito** | Um exercício dentro da ficha: divisão, séries, repetições, descanso, carga e observação |
| **Divisão** | Treino A, B, C, D ou E; cada um com até 10 exercícios |
| **Vigência** | Início e duração (4–24 semanas, outra data até 180 dias, ou sem prazo) |
| **Vigente / Substituída / Vencida** | A ficha em uso; a que foi trocada por uma nova; a vigente cuja validade passou |
| **Renovar** | Criar a próxima ficha a partir de uma existente |
| **Justificativa de nível** | Motivo exigido ao prescrever exercício acima do nível do aluno |

## Modelo
- **Agregado `Ficha`** (raiz): guarda as invariantes — título, instrutor ativo (ou o atual, na edição), objetivo, vigência, 1+ itens sem repetição, até 10 por divisão, justificativa quando há exercício acima do nível; ficha substituída não pode ser alterada; ficha vigente não pode ser excluída.
- **Entidades:** `Exercicio` (nome, grupo muscular, nível, equipamento, detalhes) e `Instrutor` (CREF, situação ativo/inativo).
- **Objetos de valor:** `Vigencia`, `Duracao`, `ItemPrescrito`, `Repeticoes` (10 ou 8-12), `Cref`, `Nivel`, `Divisao`, `Objetivo`, `GrupoMuscular`.
- **Repositórios (portas do domínio):** `FichaRepository`, `ExercicioRepository`, `InstrutorRepository`.

## Contextos vizinhos (mapa de contexto)
- **Matrículas → Treino:** o Treino só precisa saber se o aluno existe, está ativo e qual o nível. Porta `AlunosDoTreino`, implementada pela camada anticorrupção `MatriculasDoTreinoAcl`.
- **Manutenção → Treino:** o Treino só confere se o equipamento existe. Porta `EquipamentosDoTreino`, implementada por `ManutencaoDoTreinoAcl`: confere se o equipamento existe e se está em manutenção.

## Camadas (`br.cesarfit.treino`)
| Camada | Conteúdo | Depende de |
|---|---|---|
| `domain` | Agregado, entidades, objetos de valor, interfaces de repositório | nada (Java puro) |
| `application` | Casos de uso (`ConsultarTreino`, `CriarFicha`, `AlterarFicha`, `ExcluirFicha`, `SalvarExercicio`, `ExcluirExercicio`, `SalvarInstrutor`, `ExcluirInstrutor`), comandos e portas (`AlunosDoTreino`, `EquipamentosDoTreino`, `Transacao`) | domain |
| `infrastructure` | Adaptadores dos repositórios sobre a tabela `registro`, ACLs e transação Spring | application, domain |
| `web` | `TreinoController` (`/api/treino/...`): traduz o formulário em comandos | application |
| `config` | `TreinoConfig`: monta os casos de uso | todas |

## Decisões
- **Persistência:** os adaptadores gravam na tabela genérica `registro`, no formato de campos que a tela já lê. Assim não houve migração de dados; trocar por tabelas próprias afeta só `infrastructure`.
- **Leitura e escrita pelas camadas:** escritas passam pelos casos de uso de comando; leituras pelo caso de uso `ConsultarTreino` (`GET /api/treino/...`), que já devolve a situação calculada pelo domínio (vencida, exercício acima do nível, equipamento em manutenção). A tela não recalcula essas regras.
- **VENCIDA não é gravada:** é derivada da validade, evitando rotinas de atualização.
