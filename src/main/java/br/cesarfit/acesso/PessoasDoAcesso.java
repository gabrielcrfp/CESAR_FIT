package br.cesarfit.acesso;

import java.util.Optional;

/**
 * Porta para os outros contextos: encontra o aluno (Matrículas) pelo CPF e o professor (Treino) pelo CREF.
 * {@code confirmacao} é o dado do cadastro pedido no primeiro acesso: nascimento do aluno ou telefone do professor.
 */
public interface PessoasDoAcesso {
    record Pessoa(Perfil perfil, Long id, String nome, boolean ativo, String confirmacao) {}

    Optional<Pessoa> alunoPorCpf(String cpf);

    Optional<Pessoa> professorPorCref(String cref);

    Optional<Pessoa> porId(Perfil perfil, Long id);
}
