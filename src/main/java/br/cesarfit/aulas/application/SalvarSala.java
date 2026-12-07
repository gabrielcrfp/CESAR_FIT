package br.cesarfit.aulas.application;

import br.cesarfit.aulas.domain.*;

/**
 * Cadastra ou altera uma sala. O nome não se repete, e a capacidade não pode ficar
 * abaixo das vagas de aulas futuras já agendadas nela.
 */
public class SalvarSala {
    private final Transacao transacao;
    private final SalaRepository salas;
    private final AulaRepository aulas;
    private final Relogio relogio;

    public SalvarSala(Transacao transacao, SalaRepository salas, AulaRepository aulas, Relogio relogio) {
        this.transacao = transacao;
        this.salas = salas;
        this.aulas = aulas;
        this.relogio = relogio;
    }

    public Sala executar(Long id, SalaComando c) {
        return transacao.executar(() -> {
            Integer capacidade = Numeros.inteiroOpcional(c.capacidade(),
                    "A capacidade da sala deve ser um número inteiro entre 1 e " + Sala.CAPACIDADE_MAXIMA);
            boolean repetido = salas.todas().stream().anyMatch(s -> !s.id().equals(id) && s.mesmoNome(c.nome()));
            if (repetido) throw new RegraDeAulaViolada("Já existe uma sala com o nome " + Texto.limpo(c.nome()));
            Sala sala;
            if (id == null) {
                sala = Sala.cadastrar(c.nome(), capacidade, c.local());
            } else {
                sala = salas.porId(id).orElseThrow(() -> new RegraDeAulaViolada("Sala não encontrada"));
                sala.alterar(c.nome(), capacidade, c.local());
                var agora = relogio.agora();
                aulas.todas().stream()
                        .filter(a -> id.equals(a.salaId()) && a.ocupaAgenda() && !a.encerrada(agora)
                                && a.capacidade() > sala.capacidade())
                        .findFirst().ifPresent(a -> {
                            throw new RegraDeAulaViolada("A capacidade não pode ficar abaixo das " + a.capacidade()
                                    + " vagas da aula " + a.descricao());
                        });
            }
            return salas.salvar(sala);
        });
    }
}
