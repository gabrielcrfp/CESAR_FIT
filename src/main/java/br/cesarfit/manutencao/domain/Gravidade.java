package br.cesarfit.manutencao.domain;

public enum Gravidade {
    BAIXA, MEDIA, ALTA;

    /** Aceita "Baixa", "Média", "ALTA"... */
    public static Gravidade de(String texto) {
        if (texto == null) throw new RegraDeManutencaoViolada("Informe a gravidade");
        String t = java.text.Normalizer.normalize(texto.trim(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase();
        try {
            return valueOf(t);
        } catch (IllegalArgumentException e) {
            throw new RegraDeManutencaoViolada("Gravidade deve ser Baixa, Média ou Alta");
        }
    }
}
