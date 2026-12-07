package br.cesarfit.treino.application;

import br.cesarfit.treino.domain.Demonstracao;
import br.cesarfit.treino.domain.RegraDeTreinoViolada;

/**
 * Recebe a imagem de execução enviada pelo professor. Aceita GIF, PNG, JPG ou WEBP de até 5 MB;
 * o tipo é conferido pelo conteúdo do arquivo, não pelo nome.
 */
public class EnviarDemonstracao {
    public static final int TAMANHO_MAXIMO = 5 * 1024 * 1024;
    private final MidiasDoTreino midias;

    public EnviarDemonstracao(MidiasDoTreino midias) {
        this.midias = midias;
    }

    public Demonstracao executar(byte[] conteudo) {
        if (conteudo == null || conteudo.length == 0) throw new RegraDeTreinoViolada("Selecione um arquivo de imagem");
        if (conteudo.length > TAMANHO_MAXIMO) throw new RegraDeTreinoViolada("A imagem pode ter no máximo 5 MB");
        String extensao = extensao(conteudo);
        if (extensao == null) throw new RegraDeTreinoViolada("Formato não aceito: use GIF, PNG, JPG ou WEBP");
        return new Demonstracao(midias.guardar(conteudo, extensao));
    }

    static String extensao(byte[] b) {
        if (comeca(b, "GIF87a") || comeca(b, "GIF89a")) return "gif";
        if (b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "png";
        if (b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "jpg";
        if (b.length > 12 && comeca(b, "RIFF") && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "webp";
        return null;
    }

    private static boolean comeca(byte[] b, String assinatura) {
        if (b.length < assinatura.length()) return false;
        for (int i = 0; i < assinatura.length(); i++) if (b[i] != assinatura.charAt(i)) return false;
        return true;
    }
}
