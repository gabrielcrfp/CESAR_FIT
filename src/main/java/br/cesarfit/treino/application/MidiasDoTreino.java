package br.cesarfit.treino.application;

/** Porta: onde ficam guardados os arquivos enviados pela tela. Devolve o caminho público do arquivo. */
public interface MidiasDoTreino {
    String guardar(byte[] conteudo, String extensao);
}
