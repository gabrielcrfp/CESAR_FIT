package br.cesarfit.treino.infrastructure;

import br.cesarfit.treino.domain.Demonstracao;
import br.cesarfit.treino.domain.Exercicio;
import br.cesarfit.treino.domain.ExercicioRepository;
import br.cesarfit.treino.domain.GrupoMuscular;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Catálogo inicial: na primeira execução cadastra os exercícios mais comuns, cada um com a animação
 * de execução. Roda uma única vez (marcada em `cargas_iniciais`): o que a gestão excluir depois não volta.
 * Exercícios com nome já cadastrado são mantidos como estão. Os equipamentos são associados depois pela gestão.
 * Animações: © Gym visual — https://gymvisual.com/ (180×180, via hasaneyldrm/exercises-dataset).
 */
@Component
public class CatalogoInicialDeExercicios {
    private static final String CARGA = "treino-catalogo-inicial-v1";

    record Modelo(String arquivo, String nome, String grupo, String detalhes) {}

    static final List<Modelo> CATALOGO = List.of(
        new Modelo("supino-reto", "Supino reto com barra", "PEITORAL", "Desça a barra até o meio do peito e empurre até estender os braços, sem tirar o quadril do banco."),
        new Modelo("supino-inclinado", "Supino inclinado com halteres", "PEITORAL", "Banco a 30-45°. Desça os halteres ao lado do peito e empurre para cima, aproximando-os no alto."),
        new Modelo("crucifixo", "Crucifixo com halteres", "PEITORAL", "Cotovelos levemente flexionados; abra os braços até sentir o peito alongar e feche em arco."),
        new Modelo("voador", "Voador (crucifixo na máquina)", "PEITORAL", "Costas apoiadas; feche os braços à frente do peito e volte devagar, sem deixar o peso bater."),
        new Modelo("crossover", "Crossover", "PEITORAL", "Polias altas; puxe os cabos em arco até cruzar as mãos à frente do corpo, tronco levemente inclinado."),
        new Modelo("flexao", "Flexão de braço", "PEITORAL", "Corpo alinhado da cabeça aos pés; desça o peito até perto do chão e empurre de volta."),
        new Modelo("puxada-frontal", "Puxada frontal", "COSTAS", "Puxe a barra até a parte de cima do peito levando os cotovelos para baixo; suba controlando."),
        new Modelo("remada-curvada", "Remada curvada com barra", "COSTAS", "Tronco inclinado e coluna neutra; puxe a barra até o abdômen, juntando as escápulas."),
        new Modelo("remada-baixa", "Remada baixa no cabo", "COSTAS", "Sentado, coluna ereta; puxe o triângulo até o abdômen e estenda os braços sem curvar as costas."),
        new Modelo("barra-fixa", "Barra fixa", "COSTAS", "Pegada pronada; puxe o corpo até o queixo passar a barra e desça até estender os braços."),
        new Modelo("remada-maquina", "Remada na máquina", "COSTAS", "Peito apoiado; puxe as alças levando os cotovelos para trás e volte devagar."),
        new Modelo("agachamento", "Agachamento livre", "QUADRICEPS", "Barra nas costas, pés na largura dos ombros; desça com o quadril para trás mantendo os joelhos alinhados aos pés."),
        new Modelo("leg-press", "Leg press 45°", "QUADRICEPS", "Pés no meio da plataforma; desça até cerca de 90° nos joelhos e empurre sem travar as pernas."),
        new Modelo("cadeira-extensora", "Cadeira extensora", "QUADRICEPS", "Estenda os joelhos até quase travar, segure um instante e desça controlando."),
        new Modelo("afundo", "Afundo com halteres", "QUADRICEPS", "Dê um passo à frente e desça até os dois joelhos ficarem perto de 90°; volte empurrando com a perna da frente."),
        new Modelo("hack", "Agachamento hack", "QUADRICEPS", "Costas apoiadas na máquina; desça até as coxas ficarem paralelas à plataforma e suba."),
        new Modelo("desenvolvimento", "Desenvolvimento com halteres", "OMBROS", "Sentado; empurre os halteres da altura das orelhas até em cima, sem arquear a lombar."),
        new Modelo("elevacao-lateral", "Elevação lateral", "OMBROS", "Eleve os braços pelas laterais até a altura dos ombros, cotovelos levemente flexionados."),
        new Modelo("elevacao-frontal", "Elevação frontal", "OMBROS", "Eleve os halteres à frente até a altura dos ombros e desça devagar, sem balançar o tronco."),
        new Modelo("crucifixo-inverso", "Crucifixo inverso", "OMBROS", "Tronco inclinado à frente; abra os braços para os lados trabalhando a parte de trás dos ombros."),
        new Modelo("mesa-flexora", "Mesa flexora", "POSTERIORES", "Deitado de bruços; flexione os joelhos levando o rolo em direção ao glúteo e desça controlando."),
        new Modelo("cadeira-flexora", "Cadeira flexora", "POSTERIORES", "Sentado, coxas presas; flexione os joelhos puxando o rolo para baixo e volte devagar."),
        new Modelo("stiff", "Stiff com halteres", "POSTERIORES", "Joelhos quase estendidos; desça os halteres rente às pernas com a coluna reta e suba contraindo os posteriores."),
        new Modelo("terra-romeno", "Levantamento terra romeno", "POSTERIORES", "Leve o quadril para trás descendo a barra até abaixo dos joelhos, coluna neutra, e volte estendendo o quadril."),
        new Modelo("elevacao-pelvica", "Elevação pélvica com barra", "GLUTEOS", "Barra sobre o quadril; eleve a pelve até alinhar tronco e coxas, contraia o glúteo e desça."),
        new Modelo("cadeira-abdutora", "Cadeira abdutora", "GLUTEOS", "Sentado; afaste as pernas contra a resistência e volte devagar, sem deixar o peso bater."),
        new Modelo("gluteo-cabo", "Glúteo no cabo", "GLUTEOS", "Tornozeleira no cabo; leve a perna estendida para trás contraindo o glúteo, sem arquear a lombar."),
        new Modelo("bulgaro", "Agachamento búlgaro", "GLUTEOS", "Pé de trás apoiado no banco; desça com o tronco levemente inclinado e suba pela perna da frente."),
        new Modelo("rosca-direta", "Rosca direta", "BICEPS", "Cotovelos colados ao corpo; suba a barra até a altura do peito e desça sem balançar."),
        new Modelo("rosca-alternada", "Rosca alternada", "BICEPS", "Suba um halter de cada vez girando a palma para cima; cotovelos parados ao lado do corpo."),
        new Modelo("rosca-martelo", "Rosca martelo", "BICEPS", "Pegada neutra (palmas uma para a outra); suba os halteres sem mover os cotovelos."),
        new Modelo("triceps-pulley", "Tríceps pulley", "TRICEPS", "Cotovelos fixos ao lado do corpo; estenda os braços empurrando a barra para baixo e volte até 90°."),
        new Modelo("triceps-testa", "Tríceps testa", "TRICEPS", "Deitado; flexione os cotovelos descendo a barra em direção à testa e estenda os braços."),
        new Modelo("mergulho-banco", "Mergulho no banco", "TRICEPS", "Mãos no banco atrás do corpo; desça flexionando os cotovelos até 90° e empurre de volta."),
        new Modelo("abdominal", "Abdominal crunch", "ABDOMEN", "Deitado, joelhos flexionados; tire os ombros do chão contraindo o abdômen, sem puxar o pescoço."),
        new Modelo("prancha", "Prancha", "ABDOMEN", "Apoio nos antebraços e pés; mantenha o corpo reto, abdômen contraído, pelo tempo indicado."),
        new Modelo("elevacao-pernas", "Elevação de pernas na barra", "ABDOMEN", "Pendurado na barra; eleve as pernas até a altura do quadril sem balançar o corpo."),
        new Modelo("panturrilha-pe", "Panturrilha em pé", "PANTURRILHA", "Na ponta dos pés, suba o máximo possível, segure um instante e desça alongando o calcanhar."),
        new Modelo("panturrilha-sentado", "Panturrilha sentado", "PANTURRILHA", "Joelhos sob o apoio; eleve os calcanhares o máximo possível e desça devagar."),
        new Modelo("rosca-punho", "Rosca de punho", "ANTEBRACO", "Antebraços apoiados, palmas para cima; flexione os punhos subindo a barra e desça devagar."),
        new Modelo("rosca-inversa", "Rosca inversa", "ANTEBRACO", "Pegada pronada (palmas para baixo); suba a barra flexionando os cotovelos, sem balançar."),
        new Modelo("burpee", "Burpee", "CORPO_INTEIRO", "Agache, apoie as mãos, jogue as pernas para trás, volte e salte com os braços para cima."),
        new Modelo("kettlebell-swing", "Kettlebell swing", "CORPO_INTEIRO", "Balance o kettlebell entre as pernas e projete o quadril à frente até ele chegar à altura do peito."),
        new Modelo("esteira", "Esteira", "CARDIO", "Caminhada ou corrida na velocidade e inclinação indicadas pelo professor."),
        new Modelo("bicicleta", "Bicicleta ergométrica", "CARDIO", "Banco na altura do quadril; pedale no ritmo e na carga indicados."),
        new Modelo("eliptico", "Elíptico", "CARDIO", "Movimento contínuo de braços e pernas, postura ereta, no ritmo indicado.")
    );

