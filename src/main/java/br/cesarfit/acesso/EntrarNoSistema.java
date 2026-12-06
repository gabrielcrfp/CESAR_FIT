package br.cesarfit.acesso;

import br.cesarfit.Repositorio;
import br.cesarfit.treino.domain.Cref;
import br.cesarfit.treino.domain.InstrutorRepository;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Login único: o tipo de conta é reconhecido pelo que a pessoa digita.
 * CPF → aluno; CREF (000000-G/UF) → professor, que precisa estar ativo; outro texto → usuário da gestão, com senha.
 * Protótipo acadêmico: aluno e professor ainda não têm senha própria.
 */
@Service
public class EntrarNoSistema {
    private final Repositorio repositorio;
    private final InstrutorRepository instrutores;
    private final String usuarioGestao;
    private final String senhaGestao;

    public EntrarNoSistema(Repositorio repositorio, InstrutorRepository instrutores,
            @Value("${cesarfit.gestao.usuario:gestao}") String usuarioGestao,
            @Value("${cesarfit.gestao.senha:gestao123}") String senhaGestao) {
        this.repositorio = repositorio;
        this.instrutores = instrutores;
        this.usuarioGestao = usuarioGestao;
        this.senhaGestao = senhaGestao;
    }

    @Transactional(readOnly = true)
    public Sessao executar(String identificador, String senha) {
        String informado = Objects.toString(identificador, "").trim();
        if (informado.isEmpty()) throw new IllegalArgumentException("Informe seu usuário");
        return switch (reconhecer(informado)) {
            case ALUNO -> aluno(informado);
            case PROFESSOR -> professor(informado);
            case GESTAO -> gestao(informado, senha);
        };
    }

    /** CPF com ou sem máscara, CREF em qualquer caixa; o resto é tratado como usuário da gestão. */
    static Perfil reconhecer(String informado) {
        if (informado.matches("[0-9]{3}\\.?[0-9]{3}\\.?[0-9]{3}-?[0-9]{2}")) return Perfil.ALUNO;
        if (informado.toUpperCase().matches("[0-9]{6}-[GP]/[A-Z]{2}")) return Perfil.PROFESSOR;
        return Perfil.GESTAO;
    }

    private Sessao aluno(String cpfInformado) {
        String cpf = cpfInformado.replaceAll("[^0-9]", "");
        return repositorio.findByTipoOrderByIdAsc("aluno").stream()
                .filter(r -> cpf.equals(r.campos.get("cpf")))
                .findFirst()
                .map(r -> new Sessao(Perfil.ALUNO, r.id, r.nome))
                .orElseThrow(() -> new IllegalArgumentException("Nenhum aluno cadastrado com esse CPF"));
    }

    private Sessao professor(String crefInformado) {
        Cref cref = new Cref(crefInformado);
        var instrutor = instrutores.todos().stream()
                .filter(i -> i.cref() != null && i.cref().equals(cref))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nenhum professor cadastrado com esse CREF"));
        if (!instrutor.ativo()) throw new IllegalArgumentException("Professor inativo não pode entrar no sistema");
        return new Sessao(Perfil.PROFESSOR, instrutor.id(), instrutor.nome());
    }

    private Sessao gestao(String usuario, String senha) {
        if (!usuarioGestao.equals(usuario) || !senhaGestao.equals(senha)) {
            throw new IllegalArgumentException("Usuário ou senha da gestão inválidos");
        }
        return new Sessao(Perfil.GESTAO, null, "Gestão");
    }
}
