package br.cesarfit.treino.web;

import br.cesarfit.treino.application.ConsultarTreino;
import br.cesarfit.treino.application.ConsultarTreinosDoAluno;
import br.cesarfit.treino.domain.*;
import java.util.*;

/**
 * Converte o resultado das consultas no formato de listagem usado pela tela
 * (id, tipo, nome, estado, referencia, detalhe e campos chave-valor).
 */
final class TreinoApresentacao {
    record Item(Long id, String tipo, String nome, String estado, Long referencia, String detalhe,
            Map<String, String> campos) {}

    private TreinoApresentacao() {}

    static Item exercicio(ConsultarTreino.ExercicioConsultado consulta) {
        Exercicio e = consulta.exercicio();
        Map<String, String> c = new LinkedHashMap<>();
        definir(c, "musculo", e.grupo() == null ? null : e.grupo().rotulo());
        definir(c, "equipamentoId", e.equipamentoId());
        if (consulta.equipamentoEmManutencao()) c.put("emManutencao", "true");
        if (e.demonstracao() != null) {
            c.put("demonstracao", e.demonstracao().caminho());
            if (e.demonstracao().doCatalogo()) c.put("demonstracaoCatalogo", "true");
        }
        return new Item(e.id(), "exercicio", e.nome(), "REGISTRADO", null, e.detalhes() == null ? "" : e.detalhes(), c);
    }

    record Registro(Long id, Long fichaId, String divisao, String data, String observacao, List<Feito> itens) {}
    record Feito(Long exercicioId, Double carga) {}
    record Resumo(int naSemana, String ultimoTreino, String proximaDivisao) {}
    record TreinosDoAluno(Resumo resumo, List<Registro> registros) {}

    static TreinosDoAluno treinosDoAluno(ConsultarTreinosDoAluno.Consulta consulta) {
        ResumoDosTreinos r = consulta.resumo();
        Resumo resumo = new Resumo(r.naSemana(), r.ultimoTreino() == null ? null : r.ultimoTreino().toString(),
                r.proximaDivisao() == null ? null : r.proximaDivisao().name());
        return new TreinosDoAluno(resumo, consulta.execucoes().stream().map(TreinoApresentacao::registro).toList());
    }

    static Registro registro(ExecucaoDeTreino e) {
        return new Registro(e.id(), e.fichaId(), e.divisao().name(), e.data().toString(), e.observacao(),
                e.cargas().stream().map(c -> new Feito(c.exercicioId(), c.carga())).toList());
    }

    /**
     * Pedido de ficha no formato de listagem; os exercícios usam as mesmas chaves da ficha
     * (exercicioIds, divisao_<id>) para a tela montar a ficha a partir dele.
     */
    static Item solicitacao(SolicitacaoDeFicha s) {
        Map<String, String> c = new LinkedHashMap<>();
        definir(c, "instrutorId", s.instrutorId());
        definir(c, "objetivo", s.objetivo().rotulo());
        definir(c, "criadaEm", s.criadaEm().toLocalDate());
        definir(c, "respondidaEm", s.respondidaEm() == null ? null : s.respondidaEm().toLocalDate());
        definir(c, "resposta", s.resposta());
        definir(c, "fichaId", s.fichaId());
        List<String> ids = new ArrayList<>();
        for (ExercicioSolicitado e : s.exercicios()) {
            ids.add(String.valueOf(e.exercicioId()));
            definir(c, "divisao_" + e.exercicioId(), e.divisao());
        }
        c.put("exercicioIds", String.join(",", ids));
        return new Item(s.id(), "solicitacao", "Pedido de treino", s.estado().name(), s.alunoId(),
                s.mensagem() == null ? "" : s.mensagem(), c);
    }

    static Item instrutor(Instrutor i) {
        Map<String, String> c = new LinkedHashMap<>();
        String situacao = i.ativo() ? "ATIVO" : "INATIVO";
        definir(c, "cref", i.cref() == null ? null : i.cref().valor());
        definir(c, "especialidade", i.especialidade());
        definir(c, "telefone", i.telefone());
        c.put("situacao", situacao);
        return new Item(i.id(), "instrutor", i.nome(), situacao, null, "", c);
    }

    static Item ficha(ConsultarTreino.FichaConsultada consulta) {
        Ficha f = consulta.ficha();
        Map<String, String> c = new LinkedHashMap<>();
        definir(c, "instrutorId", f.instrutorId());
        definir(c, "objetivo", f.objetivo() == null ? null : f.objetivo().rotulo());
        definir(c, "observacoes", f.observacoes());
        if (f.vigencia() != null) {
            definir(c, "inicio", f.vigencia().inicio());
            definir(c, "duracao", f.vigencia().duracao().codigo());
            definir(c, "validade", f.vigencia().validade());
        }
        List<String> ids = new ArrayList<>();
        for (ItemPrescrito item : f.itens()) {
            Long id = item.exercicioId();
            ids.add(String.valueOf(id));
            definir(c, "divisao_" + id, item.divisao());
            if (item.porDuracao()) definir(c, "duracaoMinutos_" + id, item.duracaoMinutos());
            else definir(c, "series_" + id, item.series());
            definir(c, "repeticoes_" + id, item.repeticoes());
            definir(c, "descansoSegundos_" + id, item.descansoSegundos());
            definir(c, "carga_" + id, item.carga() == null ? null
                    : item.carga() == Math.floor(item.carga()) ? String.valueOf(item.carga().longValue()) : String.valueOf(item.carga()));
            definir(c, "obs_" + id, item.observacao());
        }
        c.put("exercicioIds", String.join(",", ids));
        definir(c, "ultimoTreino", consulta.ultimoTreino());
        String estado = consulta.vencida() ? "VENCIDA" : f.estado().name();
        return new Item(f.id(), "ficha", f.titulo(), estado, f.alunoId(), f.resumo(), c);
    }

    private static void definir(Map<String, String> campos, String chave, Object valor) {
        if (valor != null && !valor.toString().isBlank()) campos.put(chave, valor.toString());
    }
}
