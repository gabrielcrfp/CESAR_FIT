package br.cesarfit.financeiro.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Porta para o contexto de Matrículas (ACL): o financeiro só lê aluno, plano e situação da matrícula. */
public interface MatriculasPort {

    record MatriculaInfo(Long matriculaId, Long alunoId, String alunoNome, String plano, BigDecimal valorDoPlano,
            String situacao, boolean alunoAtivo, LocalDate contratadaEm, Long planoId, String alunoCpf) {
    }

    record PlanoInfo(Long planoId, String nome, BigDecimal valor) {
    }

    Optional<MatriculaInfo> matricula(Long matriculaId);

    Optional<PlanoInfo> plano(Long planoId);

    List<PlanoInfo> planos();

    List<MatriculaInfo> matriculas();

    String nomeDoAluno(Long alunoId);

    String cpfDoAluno(Long alunoId);
}
