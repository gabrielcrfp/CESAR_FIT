package br.cesarfit.acesso;

import br.cesarfit.acesso.domain.RegraDeAcessoViolada;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** Reconhece pelo que foi digitado quem está entrando: CPF → aluno, CREF → professor, outro texto → gestão. */
@Component
public class Identificacao {
    private final PessoasDoAcesso pessoas;

    public Identificacao(PessoasDoAcesso pessoas) {
        this.pessoas = pessoas;
    }

    /** CPF com ou sem máscara, CREF em qualquer caixa; o resto é tratado como usuário da gestão. */
    static Perfil reconhecer(String informado) {
        if (informado.matches("[0-9]{3}\\.?[0-9]{3}\\.?[0-9]{3}-?[0-9]{2}")) return Perfil.ALUNO;
        if (informado.toUpperCase().matches("[0-9]{6}-[GP]/[A-Z]{2}")) return Perfil.PROFESSOR;
        return Perfil.GESTAO;
    }

    static String limpo(String identificador) {
        String informado = Objects.toString(identificador, "").trim();
        if (informado.isEmpty()) throw new RegraDeAcessoViolada("Informe seu usuário");
        return informado;
    }

    /** Aluno confirma a data de nascimento; professor, o telefone (só os dígitos contam). */
    static void conferirDadoDoCadastro(PessoasDoAcesso.Pessoa pessoa, String informado) {
        String esperado = Objects.toString(pessoa.confirmacao(), "");
        String digitado = Objects.toString(informado, "").trim();
        if (pessoa.perfil() == Perfil.PROFESSOR) {
            esperado = esperado.replaceAll("[^0-9]", "");
            digitado = digitado.replaceAll("[^0-9]", "");
            if (esperado.isEmpty()) {
                throw new RegraDeAcessoViolada("Seu cadastro não tem telefone. Peça à gestão para atualizá-lo");
            }
        }
        if (digitado.isEmpty() || !esperado.equals(digitado)) {
            throw new RegraDeAcessoViolada(pessoa.perfil() == Perfil.ALUNO
                    ? "A data de nascimento não confere com o cadastro"
                    : "O telefone não confere com o cadastro");
        }
    }

    /** Aluno ou professor que pode entrar; professor inativo é recusado. */
    PessoasDoAcesso.Pessoa pessoa(String informado) {
        PessoasDoAcesso.Pessoa pessoa = switch (reconhecer(informado)) {
            case ALUNO -> pessoas.alunoPorCpf(informado.replaceAll("[^0-9]", ""))
                    .orElseThrow(() -> new RegraDeAcessoViolada("Nenhum aluno cadastrado com esse CPF"));
            case PROFESSOR -> pessoas.professorPorCref(informado.toUpperCase())
                    .orElseThrow(() -> new RegraDeAcessoViolada("Nenhum professor cadastrado com esse CREF"));
            case GESTAO -> throw new RegraDeAcessoViolada("Use o CPF (aluno) ou o CREF (professor)");
        };
        if (pessoa.perfil() == Perfil.PROFESSOR && !pessoa.ativo()) {
            throw new RegraDeAcessoViolada("Professor inativo não pode entrar no sistema");
        }
        return pessoa;
    }
}
