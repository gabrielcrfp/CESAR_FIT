package br.cesarfit.treino.infrastructure.acl;

import br.cesarfit.Repositorio;
import br.cesarfit.treino.application.EquipamentosDoTreino;
import org.springframework.stereotype.Component;

/** Camada anticorrupção para o contexto de Manutenção. */
@Component
public class ManutencaoDoTreinoAcl implements EquipamentosDoTreino {
    private final Repositorio repositorio;

    public ManutencaoDoTreinoAcl(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean existe(Long id) {
        return repositorio.existsByIdAndTipo(id, "equipamento");
    }

    @Override
    public boolean emManutencao(Long id) {
        return id != null && repositorio.findById(id)
                .filter(r -> "equipamento".equals(r.tipo) && "BLOQUEADO".equals(r.estado)).isPresent();
    }
}