    private final JdbcTemplate jdbc;
    private final ExercicioRepository exercicios;
    private final boolean ativo;

    public CatalogoInicialDeExercicios(JdbcTemplate jdbc, ExercicioRepository exercicios,
            @Value("${cesarfit.treino.catalogo-inicial:true}") boolean ativo) {
        this.jdbc = jdbc;
        this.exercicios = exercicios;
        this.ativo = ativo;
    }

    /** Depois de todas as cargas e migrações de inicialização (as tabelas do Treino já existem). */
    @EventListener(ApplicationReadyEvent.class)
    public void aoIniciar() {
        if (ativo) carregar();
    }

    @Transactional
    public int carregar() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS cargas_iniciais (codigo VARCHAR(80) PRIMARY KEY)");
        Integer aplicada = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cargas_iniciais WHERE codigo = ?", Integer.class, CARGA);
        if (aplicada != null && aplicada > 0) return 0;
        jdbc.update("INSERT INTO cargas_iniciais (codigo) VALUES (?)", CARGA);
        List<Exercicio> existentes = exercicios.todos();
        int cadastrados = 0;
        for (Modelo m : CATALOGO) {
            Exercicio novo = Exercicio.cadastrar(m.nome(), GrupoMuscular.valueOf(m.grupo()).rotulo(), null, m.detalhes());
            novo.demonstrarCom(new Demonstracao("/exercicios/" + m.arquivo() + ".gif"));
            if (existentes.stream().anyMatch(e -> e.temMesmoNomeQue(novo))) continue;
            exercicios.salvar(novo);
            cadastrados++;
        }
        return cadastrados;
    }
}
