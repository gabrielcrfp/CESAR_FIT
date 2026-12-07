package br.cesarfit.acesso;

/** Quem entrou: perfil, id do registro correspondente (aluno ou instrutor) e nome para exibir. */
public record Sessao(Perfil perfil, Long id, String nome) {
}
