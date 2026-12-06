package br.cesarfit.treino.infrastructure;

import br.cesarfit.treino.application.MidiasDoTreino;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Adaptador: guarda as imagens enviadas em disco, ao lado do banco (pasta data/midias, fora do Git). */
@Component
public class MidiasEmDisco implements MidiasDoTreino {
    private final Path pasta;

    public MidiasEmDisco(@Value("${cesarfit.midias.pasta:./data/midias}") String pasta) {
        this.pasta = Path.of(pasta).toAbsolutePath().normalize();
    }

    @Override
    public String guardar(byte[] conteudo, String extensao) {
        String nome = UUID.randomUUID() + "." + extensao;
        try {
            Path destino = pasta.resolve("exercicios");
            Files.createDirectories(destino);
            Files.write(destino.resolve(nome), conteudo);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível guardar a imagem", e);
        }
        return "/midias/exercicios/" + nome;
    }

    public Path pasta() {
        return pasta;
    }
}
