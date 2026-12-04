package br.cesarfit.manutencao.application;

import br.cesarfit.manutencao.domain.*;
import java.util.List;

public class ConsultarManutencao {
    private final ManutencaoRepository repositorio;

    public ConsultarManutencao(ManutencaoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Equipamento> equipamentos() { return repositorio.equipamentos(); }
    public List<Defeito> defeitos() { return repositorio.defeitos(); }
    public List<OrdemDeManutencao> ordens() { return repositorio.ordens(); }
}
