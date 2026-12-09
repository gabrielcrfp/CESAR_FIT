package br.cesarfit.treino.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * Resumo para o aluno: treinos feitos na semana (a partir de segunda), data do último treino e a divisão
 * sugerida para hoje — a seguinte à última feita nas fichas vigentes, voltando ao início depois da última.
 * O aluno pode ter mais de uma ficha vigente (cada uma com divisões próprias); as divisões são somadas.
 */
public record ResumoDosTreinos(int naSemana, LocalDate ultimoTreino, Divisao proximaDivisao) {
    public static ResumoDosTreinos calcular(Ficha vigente, List<ExecucaoDeTreino> doAluno, LocalDate hoje) {
        return calcular(vigente == null ? List.of() : List.of(vigente), doAluno, hoje);
    }

    public static ResumoDosTreinos calcular(List<Ficha> vigentes, List<ExecucaoDeTreino> doAluno, LocalDate hoje) {
        LocalDate segunda = hoje.with(DayOfWeek.MONDAY);
        int naSemana = (int) doAluno.stream().filter(e -> !e.data().isBefore(segunda) && !e.data().isAfter(hoje)).count();
        LocalDate ultimo = doAluno.stream().map(ExecucaoDeTreino::data).max(LocalDate::compareTo).orElse(null);
        return new ResumoDosTreinos(naSemana, ultimo, proxima(vigentes, doAluno));
    }

    private static Divisao proxima(List<Ficha> vigentes, List<ExecucaoDeTreino> doAluno) {
        List<Divisao> divisoes = vigentes.stream().flatMap(f -> f.divisoes().stream()).distinct().sorted().toList();
        if (divisoes.isEmpty()) return null;
        java.util.Set<Long> ids = new java.util.HashSet<>();
        for (Ficha f : vigentes) ids.add(f.id());
        Divisao ultima = doAluno.stream()
                .filter(e -> ids.contains(e.fichaId()))
                .max((a, b) -> a.registradaEm().compareTo(b.registradaEm()))
                .map(ExecucaoDeTreino::divisao).orElse(null);
        if (ultima == null || !divisoes.contains(ultima)) return divisoes.get(0);
        return divisoes.get((divisoes.indexOf(ultima) + 1) % divisoes.size());
    }
}
