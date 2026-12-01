package br.cesarfit.avaliacao.infrastructure.persistence;

import br.cesarfit.avaliacao.domain.Meta;
import br.cesarfit.avaliacao.domain.MetaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Adaptador JPA da porta MetaRepository. */
@Component
public class MetaRepositoryJpa implements MetaRepository {
    private final SpringDataMetaRepository dados;

    public MetaRepositoryJpa(SpringDataMetaRepository dados) {
        this.dados = dados;
    }

    @Override
    public Meta salvar(Meta meta) {
        MetaJpaEntity entidade = meta.id() == null
                ? new MetaJpaEntity()
                : dados.findById(meta.id()).orElseThrow();
        MetaMapper.copiar(meta, entidade);
        MetaMapper.copiarIds(dados.saveAndFlush(entidade), meta);
        return meta;
    }

    @Override
    public Optional<Meta> porId(Long id) {
        return dados.findById(id).map(MetaMapper::paraDominio);
    }

    @Override
    public List<Meta> porAluno(Long alunoId) {
        return dados.findByAlunoIdOrderByIdAsc(alunoId).stream().map(MetaMapper::paraDominio).toList();
    }

    @Override
    public boolean usaAvaliacao(Long avaliacaoId) {
        return dados.existsByAvaliacaoInicialId(avaliacaoId) || dados.existeProgressoDaAvaliacao(avaliacaoId);
    }
}
