package br.cesarfit.treino.config;

import br.cesarfit.treino.infrastructure.MidiasEmDisco;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Serve em /midias/** as imagens enviadas pela tela. */
@Configuration
public class MidiasWebConfig implements WebMvcConfigurer {
    private final MidiasEmDisco midias;

    public MidiasWebConfig(MidiasEmDisco midias) {
        this.midias = midias;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/midias/**").addResourceLocations(midias.pasta().toUri().toString());
    }
}
