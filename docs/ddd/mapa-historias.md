# Mapa da história do usuário — Avaliação

Espinha dorsal (atividades): **Definir metas → Registrar avaliações → Acompanhar progresso → Dar feedback → Consultar**

| Atividade | História | Prioridade | Critério de aceite resumido | Onde está |
|---|---|---|---|---|
| Definir metas | Como avaliador, quero criar uma meta a partir de uma avaliação inicial para acompanhar o objetivo do aluno | Alta | Meta criada com estado `ATIVA` e progresso 0% | `CriarMeta`, `avaliacoes.html` |
| Definir metas | Como avaliador, quero ver o alvo e o valor inicial ao criar a meta | Média | Tela mostra os dois valores e a unidade | `avaliacoes.html` |
| Registrar avaliações | Como avaliador, quero registrar uma avaliação de medida do aluno | Alta | Avaliação salva; rejeitada se dados inválidos | `RegistrarAvaliacao`, `avaliacoes.html` |
| Acompanhar progresso | Como avaliador, quero registrar uma nova avaliação e ver o progresso da meta | Alta | Progresso recalculado e registrado no histórico | `RegistrarProgresso`, `avaliacoes.html` |
| Acompanhar progresso | Como avaliador, quero ver o estado da meta (ativa ou atingida) | Alta | Estado exibido e atualizado automaticamente | `Meta`, `avaliacoes.html` |
| Acompanhar progresso | Como avaliador, quero ver o histórico de progressos de uma meta | Média | Lista ordenada por data | `HistoricoProgressoIterator`, `avaliacoes.html` |
| Dar feedback | Como avaliador, quero registrar feedback sobre uma avaliação | Média | Feedback vinculado à avaliação | `RegistrarFeedback`, `avaliacoes.html` |
| Dar feedback | Como aluno, quero ver meus feedbacks e metas | Baixa | Aluno logado vê avaliações, feedbacks e metas na Minha área (aba Evolução) — **entregue** | `aluno.html` |
| Consultar | Como avaliador, quero listar as avaliações de um aluno | Média | Lista por medida e data | `ConsultarAvaliacoes`, `avaliacoes.html` |
