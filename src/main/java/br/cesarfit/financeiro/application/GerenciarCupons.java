package br.cesarfit.financeiro.application;

import br.cesarfit.financeiro.domain.Cupom;
import br.cesarfit.financeiro.domain.CupomRepository;
import br.cesarfit.financeiro.domain.ErroFinanceiro;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Cadastro de cupons: criar (código único), listar, alterar, excluir (nunca usado) e desativar. */
public class GerenciarCupons {
    private final TransacaoFinanceira transacao;
    private final CupomRepository cupons;
    private final Clock relogio;

    public GerenciarCupons(TransacaoFinanceira transacao, CupomRepository cupons, Clock relogio) {
        this.transacao = transacao;
        this.cupons = cupons;
        this.relogio = relogio;
    }

    public Cupom criar(String codigo, Integer percentual, LocalDate validade, Integer limiteDeUsos) {
        return transacao.executar(() -> {
            Cupom novo = Cupom.criar(codigo, percentual, validade, limiteDeUsos, LocalDate.now(relogio));
            if (cupons.porCodigo(novo.codigo()).isPresent()) {
                throw new ErroFinanceiro("Já existe um cupom com o código " + novo.codigo());
            }
            return cupons.salvar(novo);
        });
    }

    public Cupom alterar(Long id, Integer percentual, LocalDate validade, Integer limiteDeUsos) {
        return transacao.executar(() -> {
            Cupom cupom = buscar(id);
            cupom.alterar(percentual, validade, limiteDeUsos, LocalDate.now(relogio));
            return cupons.salvar(cupom);
        });
    }

    public void excluir(Long id) {
        transacao.executar(() -> {
            buscar(id).exigirQuePodeSerExcluido();
            cupons.excluir(id);
            return null;
        });
    }

    private Cupom buscar(Long id) {
        return cupons.porId(id).orElseThrow(() -> new ErroFinanceiro("Cupom não encontrado"));
    }

    public Cupom desativar(Long id) {
        return transacao.executar(() -> {
            Cupom cupom = cupons.porId(id).orElseThrow(() -> new ErroFinanceiro("Cupom não encontrado"));
            cupom.desativar();
            return cupons.salvar(cupom);
        });
    }

    public List<Cupom> listar() {
        return cupons.todos().stream().sorted(Comparator.comparing(Cupom::codigo)).toList();
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }
}
