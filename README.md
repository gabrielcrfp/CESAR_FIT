# CESARFIT 2.0 — protótipo funcional inicial
Java 17+, Maven, Spring Boot, JPA e H2 em arquivo. Execute `mvn spring-boot:run` nesta pasta e abra http://localhost:8081. Não substitui o projeto original. Sem autenticação; somente demonstração local.

## Divisão proposta (não validada pelo professor)
1. Matrículas: contratação/renovação (média: valida aluno/plano e muda estado); cadastro de alunos e planos (baixas).
2. Financeiro: regularização (média: multa, pagamento parcial, saldo e quitação); cupons e despesas (baixas).
3. Aulas: reserva (média: matrícula, capacidade, duplicidade, fila e promoção); modalidades e salas (baixas).
4. Treino: ficha (média pretendida: seleção por objetivo e aprovação); exercícios e execução (baixas).
5. Avaliação: metas (média pretendida: cálculo de progresso e estado); avaliação e feedback (baixas).
6. Manutenção: ordem (média: bloqueio, conclusão e liberação); equipamentos e defeitos (baixas).

## Demonstração
Cadastre aluno e plano; use os IDs exibidos para contratar matrícula. Cadastre modalidade e crie aula com capacidade 1; matricule dois alunos, reserve para ambos, cancele a primeira reserva e confira a promoção. Abra dívida e faça pagamentos parciais. Cadastre exercício com objetivo no campo adicional e gere ficha com o mesmo objetivo. Crie meta e registre progresso. Cadastre equipamento, registre defeito, abra ordem e conclua.

## Limitações e requisitos pendentes
Este é um protótipo inicial gerado com IA, não uma entrega final validada. Não foi compilado ou executado no ambiente de geração. Modelo genérico de persistência e interface genérica; faltam autenticação, edição de cadastros, regras completas de datas, descontos, restrições físicas, vínculo entre avaliação e meta, documentação DDD/CML, mapa de histórias, protótipos formais, quatro padrões explícitos, testes BDD/Cucumber e publicação no GitHub. A arquitetura limpa integral não está demonstrada. A classificação depende do professor. Entregar as interações reais com IA conforme PDF; não declarar ausência de IA.
