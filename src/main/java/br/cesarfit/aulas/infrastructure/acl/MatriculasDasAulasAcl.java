package br.cesarfit.aulas.infrastructure.acl;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.VinculosDeAluno;
import br.cesarfit.aulas.application.AlunosDasAulas;
import br.cesarfit.aulas.application.Relogio;
import br.cesarfit.aulas.domain.Texto;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Camada anticorrupção: traduz aluno, matrícula e plano do contexto de Matrículas para o que Aulas precisa.
 * O plano dá direito a aulas coletivas quando tem o campo "permiteAulasColetivas" ou quando os
 * benefícios dele citam aulas coletivas (como os planos Completo e Premium).
 * Também impede excluir um aluno que tenha reservas.
 */
@Component
@Transactional(readOnly = true)
public class MatriculasDasAulasAcl implements AlunosDasAulas, VinculosDeAluno {
    private final Repositorio repositorio;
    private final Relogio relogio;

    public MatriculasDasAulasAcl(Repositorio repositorio, Relogio relogio) {
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    @Override
    public Optional<Aluno> porId(Long id) {
        if (id == null) return Optional.empty();
        return repositorio.findById(id).filter(r -> "aluno".equals(r.tipo)).map(this::traduzir);
    }

    private Aluno traduzir(Registro aluno) {
        LocalDate hoje = relogio.agora().toLocalDate();
        Optional<Registro> vigente = repositorio.findByTipoAndReferenciaOrderByIdAsc("matricula", aluno.id).stream()
                .filter(m -> vigente(m, hoje)).max(Comparator.comparing(m -> m.id));
        Optional<Registro> plano = vigente.flatMap(m -> {
            try {
                return repositorio.findById(Long.valueOf(Objects.toString(m.campos.get("planoId"), "")));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }).filter(p -> "plano".equals(p.tipo));
        return new Aluno(aluno.id, aluno.nome, !"INATIVO".equals(aluno.estado), vigente.isPresent(),
                plano.map(p -> p.nome).orElse(null), plano.map(MatriculasDasAulasAcl::incluiAulas).orElse(false));
    }

    static boolean incluiAulas(Registro plano) {
        String marcado = plano.campos.get("permiteAulasColetivas");
        if (marcado != null) return "true".equalsIgnoreCase(marcado.trim());
        return Texto.normalizar(plano.campos.get("descricao")).contains("aulas coletivas");
    }

    /** Mesma regra de Matrículas: ativa e dentro da vigência (a data final pode estar no fim do detalhe). */
    static boolean vigente(Registro matricula, LocalDate hoje) {
        if (!"ATIVA".equals(matricula.estado)) return false;
        String fim = matricula.campos.get("vigenciaAte");
        if (fim == null && matricula.detalhe != null && matricula.detalhe.length() >= 10) {
            fim = matricula.detalhe.substring(matricula.detalhe.length() - 10);
        }
        try {
            return fim == null || !hoje.isAfter(LocalDate.parse(fim));
        } catch (RuntimeException e) {
            return true;
        }
    }

    @Override
    public boolean existemPara(Long alunoId) {
        String id = String.valueOf(alunoId);
        return repositorio.findByTipoOrderByIdAsc("reserva").stream()
                .anyMatch(r -> id.equals(r.campos.get("alunoId")) || id.equals(r.detalhe));
    }
}
