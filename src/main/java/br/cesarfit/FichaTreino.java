package br.cesarfit;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;

/** Regras de prescrição da ficha de treino: vigência, divisões, parâmetros por exercício e nível. */
final class FichaTreino {
    static final List<String> GRUPOS_MUSCULARES = List.of(
            "Peitoral", "Costas", "Ombros", "Bíceps", "Tríceps", "Antebraço", "Abdômen",
            "Quadríceps", "Posteriores de coxa", "Glúteos", "Panturrilha", "Corpo inteiro", "Cardio");
    static final List<String> OBJETIVOS = List.of(
            "Hipertrofia", "Emagrecimento", "Condicionamento", "Força", "Resistência muscular", "Saúde e mobilidade");
    static final List<String> DIVISOES = List.of("A", "B", "C", "D", "E");
    /** Durações aceitas: semanas fixas, data escolhida ou sem vencimento. */
    static final List<String> DURACOES = List.of("4", "6", "8", "12", "16", "24", "PERSONALIZADA", "INDETERMINADA");
    static final String INDETERMINADA = "INDETERMINADA";
    static final int MAXIMO_POR_DIVISAO = 10;
    static final int MAXIMO_DIAS_VIGENCIA = 180;
    static final int MAXIMO_OBSERVACAO_EXERCICIO = 200;
    static final int MAXIMO_OBSERVACOES = 1000;

    static final String VIGENTE = "VIGENTE";
    static final String SUBSTITUIDA = "SUBSTITUIDA";

    record Prescricao(String detalhe, Map<String, String> campos) {}

    private FichaTreino() {}

    /**
     * Valida a entrada e devolve a prescrição normalizada.
     *
     * @param instrutorAtualId instrutor já gravado na ficha (edição); pode continuar mesmo se ficou inativo
     */
    static Prescricao prescrever(Registro aluno, Map<String, String> entrada, Function<Long, Registro> exercicios,
            Function<Long, Registro> instrutores, String instrutorAtualId, LocalDate hoje) {
        Map<String, String> campos = new LinkedHashMap<>();

        String instrutorId = texto(entrada, "instrutorId");
        if (instrutorId.isBlank()) throw erro("Selecione o instrutor responsável pela ficha");
        Registro instrutor = instrutores.apply(id(instrutorId, "Instrutor inválido"));
        if ("INATIVO".equals(instrutor.estado) && !instrutorId.equals(instrutorAtualId)) {
            throw erro("O instrutor " + instrutor.nome + " está inativo");
        }
        campos.put("instrutorId", instrutorId);

        String objetivo = texto(entrada, "objetivo");
        if (!OBJETIVOS.contains(objetivo)) throw erro("Selecione o objetivo da ficha");
        campos.put("objetivo", objetivo);

        LocalDate inicio = data(texto(entrada, "inicio"), "Informe a data de início da ficha");
        String duracao = texto(entrada, "duracao").toUpperCase(Locale.ROOT);
        if (duracao.isBlank()) duracao = "PERSONALIZADA";
        if (!DURACOES.contains(duracao)) throw erro("Selecione a duração da ficha");
        campos.put("inicio", inicio.toString());
        campos.put("duracao", duracao);
        if (!INDETERMINADA.equals(duracao)) {
            LocalDate validade = "PERSONALIZADA".equals(duracao)
                    ? data(texto(entrada, "validade"), "Informe a validade da ficha")
                    : inicio.plusWeeks(Integer.parseInt(duracao));
            if (!validade.isAfter(inicio)) throw erro("A validade deve ser posterior ao início da ficha");
            if (ChronoUnit.DAYS.between(inicio, validade) > MAXIMO_DIAS_VIGENCIA) {
                throw erro("A ficha pode valer no máximo " + MAXIMO_DIAS_VIGENCIA + " dias; para mais tempo, use duração indeterminada");
            }
            if (validade.isBefore(hoje)) throw erro("A validade da ficha não pode estar no passado");
            campos.put("validade", validade.toString());
        }

        String observacoes = texto(entrada, "observacoes");
        if (observacoes.length() > MAXIMO_OBSERVACOES) throw erro("As observações devem ter até 1000 caracteres");
        if (!observacoes.isBlank()) campos.put("observacoes", observacoes);

        List<Long> ids = exercicioIds(entrada);
        int nivelAluno = indiceNivel(nivelDoAluno(aluno));
        Map<String, Integer> porDivisao = new TreeMap<>();
        List<String> incompativeis = new ArrayList<>();
        List<String> linhas = new ArrayList<>();
        for (Long id : ids) {
            Registro exercicio = exercicios.apply(id);
            String divisao = texto(entrada, "divisao_" + id).toUpperCase(Locale.ROOT);
            if (divisao.isBlank()) divisao = "A";
            if (!DIVISOES.contains(divisao)) throw erro("Divisão inválida para " + exercicio.nome);
            if (porDivisao.merge(divisao, 1, Integer::sum) > MAXIMO_POR_DIVISAO) {
                throw erro("O treino " + divisao + " pode ter no máximo " + MAXIMO_POR_DIVISAO + " exercícios");
            }
            int series = inteiro(texto(entrada, "series_" + id), 1, 20, "Informe as séries de " + exercicio.nome + " (1 a 20)");
            String repeticoes = repeticoes(texto(entrada, "repeticoes_" + id), exercicio.nome);
            int descanso = inteiro(texto(entrada, "descansoSegundos_" + id), 0, 600,
                    "Informe o descanso de " + exercicio.nome + " (0 a 600 s)");
            String carga = carga(texto(entrada, "carga_" + id), exercicio.nome);
            String observacao = texto(entrada, "obs_" + id);
            if (observacao.length() > MAXIMO_OBSERVACAO_EXERCICIO) {
                throw erro("A observação de " + exercicio.nome + " deve ter até 200 caracteres");
            }
            int nivelExercicio = indiceNivel(Operacoes.campo(exercicio.campos, "nivel"));
            if (nivelExercicio < 0 || nivelExercicio > nivelAluno) incompativeis.add(exercicio.nome);

            campos.put("divisao_" + id, divisao);
            campos.put("series_" + id, String.valueOf(series));
            campos.put("repeticoes_" + id, repeticoes);
            campos.put("descansoSegundos_" + id, String.valueOf(descanso));
            if (!carga.isBlank()) campos.put("carga_" + id, carga);
            if (!observacao.isBlank()) campos.put("obs_" + id, observacao);

            StringBuilder linha = new StringBuilder(divisao + " · " + exercicio.nome + " — " + series
                    + " séries × " + repeticoes + " repetições, " + descanso + " s de descanso");
            if (!carga.isBlank()) linha.append(", carga ").append(carga).append(" kg");
            if (!observacao.isBlank()) linha.append(" (").append(observacao).append(")");
            linhas.add(linha.toString());
        }
        campos.put("exercicioIds", String.join(",", ids.stream().map(String::valueOf).toList()));

        if (!incompativeis.isEmpty()) {
            String justificativa = texto(entrada, "justificativaNivel");
            if (justificativa.isBlank()) {
                throw erro("O nível do exercício " + String.join(", ", incompativeis)
                        + " não é compatível com o aluno. Informe uma justificativa para prescrevê-lo");
            }
            if (justificativa.length() > MAXIMO_OBSERVACAO_EXERCICIO) {
                throw erro("A justificativa deve ter até 200 caracteres");
            }
            campos.put("justificativaNivel", justificativa);
        }
        return new Prescricao(String.join("; ", linhas), campos);
    }

