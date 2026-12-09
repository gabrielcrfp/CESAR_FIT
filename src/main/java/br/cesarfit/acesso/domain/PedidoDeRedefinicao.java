package br.cesarfit.acesso.domain;

import br.cesarfit.acesso.Perfil;
import java.time.LocalDateTime;

/**
 * Pedido de redefinição de senha ("esqueci minha senha"). Nasce PENDENTE e vai para a gestão,
 * que confere a identidade da pessoa e libera (a pessoa refaz o primeiro acesso) ou recusa.
 */
public class PedidoDeRedefinicao {
    public enum Estado { PENDENTE, LIBERADO, RECUSADO }

    private Long id;
    private final Perfil perfil;
    private final Long pessoaId;
    private Estado estado;
    private final LocalDateTime pedidoEm;
    private LocalDateTime respondidoEm;

    private PedidoDeRedefinicao(Long id, Perfil perfil, Long pessoaId, Estado estado, LocalDateTime pedidoEm,
            LocalDateTime respondidoEm) {
        this.id = id;
        this.perfil = perfil;
        this.pessoaId = pessoaId;
        this.estado = estado;
        this.pedidoEm = pedidoEm;
        this.respondidoEm = respondidoEm;
    }

    public static PedidoDeRedefinicao abrir(Perfil perfil, Long pessoaId, LocalDateTime agora) {
        if (perfil != Perfil.ALUNO && perfil != Perfil.PROFESSOR) {
            throw new RegraDeAcessoViolada("Só alunos e professores pedem redefinição de senha");
        }
        if (pessoaId == null) throw new RegraDeAcessoViolada("Pessoa não informada");
        return new PedidoDeRedefinicao(null, perfil, pessoaId, Estado.PENDENTE, agora, null);
    }

    public static PedidoDeRedefinicao reconstituir(Long id, Perfil perfil, Long pessoaId, Estado estado,
            LocalDateTime pedidoEm, LocalDateTime respondidoEm) {
        return new PedidoDeRedefinicao(id, perfil, pessoaId, estado, pedidoEm, respondidoEm);
    }

    /** A gestão conferiu a identidade: a senha atual deixa de valer e a pessoa refaz o primeiro acesso. */
    public void liberar(LocalDateTime agora) {
        responder(Estado.LIBERADO, agora);
    }

    /** A gestão não reconheceu o pedido: a senha atual continua valendo. */
    public void recusar(LocalDateTime agora) {
        responder(Estado.RECUSADO, agora);
    }

    private void responder(Estado novo, LocalDateTime agora) {
        if (estado != Estado.PENDENTE) throw new RegraDeAcessoViolada("Este pedido já foi respondido");
        estado = novo;
        respondidoEm = agora;
    }

    public boolean pendente() { return estado == Estado.PENDENTE; }
    public void identificar(Long id) { this.id = id; }
    public Long id() { return id; }
    public Perfil perfil() { return perfil; }
    public Long pessoaId() { return pessoaId; }
    public Estado estado() { return estado; }
    public LocalDateTime pedidoEm() { return pedidoEm; }
    public LocalDateTime respondidoEm() { return respondidoEm; }
}
