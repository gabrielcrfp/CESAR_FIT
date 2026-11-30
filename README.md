# CESARFIT 2.0 — protótipo funcional inicial
Java 17+, Maven, Spring Boot, JPA e H2 em arquivo. Execute `mvn spring-boot:run` nesta pasta e abra http://localhost:8081. Não substitui o projeto original. Sem autenticação; somente demonstração local.

## Divisão proposta (não validada pelo professor)
1. Matrículas: contratação/renovação (média: valida aluno/plano e muda estado); cadastro de alunos e planos (baixas).
2. Financeiro: regularização (média: multa, pagamento parcial, saldo e quitação); cupons e despesas (baixas).
3. Aulas: reserva (média: matrícula, capacidade, duplicidade, fila e promoção); modalidades e salas (baixas).
4. Treino: ficha prescrita manualmente por exercício, com seleção compatível ao nível, parâmetros individuais e aprovação (média); cadastro de exercícios e registro de execução vinculada à ficha (baixas).
5. Avaliação: metas (média pretendida: cálculo de progresso e estado); avaliação e feedback (baixas).
6. Manutenção: ordem (média: bloqueio, conclusão e liberação); equipamentos e defeitos (baixas).

## Demonstração
Cadastre aluno (incluindo nível de treino) e plano; use os IDs exibidos para contratar matrícula. Cadastre exercícios com grupo muscular e nível. Ao gerar uma ficha, selecione os exercícios compatíveis com o nível do aluno e defina séries, repetições e descanso para cada um; aprove a ficha e registre a execução por exercício. Para os demais módulos, cadastre modalidade e crie aula com capacidade 1; matricule dois alunos, reserve para ambos, cancele a primeira reserva e confira a promoção. Abra dívida e faça pagamentos parciais. Crie meta e registre progresso. Cadastre equipamento, registre defeito, abra ordem e conclua.

## Limitações e requisitos pendentes
Este é um protótipo, não uma entrega final validada pelo professor. A persistência usa um modelo genérico e ainda faltam autenticação, regras completas de datas e descontos, vínculo entre avaliação e meta, documentação DDD/CML, mapa de histórias, protótipos formais, quatro padrões explícitos, testes BDD/Cucumber e publicação no GitHub. A arquitetura limpa integral não está demonstrada. A classificação das funcionalidades depende do professor.
