package br.cesarfit.financeiro.infrastructure.persistence;

import br.cesarfit.financeiro.domain.Cupom;
import br.cesarfit.financeiro.domain.CupomRepository;
import br.cesarfit.financeiro.domain.Despesa;
import br.cesarfit.financeiro.domain.DespesaRecorrente;
import br.cesarfit.financeiro.domain.DespesaRecorrenteRepository;
import br.cesarfit.financeiro.domain.DespesaRepository;
import br.cesarfit.financeiro.domain.Dinheiro;
import br.cesarfit.financeiro.domain.Mensalidade;
import br.cesarfit.financeiro.domain.MensalidadeRepository;
import br.cesarfit.financeiro.domain.PagamentoMensalidade;
import br.cesarfit.financeiro.domain.PlanoDeCobranca;
import br.cesarfit.financeiro.domain.PlanoDeCobrancaRepository;
import br.cesarfit.financeiro.domain.TrocaDePlano;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Adaptadores de saída: traduzem os agregados do financeiro para as tabelas fin_*. */
public final class RepositoriosFinanceiroJpa {
    private RepositoriosFinanceiroJpa() {
    }

    private static Dinheiro dinheiro(BigDecimal valor) {
        return valor == null ? null : Dinheiro.de(valor);
    }

    private static BigDecimal valor(Dinheiro dinheiro) {
        return dinheiro == null ? null : dinheiro.valor();
    }

    @Repository
    public static class MensalidadesJpa implements MensalidadeRepository {
        private final SpringDataMensalidades jpa;

        public MensalidadesJpa(SpringDataMensalidades jpa) {
            this.jpa = jpa;
        }

        @Override
        public Mensalidade salvar(Mensalidade m) {
            MensalidadeJpaEntity e = new MensalidadeJpaEntity();
            e.id = m.id();
            e.alunoId = m.alunoId();
            e.matriculaId = m.matriculaId();
            e.competencia = m.competencia().toString();
            e.valorOriginal = valor(m.valorOriginal());
            e.vencimento = m.vencimento();
            e.cupom = m.cupom();
            e.desconto = valor(m.desconto());
            e.principalAberto = valor(m.principalAberto());
            e.encargosPendentes = valor(m.encargosPendentes());
            e.multaCobrada = valor(m.multaCobrada());
            e.jurosCobrados = valor(m.jurosCobrados());
            e.jurosCalculadosAte = m.jurosCalculadosAte();
            e.quitadaEm = m.quitadaEm();
            e.plano = m.plano();
            for (PagamentoMensalidade p : m.pagamentos()) {
                PagamentoMensalidadeEmbeddable pe = new PagamentoMensalidadeEmbeddable();
                pe.data = p.data();
                pe.valor = valor(p.valor());
                pe.abatidoDeEncargos = valor(p.abatidoDeEncargos());
                pe.abatidoDoPrincipal = valor(p.abatidoDoPrincipal());
                pe.saldoApos = valor(p.saldoApos());
                e.pagamentos.add(pe);
            }
            return paraDominio(jpa.save(e));
        }

        @Override
        public Optional<Mensalidade> porId(Long id) {
            return id == null ? Optional.empty() : jpa.findById(id).map(MensalidadesJpa::paraDominio);
        }

        @Override
        public boolean existe(Long matriculaId, YearMonth competencia) {
            return jpa.existsByMatriculaIdAndCompetencia(matriculaId, competencia.toString());
        }

        @Override
        public List<Mensalidade> todas() {
            return jpa.findAll().stream().map(MensalidadesJpa::paraDominio).toList();
        }

        @Override
        public List<Mensalidade> doAluno(Long alunoId) {
            return jpa.findByAlunoId(alunoId).stream().map(MensalidadesJpa::paraDominio).toList();
        }

        @Override
        public boolean existeDoAluno(Long alunoId) {
            return jpa.existsByAlunoId(alunoId);
        }

        static Mensalidade paraDominio(MensalidadeJpaEntity e) {
            List<PagamentoMensalidade> pagamentos = e.pagamentos.stream()
                    .map(p -> new PagamentoMensalidade(p.data, dinheiro(p.valor), dinheiro(p.abatidoDeEncargos),
                            dinheiro(p.abatidoDoPrincipal), dinheiro(p.saldoApos)))
                    .toList();
            return new Mensalidade(e.id, e.alunoId, e.matriculaId, YearMonth.parse(e.competencia),
                    dinheiro(e.valorOriginal), e.vencimento, e.cupom, dinheiro(e.desconto),
                    dinheiro(e.principalAberto), dinheiro(e.encargosPendentes), dinheiro(e.multaCobrada),
                    dinheiro(e.jurosCobrados), e.jurosCalculadosAte, e.quitadaEm, pagamentos, e.plano);
        }
    }

    @Repository
    public static class CuponsJpa implements CupomRepository {
        private final SpringDataCupons jpa;

        public CuponsJpa(SpringDataCupons jpa) {
            this.jpa = jpa;
        }

        @Override
        public Cupom salvar(Cupom c) {
            CupomJpaEntity e = new CupomJpaEntity();
            e.id = c.id();
            e.codigo = c.codigo();
            e.percentual = c.percentual();
            e.validade = c.validade();
            e.limiteDeUsos = c.limiteDeUsos();
            e.usos = c.usos();
            e.ativo = c.ativo();
            return paraDominio(jpa.save(e));
        }

