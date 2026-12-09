# Mapa de histórias — Manutenção

| Atividade | História | Funcionalidade |
|---|---|---|
| Cadastrar equipamentos | Como gestor, quero cadastrar, editar e excluir equipamentos com patrimônio único, para saber o que a academia tem. | Cadastro de equipamentos (baixa) |
| Relatar problemas | Como funcionário, quero registrar um defeito com gravidade, para que a manutenção saiba o que consertar. | Registro de defeitos (baixa) |
| Tratar a manutenção | Como gestor, quero abrir uma ordem a partir do defeito, com responsável e prioridade, e o equipamento ser bloqueado. | Ordens de manutenção (média) |
| | Como técnico, quero iniciar a ordem e registrar intervenções, para guardar o histórico. | Ordens de manutenção (média) |
| | Como gestor, quero concluir a ordem e o equipamento ser liberado e o defeito resolvido. | Ordens de manutenção (média) |

Cenários BDD: [`manutencao.feature`](../../../src/test/resources/features/manutencao/manutencao.feature).
