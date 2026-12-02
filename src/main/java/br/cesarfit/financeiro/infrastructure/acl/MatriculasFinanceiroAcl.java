package br.cesarfit.financeiro.infrastructure.acl;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.VinculosDeAluno;
import br.cesarfit.financeiro.application.MatriculasPort;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Anticorruption layer: isola o financeiro do modelo genérico Registro de Matrículas.
 * Também impede excluir um aluno que já tem mensalidades (histórico financeiro).
 * As leituras rodam em transação só de leitura, para funcionar também fora de uma requisição (rotina diária).
 */
@Component
@Transactional(readOnly = true)
public class MatriculasFinanceiroAcl implements MatriculasPort, VinculosDeAluno {
    private final Repositorio registros;
    private final MensalidadeRepository mensalidades;

    public MatriculasFinanceiroAcl(Repositorio registros, MensalidadeRepository mensalidades) {
        this.registros = registros;
        this.mensalidades = mensalidades;
    }

    @Override
    public Optional<MatriculaInfo> matricula(Long matriculaId) {
        if (matriculaId == null) return Optional.empty();
        return registros.findById(matriculaId).filter(r -> "matricula".equals(r.tipo)).map(this::traduzir);
    }

    @Override
    public List<MatriculaInfo> matriculas() {
        return registros.findByTipoOrderByIdAsc("matricula").stream().map(this::traduzir).toList();
    }

    @Override
    public Optional<PlanoInfo> plano(Long planoId) {
        if (planoId == null) return Optional.empty();
        return registros.findById(planoId).filter(r -> "plano".equals(r.tipo)).map(MatriculasFinanceiroAcl::plano);
    }

    @Override
    public List<PlanoInfo> planos() {
        return registros.findByTipoOrderByIdAsc("plano").stream().map(MatriculasFinanceiroAcl::plano).toList();
    }

    private static PlanoInfo plano(Registro p) {
        return new PlanoInfo(p.id, p.nome, BigDecimal.valueOf(p.valor));
    }

    @Override
    public String cpfDoAluno(Long alunoId) {
        if (alunoId == null) return null;
        return registros.findById(alunoId).filter(r -> "aluno".equals(r.tipo)).map(r -> r.campos.get("cpf"))
                .orElse(null);
    }

    @Override
    public String nomeDoAluno(Long alunoId) {
        if (alunoId == null) return "-";
        return registros.findById(alunoId).filter(r -> "aluno".equals(r.tipo)).map(r -> r.nome).orElse("-");
    }

    private MatriculaInfo traduzir(Registro m) {
        Optional<Registro> aluno = registros.findById(m.referencia).filter(r -> "aluno".equals(r.tipo));
        Optional<Registro> registroDoPlano = Optional.ofNullable(m.campos.get("planoId")).flatMap(id -> {
            try {
                return registros.findById(Long.valueOf(id));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        });
        String plano = registroDoPlano.map(p -> p.nome).orElse("-");
        boolean ativo = aluno.map(a -> !"INATIVO".equals(a.estado)).orElse(false);
        return new MatriculaInfo(m.id, m.referencia, aluno.map(a -> a.nome).orElse(m.nome), plano,
                BigDecimal.valueOf(m.valor), m.estado, ativo, data(m.campos.get("dataCadastro")),
                registroDoPlano.map(p -> p.id).orElse(null), aluno.map(a -> a.campos.get("cpf")).orElse(null));
    }

    private static LocalDate data(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    @Override
    public boolean existemPara(Long alunoId) {
        return mensalidades.existeDoAluno(alunoId);
    }
}
