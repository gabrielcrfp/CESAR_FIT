# Glossário — Linguagem onipresente do FinanceiroContext

| Termo | Definição | Observação |
|---|---|---|
| Matrícula | Vínculo do aluno com um plano | Vem de outro contexto; o Financeiro só lê |
| Mensalidade | Cobrança de uma matrícula em uma competência | Uma por matrícula e competência |
| Competência | Mês de referência da mensalidade (`AAAA-MM`) | O vencimento deve cair dentro dela |
| Vencimento | Último dia para pagar sem encargos | A partir do dia seguinte a mensalidade está vencida |
| Valor original | Valor do plano no momento em que a mensalidade foi gerada | Não muda depois |
| Principal em aberto | Parte do valor original (menos desconto) ainda não paga | Base de cálculo da multa e dos juros |
| Multa | 2% sobre o principal em aberto, cobrada uma única vez | Lançada no primeiro cálculo após o vencimento |
| Juros de mora | 1% ao mês, proporcional aos dias de atraso (mês de 30 dias) | Correm sobre o principal em aberto |
| Encargos | Multa + juros ainda não pagos | São abatidos antes do principal |
| Saldo devedor | Principal em aberto + encargos na data da consulta | Recalculado a cada consulta |
| Pagamento parcial | Pagamento menor que o saldo devedor | Mensalidade fica `PARCIAL` |
| Quitação | Pagamento que zera o saldo devedor | Mensalidade fica `QUITADA` |
| Regularização | Processo de levar o aluno de `INADIMPLENTE` para `EM_DIA` | Termina quando nenhuma mensalidade dele está vencida |
| Cupom | Código de desconto percentual com validade e limite de usos | Ex.: `BEMVINDO10` |
| Despesa | Gasto da academia em uma data, com categoria | Entra no resultado do mês |
| Competência fechada | Mês anterior ao atual, para despesas | Não aceita alteração nem exclusão |
| Geração automática | Geração das mensalidades que vencem nos próximos 7 dias para todas as matrículas ativas | Rotina diária às 06:00 e botão "Gerar agora" |
| Plano de cobrança | Plano que o financeiro cobra de uma matrícula a partir da próxima fatura, depois de uma troca | Não altera a matrícula; guarda o histórico de trocas |
| Histórico do aluno | Plano das próximas faturas, trocas de plano, mensalidades e pagamentos de um aluno | Botão Histórico em cada mensalidade |
| Mensalidade avulsa | Mensalidade gerada à mão para um aluno escolhido pelo nome ou CPF | Aluno que entrou depois da geração ou simulação de dívida |
| Dia de vencimento | Dia do mês da contratação da matrícula; em mês mais curto, o último dia | Sem data conhecida, dia 10 |
| Despesa que se repete | Despesa lançada todo mês (sem prazo) ou por X meses (parcelas) | Valor fixo é lançado sozinho; valor variável espera o valor da conta |
| Resultado do mês | Recebido no mês − despesas do mês | Pode ser negativo |

## Situações

- **Mensalidade:** `EM_ABERTO` (no prazo, sem pagamento), `VENCIDA` (passou do vencimento, sem pagamento), `PARCIAL` (já recebeu parte), `QUITADA` (saldo zero).
- **Aluno:** `EM_DIA`, `INADIMPLENTE` (tem mensalidade vencida com saldo), `SEM_MENSALIDADES`.
- **Cupom:** `ATIVO`, `EXPIRADO` (passou da validade), `ESGOTADO` (atingiu o limite de usos), `DESATIVADO`.

## Regras de negócio

