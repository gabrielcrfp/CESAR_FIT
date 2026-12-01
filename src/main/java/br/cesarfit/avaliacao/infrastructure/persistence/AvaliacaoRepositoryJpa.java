package br.cesarfit.avaliacao.infrastructure.persistence;

import br.cesarfit.avaliacao.domain.Avaliacao;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Adaptador JPA da porta AvaliacaoRepository. */
@Component
public class AvaliacaoRepositoryJpa implements AvaliacaoRepository {
    private final SpringDataAvaliacaoRepository dados;

    public AvaliacaoRepositoryJpa(SpringDataAvaliacaoRepository dados) {
        this.dados = dados;
    }

    @Override
    public Avaliacao salvar(Avaliacao avaliacao) {
        AvaliacaoJpaEntity entidade = avaliacao.id() == null
                ? new AvaliacaoJpaEntity()
                : dados.findById(avaliacao.id()).orElseThrow();
        AvaliacaoMapper.copiar(avaliacao, entidade);
        AvaliacaoMapper.copiarIds(dados.saveAndFlush(entidade), avaliacao);
        return avaliacao;
    }

    @Override
    public Optional<Avaliacao> porId(Long id) {
        return dados.findById(id).map(AvaliacaoMapper::paraDominio);
    }

    @Override
    public List<Avaliacao> porAluno(Long alunoId) {
        return dados.listarDoAluno(alunoId).stream().map(AvaliacaoMapper::paraDominio).toList();
    }

    @Override
    public boolean existeDoAluno(Long alunoId) {
        return dados.existsByAlunoId(alunoId);
    }
}
