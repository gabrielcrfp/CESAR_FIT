package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;

/**
 * Agenda uma aula nova ou altera uma existente. Além das regras da própria aula, confere:
 * instrutor ativo que atende a modalidade, capacidade dentro do limite da sala e
 * nenhum choque de horário do instrutor ou da sala no mesmo dia.
 */
public class AgendarAula {
    private final Transacao transacao;
    private final AulaRepository aulas;
    private final ModalidadeRepository modalidades;
    private final SalaRepository salas;
    private final InstrutoresDasAulas instrutores;
    private final Relogio relogio;

    public AgendarAula(Transacao transacao, AulaRepository aulas, ModalidadeRepository modalidades,
            SalaRepository salas, InstrutoresDasAulas instrutores, Relogio relogio) {
        this.transacao = transacao;
        this.aulas = aulas;
        this.modalidades = modalidades;
        this.salas = salas;
        this.instrutores = instrutores;
        this.relogio = relogio;
    }

    public Aula executar(Long id, AulaComando c) {
        return transacao.executar(() -> {
            var agora = relogio.agora();
            Modalidade modalidade = c.modalidadeId() == null ? null : modalidades.porId(c.modalidadeId())
                    .orElseThrow(() -> new RegraDeAulaViolada("Modalidade não encontrada"));
            Sala sala = c.salaId() == null ? null : salas.porId(c.salaId())
                    .orElseThrow(() -> new RegraDeAulaViolada("Sala não encontrada"));
            InstrutoresDasAulas.Instrutor instrutor = c.instrutorId() == null ? null : instrutores.porId(c.instrutorId())
                    .orElseThrow(() -> new RegraDeAulaViolada("Instrutor não encontrado"));
            if (instrutor != null && !instrutor.ativo()) {
                throw new RegraDeAulaViolada("O instrutor " + instrutor.nome() + " está inativo e não pode dar aulas");
            }
            if (instrutor != null && modalidade != null
                    && !GradeDeAulas.instrutorAtende(instrutor.especialidade(), modalidade.nome())) {
                throw new RegraDeAulaViolada("O instrutor " + instrutor.nome() + " não atende a modalidade "
                        + modalidade.nome() + ". Cadastre a modalidade nas especialidades dele");
            }
            PeriodoAula periodo = c.inicio() == null && c.fim() == null ? null : new PeriodoAula(c.inicio(), c.fim());
            DadosDaAula dados = new DadosDaAula(c.nome(), c.modalidadeId(), c.salaId(),
                    sala == null ? 0 : sala.capacidade(), c.instrutorId(), c.data(), periodo,
                    Numeros.inteiro(c.capacidade(), "A capacidade deve ser um número inteiro maior que zero"));
            Aula aula;
            if (id == null) {
                aula = Aula.agendar(dados, agora);
            } else {
                aula = aulas.porId(id).orElseThrow(() -> new RegraDeAulaViolada("Aula não encontrada"));
                aula.alterar(dados, agora);
            }
            GradeDeAulas.verificarChoques(aula, aulas.doDia(aula.data()));
            return aulas.salvar(aula);
        });
    }
}
