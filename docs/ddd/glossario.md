# Glossário — Linguagem onipresente do AvaliacaoContext

| Termo | Definição | Observação |
|---|---|---|
| Aluno | Pessoa matriculada que é avaliada | Referenciado por ID de outro contexto |
| Medida | Grandeza avaliada (peso, % gordura, carga de supino) | Tem nome e unidade |
| Avaliação | Registro pontual de uma medida do aluno em certa data | Base de qualquer meta e progresso |
| Meta | Objetivo de uma medida, com valor inicial e valor alvo ("média pretendida") | Guarda a avaliação inicial |
| Valor inicial | Valor da avaliação que originou a meta | Imutável depois de criada |
| Valor alvo | Valor pretendido para a medida | Deve ser diferente do valor inicial |
| Progresso | Percentual de avanço da meta em direção ao alvo | Calculado por estratégia |
| Estado da meta | `ATIVA` ou `ATINGIDA` | `ATINGIDA` quando progresso ≥ 100 |
| Feedback | Comentário do avaliador sobre uma avaliação | Vinculado à avaliação, não ao aluno |
| Avaliador | Profissional que registra avaliações e feedbacks | Sem autenticação nesta versão |

## Regras de negócio

1. **Meta:** exige aluno, nome da medida, valor alvo > 0 e uma avaliação inicial do mesmo aluno com o mesmo nome de medida. O valor alvo não pode ser igual ao valor inicial.
2. **Progresso:** exige avaliação posterior (ID maior que a da base) da mesma medida e do mesmo aluno. Percentual = (valorAtual − valorInicial) / (valorAlvo − valorInicial) × 100, arredondado. Vale para metas de aumento e de redução.
3. **Estado:** `ATINGIDA` quando percentual ≥ 100. Se uma avaliação posterior regredir abaixo de 100, volta para `ATIVA`. **Essa escolha deve ser confirmada com o professor.**
4. **Avaliação:** aluno obrigatório, medida obrigatória, valor ≥ 0, data não futura.
5. **Feedback:** exige avaliação existente e texto entre 1 e 2000 caracteres.
6. **Alteração:** alterar o valor de uma avaliação já usada por meta ou progresso é bloqueado.
