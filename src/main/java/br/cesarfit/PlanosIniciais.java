package br.cesarfit;

import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Roda antes das migrações dos módulos, que dependem dos ajustes feitos aqui. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class PlanosIniciais implements CommandLineRunner {
    private static final String CARGA = "planos-iniciais-v1";
    private final JdbcTemplate jdbc;
    private final Repositorio repositorio;

    PlanosIniciais(JdbcTemplate jdbc, Repositorio repositorio) {
        this.jdbc = jdbc;
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        jdbc.execute("CREATE TABLE IF NOT EXISTS cargas_iniciais (codigo VARCHAR(80) PRIMARY KEY)");
        if (registrarCarga(CARGA)) {
            incluir("Essencial", 99.90, "Musculação e cardio na unidade de matrícula.");
            incluir("Completo", 129.90, "Musculação, cardio e aulas coletivas na unidade de matrícula.");
            incluir("Premium", 159.90, "Aulas coletivas, acesso a todas as unidades e até 5 visitas de convidados por mês.");
        }
        if (registrarCarga("beneficio-convidados-premium-v1")) {
            repositorio.findByTipoOrderByIdAsc("plano").stream()
                    .filter(plano -> "Premium".equalsIgnoreCase(plano.nome.strip()))
                    .forEach(plano -> plano.campos.put("permiteConvidados", "true"));
        }
        if (registrarCarga("fichas-aprovadas-na-geracao-v1")) {
            repositorio.findByTipoOrderByIdAsc("ficha").stream()
                    .filter(ficha -> "PENDENTE".equals(ficha.estado))
                    .forEach(ficha -> ficha.estado = "APROVADA");
        }
        if (registrarCarga("fichas-vigencia-v1")) {
            Map<Long, Registro> vigentePorAluno = new java.util.HashMap<>();
            for (Registro ficha : repositorio.findByTipoOrderByIdAsc("ficha")) {
                Registro anterior = vigentePorAluno.put(ficha.referencia, ficha);
                if (anterior != null) anterior.estado = "SUBSTITUIDA";
                ficha.estado = "VIGENTE";
            }
        }
        if (registrarCarga("instrutores-situacao-v1")) {
            repositorio.findByTipoOrderByIdAsc("instrutor").stream()
                    .filter(instrutor -> !"INATIVO".equals(instrutor.estado))
                    .forEach(instrutor -> {
                        instrutor.estado = "ATIVO";
                        instrutor.campos.put("situacao", "ATIVO");
                    });
        }
    }

    private boolean registrarCarga(String codigo) {
        Integer aplicado = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cargas_iniciais WHERE codigo = ?", Integer.class, codigo);
        if (Integer.valueOf(1).equals(aplicado)) return false;
        jdbc.update("INSERT INTO cargas_iniciais (codigo) VALUES (?)", codigo);
        return true;
    }

    private void incluir(String nome, double mensalidade, String beneficios) {
        boolean existe = repositorio.findByTipoOrderByIdAsc("plano").stream()
                .anyMatch(plano -> nome.equalsIgnoreCase(plano.nome));
        if (existe) return;

        Registro plano = new Registro("plano", nome, mensalidade, null, "REGISTRADO", "");
        plano.campos.putAll(Map.of("duracao", "30", "descricao", beneficios));
        repositorio.save(plano);
    }
}