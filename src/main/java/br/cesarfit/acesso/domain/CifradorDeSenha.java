package br.cesarfit.acesso.domain;

/** Porta: transforma a senha em um valor que não pode ser revertido e confere uma senha contra ele. */
public interface CifradorDeSenha {
    String cifrar(String senha);

    boolean confere(String senha, String cifrada);
}
