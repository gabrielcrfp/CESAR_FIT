package br.cesarfit.avaliacao.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.cesarfit.Operacoes;
import br.cesarfit.Registro;
import br.cesarfit.Repositorio;
import br.cesarfit.avaliacao.application.ConsultarAvaliacoes;
import br.cesarfit.avaliacao.application.ConsultarMetas;
import br.cesarfit.avaliacao.domain.EstadoMeta;
import br.cesarfit.avaliacao.domain.Feedback;
import br.cesarfit.avaliacao.infrastructure.migracao.MigracaoRegistrosLegados;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:integracao;DB_CLOSE_DELAY=-1")
class AvaliacaoIntegracaoTest {
    @Autowired TestRestTemplate http;
    @Autowired JdbcTemplate jdbc;
    @Autowired Repositorio registros;
    @Autowired Operacoes operacoes;
    @Autowired MigracaoRegistrosLegados migracao;
    @Autowired ConsultarAvaliacoes consultarAvaliacoes;
    @Autowired ConsultarMetas consultarMetas;

    Long alunoId;

    @BeforeEach
    void preparar() {
        JdbcTestUtils.deleteFromTables(jdbc, "progresso_meta", "meta_avaliacao", "feedback", "avaliacao",
                "registro_campos", "registro");
        alunoId = legado("aluno", "Ana", 0, null, "");
    }

    @Test
    void fluxoRestCompleto() {
        Integer base = (Integer) avaliar(80).get("id");
        Map<?, ?> meta = post("/api/metas", Map.of("alunoId", alunoId, "medida", "Peso", "valorAlvo", 70,
                "avaliacaoInicialId", base)).getBody();
        assertThat(meta.get("estado")).isEqualTo("ATIVA");
        String progressos = "/api/metas/" + meta.get("id") + "/progressos";

        Map<?, ?> atingida = post(progressos, Map.of("avaliacaoId", avaliar(70).get("id"))).getBody();
        assertThat(((Map<?, ?>) atingida.get("meta")).get("estado")).isEqualTo("ATINGIDA");
        assertThat(atingida.get("alerta")).isNull();
        assertThat((String) atingida.get("sugestao")).startsWith("Meta atingida!");

        Map<?, ?> regressao = post(progressos, Map.of("avaliacaoId", avaliar(78).get("id"))).getBody();
        assertThat(((Map<?, ?>) regressao.get("meta")).get("estado")).isEqualTo("ATIVA");
        assertThat(regressao.get("sugestao")).isNull();
        assertThat(((Map<?, ?>) regressao.get("meta")).get("historico")).asList().hasSize(2);
        assertThat(regressao.get("alerta")).isEqualTo("Alerta: o progresso caiu de 100% para 20%");

        assertThat(post("/api/avaliacoes/" + base + "/feedbacks", Map.of("texto", "Bom"))
                .getStatusCode().value()).isEqualTo(200);
        assertThat(http.getForObject("/api/alunos/" + alunoId + "/avaliacoes", List.class)).hasSize(3);
        assertThat(http.getForObject("/api/alunos/" + alunoId + "/metas", List.class)).hasSize(1);

        Long metaId = ((Number) meta.get("id")).longValue();
        var historico = consultarMetas.historico(metaId);
        assertThat(historico.next().progresso().percentual()).isEqualTo(100);
        assertThat(historico.next().progresso().percentual()).isEqualTo(20);
        assertThat(historico.hasNext()).isFalse();
        assertThat(consultarMetas.retirarSugestao(metaId)).isEmpty();
    }

