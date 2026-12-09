package br.cesarfit.aulas.domain;

import java.util.Collection;
import java.util.regex.Pattern;

/**
 * Serviço de domínio: regras que envolvem mais de uma aula ao mesmo tempo (choques de horário)
 * e a compatibilidade entre o instrutor e a modalidade.
 */
public final class GradeDeAulas {
    private static final Pattern SEPARADORES = Pattern.compile("\\s*(?:,|;|/|\\||\\se\\s)\\s*");

    private GradeDeAulas() {}

    /** O mesmo instrutor não dá duas aulas ao mesmo tempo, e a mesma sala não recebe duas aulas ao mesmo tempo. */
    public static void verificarChoques(Aula aula, Collection<Aula> outras) {
        for (Aula outra : outras) {
            if (outra.mesmaAula(aula) || !aula.sobrepoe(outra)) continue;
            if (aula.instrutorId().equals(outra.instrutorId())) {
                throw new RegraDeAulaViolada("O instrutor já tem outra aula nesse horário: " + outra.descricao());
            }
            if (aula.salaId().equals(outra.salaId())) {
                throw new RegraDeAulaViolada("A sala já está ocupada nesse horário: " + outra.descricao());
            }
        }
    }

    /** O aluno não pode ter reserva ativa (vaga ou fila) em duas aulas que acontecem ao mesmo tempo. */
    public static void verificarAgendaDoAluno(Aula aula, Long alunoId, String nomeAluno, Collection<Aula> outras) {
        for (Aula outra : outras) {
            if (outra.mesmaAula(aula) || !aula.sobrepoe(outra)) continue;
            if (outra.reservaAtivaDo(alunoId).isPresent()) {
                throw new RegraDeAulaViolada(Texto.limpo(nomeAluno) + " já tem reserva em outra aula nesse horário: "
                        + outra.descricao());
            }
        }
    }

    /**
     * O instrutor atende a modalidade quando uma das especialidades dele tem o mesmo nome dela,
     * sem diferenciar maiúsculas e acentos. Ex.: "Yoga, Pilates" atende "pilates".
     */
    public static boolean instrutorAtende(String especialidades, String modalidade) {
        String alvo = Texto.normalizar(modalidade);
        if (alvo.isEmpty()) return false;
        for (String especialidade : SEPARADORES.split(Texto.normalizar(especialidades))) {
            if (especialidade.equals(alvo)) return true;
        }
        return false;
    }
}