### Regularização de mensalidades em atraso (média)
1. **Geração:** exige matrícula existente, não cancelada, e aluno ativo. O valor vem do plano. Só uma mensalidade por matrícula e competência, e no máximo até o próximo mês.
2. **Identificação do atraso:** a mensalidade está vencida quando a data de hoje é posterior ao vencimento e ainda há saldo. A lista de vencidas vem da mais atrasada para a mais recente.
3. **Encargos:** multa de 2% (uma única vez) e juros de 1% ao mês proporcionais aos dias, sempre sobre o principal em aberto. Arredondamento em centavos (meia para cima) só no fim de cada cálculo.
4. **Pagamento:** valor maior que zero e nunca maior que o saldo devedor. A data não pode ser futura nem anterior ao último pagamento. O valor abate primeiro os encargos e depois o principal.
5. **Saldo:** depois de cada pagamento, o saldo é atualizado e guardado no histórico (data, valor, quanto foi para encargos, quanto foi para o principal, saldo após).
6. **Quitação:** com saldo zero a mensalidade fica `QUITADA` e não aceita mais pagamentos. Se o aluno não tiver outra vencida, volta a ficar `EM_DIA`.
7. **Integração:** aluno com mensalidades não pode ser excluído no cadastro de alunos.
8. **Geração automática:** todo dia às 06:00 o sistema gera as mensalidades que vencem de hoje até 7 dias depois, para todas as matrículas `ATIVAS` (renovada, vencida ou cancelada ficam de fora, para não cobrar em dobro). O botão "Gerar agora" faz o mesmo na hora.
9. **Sem duplicidade e sem parar:** quem já tem a mensalidade daquela competência é pulado, então rodar de novo não duplica e um dia sem execução é compensado no dia seguinte. Uma recusa (aluno inativo) não impede as demais e aparece com o motivo.
10. **Vencimento:** o dia da contratação, ajustado ao último dia nos meses mais curtos. Como a janela começa hoje, nenhuma mensalidade gerada automaticamente nasce vencida.
11. **Mensalidade avulsa:** o aluno é buscado pelo nome ou CPF entre as matrículas ativas; serve para quem entrou depois da geração ou para simular uma dívida com vencimento no passado.
12. **Edição:** o botão Editar aparece em todas as mensalidades, inclusive quitadas. A **troca de plano** vale a partir da próxima fatura: o financeiro passa a cobrar o novo plano daquela matrícula (plano de cobrança), as mensalidades já geradas não mudam e a matrícula não é alterada; só matrícula ativa troca, e não para o plano que já é cobrado. Cada troca fica registrada (data, plano anterior e novo) e cada mensalidade guarda o plano com que foi gerada. O **vencimento** só muda em mensalidade em aberto (no prazo e sem pagamento), na mesma competência e nunca antes de hoje.

### Cadastro de cupons de desconto (baixa)
13. Código de 4 a 20 letras ou números, sem espaços, gravado em maiúsculas e único.
14. Desconto de 1% a 50%; validade hoje ou futura; limite de usos de pelo menos 1.
15. O cupom só é aplicado em mensalidade no prazo, sem pagamentos e sem outro cupom. Cupom expirado, esgotado ou desativado é recusado com o motivo. Na tela, o cupom é aplicado na aba Cupons, buscando o aluno pelo nome. Aluno com qualquer mensalidade vencida não usa cupom até regularizar; na busca ele aparece como pendente.
16. Cupom pode ser alterado (validade, limite e, se nunca usado, desconto; o limite não fica abaixo dos usos) e excluído só se nunca foi usado; o usado é desativado para manter o histórico.

### Registro de despesas (baixa)
17. Descrição de 3 a 120 caracteres, valor maior que zero, categoria obrigatória.
18. Data não futura, no mês atual ou no anterior. Manutenção exige fornecedor.
19. Mesma descrição, valor e data já lançados é considerado duplicado.
20. Só despesas do mês atual podem ser alteradas ou excluídas.
21. Uma despesa pode se repetir todo mês ou por 2 a 60 meses (parcelas), a partir do mês e do dia da primeira. Com valor fixo, a rotina diária a lança sozinha quando o dia chega; com valor variável (água, luz), ela fica a lançar até alguém informar o valor. Não lança duas vezes no mesmo mês, parcelas param no prazo e a repetição pode ser encerrada.