    @Test
    void erroDeNegocioVira400() {
        ResponseEntity<Map> futura = post("/api/avaliacoes", Map.of("alunoId", alunoId, "medida", "Peso",
                "unidade", "kg", "valor", 80, "data", LocalDate.now().plusDays(1).toString()));
        assertThat(futura.getStatusCode().value()).isEqualTo(400);
        assertThat(futura.getBody()).containsKey("erro");
        assertThat(post("/api/avaliacoes", Map.of("alunoId", alunoId, "medida", "Peso", "unidade", "kg",
                "data", LocalDate.now().toString())).getStatusCode().value()).isEqualTo(400);
        assertThat(post("/api/avaliacoes", Map.of("alunoId", 999999, "medida", "Peso", "unidade", "kg",
                "valor", 80, "data", LocalDate.now().toString())).getBody().get("erro")).isEqualTo("Aluno não encontrado");
    }

    @Test
    void tiposMigradosSaemDoFluxoGenerico() {
        Long antiga = legado("avaliacao", "Peso", 80, alunoId, "");
        for (String tipo : List.of("avaliacao", "feedback", "meta", "progresso")) {
            assertThatThrownBy(() -> operacoes.salvar(tipo, "x", 1, alunoId, "1", Map.of()))
                    .hasMessage("Operação desconhecida");
        }
        assertThatThrownBy(() -> operacoes.editar(antiga, "Peso", 90, alunoId, "", Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(http.getForObject("/api", String.class)).doesNotContain("\"avaliacao\"");
    }

    @Test
    void alunoComAvaliacaoNaoPodeSerExcluido() {
        avaliar(80);
        assertThatThrownBy(() -> operacoes.excluir(alunoId)).hasMessageContaining("exclusão bloqueada");
        Long semVinculo = legado("aluno", "Bia", 0, null, "");
        operacoes.excluir(semVinculo);
        assertThat(registros.existsById(semVinculo)).isFalse();
    }

    @Test
    void migraRegistrosAntigosUmaUnicaVez() throws Exception {
        legado("feedback", "Anterior a qualquer avaliação", 0, alunoId, "");
        Long base = legado("avaliacao", "Peso", 80, alunoId, "");
        legado("feedback", "Manter", 0, alunoId, "");
        Long nova = legado("avaliacao", "Peso", 75, alunoId, "");
        Long meta = legado("meta", "Peso", 70, alunoId, base + "|80.0|50");
        legado("meta", "Antiga", 70, alunoId, "");
        legado("progresso", "Peso", 75, meta, "Avaliação " + nova + " | 50%");
        jdbc.update("DELETE FROM cargas_iniciais WHERE codigo = 'avaliacao-tabelas-dedicadas-v1'");

        migracao.run();
        migracao.run();

        var avaliacoes = consultarAvaliacoes.doAluno(alunoId);
        assertThat(avaliacoes).extracting(a -> a.valor().quantia()).containsExactlyInAnyOrder(80.0, 75.0);
        var inicial = avaliacoes.stream().filter(a -> a.valor().quantia() == 80).findFirst().orElseThrow();
        assertThat(inicial.feedbacks()).extracting(Feedback::texto).containsExactly("Manter");
        assertThat(consultarMetas.doAluno(alunoId)).singleElement().satisfies(m -> {
            assertThat(m.avaliacaoInicialId()).isEqualTo(inicial.id());
            assertThat(m.estado()).isEqualTo(EstadoMeta.ATIVA);
            assertThat(m.progresso().percentual()).isEqualTo(50);
            assertThat(m.historico()).hasSize(1);
        });
        assertThat(registros.findByTipoOrderByIdAsc("avaliacao")).hasSize(2);
    }

    private Map<?, ?> avaliar(double valor) {
        return post("/api/avaliacoes", Map.of("alunoId", alunoId, "medida", "Peso", "unidade", "kg",
                "valor", valor, "data", LocalDate.now().toString())).getBody();
    }

    private ResponseEntity<Map> post(String caminho, Object corpo) {
        return http.postForEntity(caminho, corpo, Map.class);
    }

    private Long legado(String tipo, String nome, double valor, Long referencia, String detalhe) {
        return registros.save(new Registro(tipo, nome, valor, referencia, "REGISTRADO", detalhe)).id;
    }
}
