package br.cesarfit.treino.integracao;

import static org.assertj.core.api.Assertions.assertThat;

import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.treino.domain.*;
import br.cesarfit.treino.infrastructure.MigracaoTreinoParaTabelasProprias;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** A migração copia instrutor, exercício e ficha do formato antigo (`registro`) para as tabelas do Treino. */
@SpringBootTest
class MigracaoTreinoTest {
    @Autowired MigracaoTreinoParaTabelasProprias migracao;
    @Autowired Repositorio repositorio;
    @Autowired JdbcTemplate jdbc;
    @Autowired FichaRepository fichas;
    @Autowired ExercicioRepository exercicios;
    @Autowired InstrutorRepository instrutores;

    Long alunoId;

    @AfterEach
    void limpar() {
        jdbc.update("DELETE FROM carga_realizada");
        jdbc.update("DELETE FROM exercicio_solicitado");
        jdbc.update("DELETE FROM solicitacao_ficha");
        jdbc.update("DELETE FROM execucao_treino");
        jdbc.update("DELETE FROM item_prescrito");
        jdbc.update("DELETE FROM ficha");
        jdbc.update("DELETE FROM exercicio");
        jdbc.update("DELETE FROM instrutor");
        if (alunoId != null) repositorio.deleteById(alunoId);
    }

    @Test
    void copiaOsDadosAntigosMantendoOsIdsERemoveAsLinhasAntigas() {
        alunoId = repositorio.save(new Registro("aluno", "João", 0, null, "ATIVO", "")).id;
        Registro instrutor = new Registro("instrutor", "Carlos Rodrigues", 0, null, "ATIVO", "");
        instrutor.campos.put("cref", "014892-G/PE");
        Long instrutorId = repositorio.save(instrutor).id;
        Registro rosca = new Registro("exercicio", "Rosca martelo", 0, null, "REGISTRADO", "");
        rosca.campos.put("musculo", "Bíceps");
        Long roscaId = repositorio.save(rosca).id;
        Registro ficha = new Registro("ficha", "Treino A", 0, alunoId, "VIGENTE", "");
        ficha.campos.put("instrutorId", instrutorId.toString());
        ficha.campos.put("objetivo", "Hipertrofia");
        ficha.campos.put("inicio", "2026-12-02");
        ficha.campos.put("duracao", "8");
        ficha.campos.put("validade", "2027-01-27");
        ficha.campos.put("exercicioIds", roscaId + ",999999");
        ficha.campos.put("divisao_" + roscaId, "A");
        ficha.campos.put("series_" + roscaId, "3");
        ficha.campos.put("repeticoes_" + roscaId, "12");
        ficha.campos.put("descansoSegundos_" + roscaId, "60");
        Long fichaId = repositorio.save(ficha).id;
        jdbc.update("DELETE FROM cargas_iniciais WHERE codigo = 'treino-tabelas-proprias-v1'");

        migracao.run();

        assertThat(instrutores.porId(instrutorId)).get().extracting(i -> i.cref().valor()).isEqualTo("014892-G/PE");
        assertThat(exercicios.porId(roscaId)).get().extracting(Exercicio::grupo).isEqualTo(GrupoMuscular.BICEPS);
        Ficha migrada = fichas.porId(fichaId).orElseThrow();
        assertThat(migrada.alunoId()).isEqualTo(alunoId);
        assertThat(migrada.instrutorId()).isEqualTo(instrutorId);
        assertThat(migrada.objetivo()).isEqualTo(Objetivo.HIPERTROFIA);
        assertThat(migrada.vigencia().validade()).isEqualTo(LocalDate.of(2027, 1, 27));
        assertThat(migrada.itens()).singleElement().satisfies(item -> {
            assertThat(item.exercicioId()).isEqualTo(roscaId);
            assertThat(item.repeticoes()).hasToString("12");
        });
        assertThat(repositorio.findByTipoOrderByIdAsc("ficha")).isEmpty();
        assertThat(repositorio.findByTipoOrderByIdAsc("exercicio")).isEmpty();
        assertThat(repositorio.findByTipoOrderByIdAsc("instrutor")).isEmpty();
    }
}
