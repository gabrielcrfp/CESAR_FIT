# Mapa da história do usuário — Financeiro

Espinha dorsal (atividades): **Cobrar → Identificar atraso → Receber → Regularizar → Dar desconto → Controlar gastos → Consultar resultado**

| Atividade | História | Prioridade | Critério de aceite resumido | Onde está |
|---|---|---|---|---|
| Cobrar | Como financeiro, quero buscar um aluno pelo nome ou CPF e gerar uma mensalidade avulsa | Média | Busca entre matrículas ativas; recusada se aluno inativo ou competência repetida | `GerarMensalidade`, `financeiro.html` |
| Cobrar | Como academia, quero que as mensalidades que vencem nos próximos 7 dias sejam geradas sozinhas | Alta | Relatório com geradas, já existentes, de outro dia e recusadas; rodar de novo não duplica | `GerarProximasMensalidades`, `financeiro.html` |
| Cobrar | Como academia, quero que essa geração rode todo dia sem ninguém clicar | Média | Rotina diária às 06:00 usando a mesma regra | `GeracaoAutomaticaDeMensalidades` |
| Cobrar | Como financeiro, quero buscar mensalidades por nome ou CPF e trocar o plano do aluno a partir da próxima fatura | Média | Editar em todas as linhas, inclusive quitadas; as já geradas não mudam | `TrocarPlanoDaCobranca`, `financeiro.html` |
| Cobrar | Como financeiro, quero mudar o vencimento de uma mensalidade em aberto | Baixa | Vencida ou com pagamento é recusada; mesma competência | `AlterarMensalidade`, `financeiro.html` |
| Consultar | Como financeiro, quero ver o histórico do aluno: trocas de plano, mensalidades e pagamentos | Média | Botão Histórico; trocas com data, de e para | `ConsultarFinanceiro`, `financeiro.html` |
| Identificar atraso | Como financeiro, quero ver as mensalidades vencidas com dias de atraso, multa e juros | Alta | Lista da mais atrasada para a mais recente, com saldo de hoje | `ConsultarFinanceiro`, `financeiro.html` |
| Receber | Como financeiro, quero registrar um pagamento parcial | Alta | Saldo diminui; situação `PARCIAL`; encargos abatidos primeiro | `RegistrarPagamentoDeMensalidade` |
| Receber | Como financeiro, quero ser impedido de receber mais do que o saldo | Média | Mensagem com o valor pago e o saldo | `Mensalidade.pagar` |
| Regularizar | Como financeiro, quero quitar a mensalidade e ver o aluno em dia | Alta | Situação `QUITADA`; aluno `EM_DIA` sem outras vencidas | `Mensalidade.pagar`, `ConsultarFinanceiro` |
| Regularizar | Como professor, quero simular uma dívida e acompanhar todo o processo | Média | Gerar com vencimento no passado e ver encargos, pagamentos e quitação | `financeiro.html` (detalhes) |
| Dar desconto | Como gestor, quero cadastrar um cupom com percentual, validade e limite | Baixa | Código único em maiúsculas; 1% a 50% | `GerenciarCupons` |
| Dar desconto | Como financeiro, quero buscar o aluno pelo nome e aplicar um cupom numa mensalidade dele | Baixa | Mostra as mensalidades e por que alguma não aceita cupom; prévia do novo valor; vencida é recusada | `AplicarCupom`, `financeiro.html` (aba Cupons) |
| Dar desconto | Como financeiro, quero ver na busca que o aluno está pendente e ser impedido de dar cupom a ele | Média | Aluno com mensalidade vencida aparece como pendente; aplicar é recusado | `AplicarCupom`, `financeiro.html` (aba Cupons) |
| Dar desconto | Como gestor, quero alterar e excluir um cupom | Baixa | Desconto travado depois de usado; excluir só se nunca usado | `GerenciarCupons`, `financeiro.html` |
| Dar desconto | Como gestor, quero desativar um cupom | Baixa | Situação `DESATIVADO`; não aplica mais | `GerenciarCupons` |
| Controlar gastos | Como gestor, quero registrar despesas por categoria | Baixa | Valor > 0, data válida, fornecedor em manutenção | `GerenciarDespesas` |
| Controlar gastos | Como gestor, quero que despesas fixas e parcelas sejam lançadas sozinhas todo mês | Média | Todo mês ou por X meses; não duplica; parcelas terminam | `GerenciarDespesas`, `LancamentoAutomaticoDeDespesas` |
| Controlar gastos | Como gestor, quero informar o valor de água e luz quando a conta chegar | Baixa | Ficam "a lançar" com o último valor como referência | `GerenciarDespesas`, `financeiro.html` |
| Controlar gastos | Como gestor, quero buscar despesas por descrição, fornecedor ou categoria | Baixa | Filtro na lista do mês | `financeiro.html` |
| Controlar gastos | Como gestor, quero corrigir ou excluir uma despesa do mês | Baixa | Só no mês atual; mês anterior fica fechado | `GerenciarDespesas` |
| Consultar resultado | Como gestor, quero ver recebido, despesas e resultado do mês | Média | Resumo por categoria | `ConsultarFinanceiro`, `financeiro.html` |
