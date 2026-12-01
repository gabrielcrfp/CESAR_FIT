package br.cesarfit.avaliacao.config;

import br.cesarfit.avaliacao.application.AlterarAvaliacao;
import br.cesarfit.avaliacao.application.AlunosPort;
import br.cesarfit.avaliacao.application.ConsultarAvaliacoes;
import br.cesarfit.avaliacao.application.ConsultarMetas;
import br.cesarfit.avaliacao.application.CriarMeta;
import br.cesarfit.avaliacao.application.ExecutorTransacional;
import br.cesarfit.avaliacao.application.PublicadorDeEventos;
import br.cesarfit.avaliacao.application.RegistrarAvaliacao;
import br.cesarfit.avaliacao.application.RegistrarFeedback;
import br.cesarfit.avaliacao.application.RegistrarProgresso;
import br.cesarfit.avaliacao.application.ouvintes.MetaAtingidaListener;
import br.cesarfit.avaliacao.domain.AlertaRegressaoDecorator;
import br.cesarfit.avaliacao.domain.AvaliacaoRepository;
import br.cesarfit.avaliacao.domain.CalculoProgresso;
import br.cesarfit.avaliacao.domain.MetaRepository;
import br.cesarfit.avaliacao.domain.ProgressoLinear;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AvaliacaoConfig {
    /** Troque aqui a estratégia de cálculo; a meta não precisa mudar. */
    @Bean
    public CalculoProgresso estrategiaProgresso() {
        return new ProgressoLinear();
    }

    @Bean
    public RegistrarAvaliacao registrarAvaliacao(ExecutorTransacional transacao, AvaliacaoRepository avaliacoes,
            AlunosPort alunos) {
        return new RegistrarAvaliacao(transacao, avaliacoes, alunos);
    }

    @Bean
    public AlterarAvaliacao alterarAvaliacao(ExecutorTransacional transacao, AvaliacaoRepository avaliacoes,
            MetaRepository metas) {
        return new AlterarAvaliacao(transacao, avaliacoes, metas);
    }

    @Bean
    public CriarMeta criarMeta(ExecutorTransacional transacao, MetaRepository metas, AvaliacaoRepository avaliacoes,
            AlunosPort alunos, PublicadorDeEventos eventos) {
        return new CriarMeta(transacao, metas, avaliacoes, alunos, eventos);
    }

    @Bean
    public RegistrarProgresso registrarProgresso(ExecutorTransacional transacao, MetaRepository metas,
            AvaliacaoRepository avaliacoes, AlertaRegressaoDecorator calculo, PublicadorDeEventos eventos) {
        return new RegistrarProgresso(transacao, metas, avaliacoes, calculo, eventos);
    }

    @Bean
    public RegistrarFeedback registrarFeedback(ExecutorTransacional transacao, AvaliacaoRepository avaliacoes,
            PublicadorDeEventos eventos) {
        return new RegistrarFeedback(transacao, avaliacoes, eventos);
    }

    @Bean
    public ConsultarMetas consultarMetas(MetaRepository metas, AlunosPort alunos, MetaAtingidaListener sugestoes) {
        return new ConsultarMetas(metas, alunos, sugestoes);
    }

    @Bean
    public ConsultarAvaliacoes consultarAvaliacoes(AvaliacaoRepository avaliacoes, AlunosPort alunos) {
        return new ConsultarAvaliacoes(avaliacoes, alunos);
    }
}
