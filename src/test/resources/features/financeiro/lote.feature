# language: pt
Funcionalidade: Geração automática das próximas mensalidades
  Para não cadastrar a mensalidade de cada aluno uma por uma
  Como atendente do financeiro
  Quero que o sistema gere sozinho as mensalidades que vencem nos próximos 7 dias

  Contexto:
    Dado que "Ana" tem matrícula ativa no plano de R$ 99,90
    E que "Bruno" tem matrícula ativa no plano de R$ 129,90
    E que "Carla" tem matrícula ativa no plano de R$ 99,90

  Cenário: Gera a mensalidade de quem vence nos próximos dias
    Quando eu gero as próximas mensalidades
    Então o lote deve gerar 3 mensalidades
    E a mensalidade de "Bruno" deve vencer no dia da matrícula, com o valor "R$ 129,90"
    E nenhuma mensalidade gerada deve vencer antes de hoje nem depois de 7 dias

  Cenário: Rodar de novo não cobra em dobro
    Dado eu gero as próximas mensalidades
    Quando eu gero as próximas mensalidades
    Então o lote deve gerar 0 mensalidades
    E o lote deve pular 3 mensalidades que já existiam

  Cenário: Um aluno inativo é recusado sem impedir os demais
    Dado que "Carla" ficou inativo
    Quando eu gero as próximas mensalidades
    Então o lote deve gerar 2 mensalidades
    E o lote deve recusar "Carla" com o motivo "Aluno inativo não gera mensalidade"

  Cenário: Matrícula cancelada fica fora da geração
    Dado que a matrícula de "Bruno" foi cancelada
    Quando eu gero as próximas mensalidades
    Então o lote deve gerar 2 mensalidades
    E "Bruno" não deve ter mensalidade no lote

  Cenário: Quem renovou a matrícula é cobrado uma vez só
    Dado que "Ana" renovou a matrícula
    Quando eu gero as próximas mensalidades
    Então o lote deve gerar 3 mensalidades
    E "Ana" deve ter só uma mensalidade no lote

  Cenário: A rotina automática usa a mesma regra
    Quando a geração automática roda
    Então o lote deve gerar 3 mensalidades
    E nenhuma mensalidade gerada deve vencer antes de hoje nem depois de 7 dias