        @Override
        public Optional<Cupom> porId(Long id) {
            return id == null ? Optional.empty() : jpa.findById(id).map(CuponsJpa::paraDominio);
        }

        @Override
        public Optional<Cupom> porCodigo(String codigo) {
            return jpa.findByCodigo(codigo).map(CuponsJpa::paraDominio);
        }

        @Override
        public void excluir(Long id) {
            jpa.deleteById(id);
        }

        @Override
        public List<Cupom> todos() {
            return jpa.findAll().stream().map(CuponsJpa::paraDominio).toList();
        }

        static Cupom paraDominio(CupomJpaEntity e) {
            return new Cupom(e.id, e.codigo, e.percentual, e.validade, e.limiteDeUsos, e.usos, e.ativo);
        }
    }

    @Repository
    public static class DespesasJpa implements DespesaRepository {
        private final SpringDataDespesas jpa;

        public DespesasJpa(SpringDataDespesas jpa) {
            this.jpa = jpa;
        }

        @Override
        public Despesa salvar(Despesa d) {
            DespesaJpaEntity e = new DespesaJpaEntity();
            e.id = d.id();
            e.descricao = d.descricao();
            e.valor = valor(d.valor());
            e.categoria = d.categoria();
            e.data = d.data();
            e.fornecedor = d.fornecedor();
            e.recorrenciaId = d.recorrenciaId();
            return paraDominio(jpa.save(e));
        }

        @Override
        public Optional<Despesa> porId(Long id) {
            return id == null ? Optional.empty() : jpa.findById(id).map(DespesasJpa::paraDominio);
        }

        @Override
        public List<Despesa> todas() {
            return jpa.findAll().stream().map(DespesasJpa::paraDominio).toList();
        }

        @Override
        public void excluir(Long id) {
            jpa.deleteById(id);
        }

        static Despesa paraDominio(DespesaJpaEntity e) {
            return new Despesa(e.id, e.descricao, dinheiro(e.valor), e.categoria, e.data, e.fornecedor,
                    e.recorrenciaId);
        }
    }

    @Repository
    public static class PlanosDeCobrancaJpa implements PlanoDeCobrancaRepository {
        private final SpringDataPlanosDeCobranca jpa;

        public PlanosDeCobrancaJpa(SpringDataPlanosDeCobranca jpa) {
            this.jpa = jpa;
        }

        @Override
        public PlanoDeCobranca salvar(PlanoDeCobranca p) {
            PlanoDeCobrancaJpaEntity e = new PlanoDeCobrancaJpaEntity();
            e.matriculaId = p.matriculaId();
            e.planoId = p.planoId();
            e.alteradoEm = p.alteradoEm();
            for (TrocaDePlano t : p.trocas()) {
                TrocaDePlanoEmbeddable te = new TrocaDePlanoEmbeddable();
                te.data = t.data();
                te.planoAnteriorId = t.planoAnteriorId();
                te.planoNovoId = t.planoNovoId();
                e.trocas.add(te);
            }
            jpa.save(e);
            return p;
        }

        @Override
        public Optional<PlanoDeCobranca> daMatricula(Long matriculaId) {
            if (matriculaId == null) return Optional.empty();
            return jpa.findById(matriculaId).map(e -> new PlanoDeCobranca(e.matriculaId, e.planoId, e.alteradoEm,
                    e.trocas.stream().map(t -> new TrocaDePlano(t.data, t.planoAnteriorId, t.planoNovoId)).toList()));
        }
    }

    @Repository
    public static class DespesasRecorrentesJpa implements DespesaRecorrenteRepository {
        private final SpringDataDespesasRecorrentes jpa;

        public DespesasRecorrentesJpa(SpringDataDespesasRecorrentes jpa) {
            this.jpa = jpa;
        }

        @Override
        public DespesaRecorrente salvar(DespesaRecorrente r) {
            DespesaRecorrenteJpaEntity e = new DespesaRecorrenteJpaEntity();
            e.id = r.id();
            e.descricao = r.descricao();
            e.categoria = r.categoria();
            e.fornecedor = r.fornecedor();
            e.valor = valor(r.valor());
            e.valorVariavel = r.valorVariavel();
            e.dia = r.dia();
            e.inicio = r.inicio().toString();
            e.meses = r.meses();
            e.ativa = r.ativa();
            return paraDominio(jpa.save(e));
        }

        @Override
        public Optional<DespesaRecorrente> porId(Long id) {
            return id == null ? Optional.empty() : jpa.findById(id).map(DespesasRecorrentesJpa::paraDominio);
        }

        @Override
        public List<DespesaRecorrente> todas() {
            return jpa.findAll().stream().map(DespesasRecorrentesJpa::paraDominio).toList();
        }

        static DespesaRecorrente paraDominio(DespesaRecorrenteJpaEntity e) {
            return new DespesaRecorrente(e.id, e.descricao, e.categoria, e.fornecedor, dinheiro(e.valor),
                    e.valorVariavel, e.dia, YearMonth.parse(e.inicio), e.meses, e.ativa);
        }
    }
}