    static String nivelDoAluno(Registro aluno) {
        String nivel = Operacoes.campo(aluno.campos, "nivelTreino");
        if (nivel.isBlank()) return "Iniciante";
        if (indiceNivel(nivel) < 0) throw erro("O nível de treino do aluno é inválido");
        return nivel;
    }

    static boolean nivelValido(String nivel) {
        return indiceNivel(nivel) >= 0 && !normalizar(nivel).isEmpty();
    }

    static int indiceNivel(String nivel) {
        return switch (normalizar(nivel)) {
            case "iniciante", "" -> 0;
            case "intermediario" -> 1;
            case "avancado" -> 2;
            default -> -1;
        };
    }

    private static List<Long> exercicioIds(Map<String, String> campos) {
        String valor = texto(campos, "exercicioIds");
        if (valor.isBlank()) throw erro("Selecione ao menos um exercício para a ficha");
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (String parte : valor.split(",")) {
            long id = id(parte.trim(), "A seleção de exercícios da ficha é inválida");
            if (id <= 0 || !ids.add(id)) throw erro("A seleção de exercícios da ficha é inválida");
        }
        if (ids.size() > MAXIMO_POR_DIVISAO * DIVISOES.size()) {
            throw erro("A ficha pode ter no máximo " + MAXIMO_POR_DIVISAO * DIVISOES.size() + " exercícios");
        }
        return List.copyOf(ids);
    }

    private static String repeticoes(String valor, String exercicio) {
        String normalizado = valor.replaceAll("\\s+", "").replaceAll("(?i)a", "-");
        String erro = "Informe as repetições de " + exercicio + " como número (10) ou faixa (8-12)";
        if (!normalizado.matches("[0-9]{1,3}(-[0-9]{1,3})?")) throw erro(erro);
        String[] partes = normalizado.split("-");
        int minimo = Integer.parseInt(partes[0]);
        if (minimo < 1) throw erro(erro);
        if (partes.length == 2 && Integer.parseInt(partes[1]) <= minimo) {
            throw erro("Na faixa de repetições de " + exercicio + ", o segundo número deve ser maior");
        }
        return normalizado;
    }

    private static String carga(String valor, String exercicio) {
        if (valor.isBlank()) return "";
        try {
            double carga = Double.parseDouble(valor.replace(',', '.'));
            if (Double.isFinite(carga) && carga >= 0 && carga <= 1000) {
                return carga == Math.floor(carga) ? String.valueOf((long) carga) : String.valueOf(carga);
            }
        } catch (NumberFormatException ignored) {
        }
        throw erro("A carga de " + exercicio + " deve ser um número entre 0 e 1000 kg");
    }

    private static int inteiro(String valor, int minimo, int maximo, String mensagem) {
        try {
            int numero = Integer.parseInt(valor);
            if (numero >= minimo && numero <= maximo) return numero;
        } catch (NumberFormatException ignored) {
        }
        throw erro(mensagem);
    }

    private static LocalDate data(String valor, String mensagem) {
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            throw erro(mensagem);
        }
    }

    private static long id(String valor, String mensagem) {
        try {
            return Long.parseLong(valor);
        } catch (NumberFormatException e) {
            throw erro(mensagem);
        }
    }

    private static String texto(Map<String, String> campos, String chave) {
        return Operacoes.campo(campos, chave);
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(Objects.toString(texto, ""), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase(Locale.ROOT);
    }

    private static IllegalArgumentException erro(String mensagem) {
        return new IllegalArgumentException(mensagem);
    }
}
