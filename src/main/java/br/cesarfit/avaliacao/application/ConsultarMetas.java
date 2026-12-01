package br.cesarfit.avaliacao.application;

import br.cesarfit.avaliacao.domain.ErroDeNegocio;
import br.cesarfit.avaliacao.domain.Meta;
import br.cesarfit.avaliacao.domain.MetaRepository;
import br.cesarfit.avaliacao.application.ouvintes.MetaAtingidaListener;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public class ConsultarMetas {
    private final MetaRepository metas;
    private final AlunosPort alunos;
    private final MetaAtingidaListener sugestoes;

    public ConsultarMetas(MetaRepository metas, AlunosPort alunos, MetaAtingidaListener sugestoes) {
        this.metas = metas;
        this.alunos = alunos;
        this.sugestoes = sugestoes;
    }

    @Transactional(readOnly = true)
    public List<Meta> doAluno(Long alunoId) {
        return metas.porAluno(alunos.confirmar(alunoId));
    }

    @Transactional(readOnly = true)
    public HistoricoProgressoIterator historico(Long metaId) {
        return new HistoricoProgressoIterator(
                metas.porId(metaId).orElseThrow(() -> new ErroDeNegocio("Meta não encontrada")));
    }

    /** Sugestão deixada pelo ouvinte de MetaAtingida; é entregue uma única vez. */
    public Optional<String> retirarSugestao(Long metaId) {
        return sugestoes.retirarSugestao(metaId);
    }
}
