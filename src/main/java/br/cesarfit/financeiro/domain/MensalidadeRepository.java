package br.cesarfit.financeiro.domain;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface MensalidadeRepository {
    Mensalidade salvar(Mensalidade mensalidade);

    Optional<Mensalidade> porId(Long id);

    boolean existe(Long matriculaId, YearMonth competencia);

    List<Mensalidade> todas();

    List<Mensalidade> doAluno(Long alunoId);

    boolean existeDoAluno(Long alunoId);
}
