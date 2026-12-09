package toolschallenge.infra.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;

/** Formatos do contrato JSON: datas "dd/MM/yyyy HH:mm:ss" e valores com 2 casas ("500.50"). */
public final class Formatos {
    // STRICT + "uuuu": recusa datas impossíveis como 31/02/2021 em vez de ajustar para 03/03
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    private Formatos() {
    }

    public static Optional<LocalDateTime> lerDataHora(String texto) {
        try {
            return Optional.of(LocalDateTime.parse(texto, DATA_HORA));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public static String escreverDataHora(LocalDateTime dataHora) {
        return dataHora == null ? null : DATA_HORA.format(dataHora);
    }

    // sempre a partir do texto: nunca passar por double (0.1 + 0.2 != 0.3)
    public static BigDecimal lerValor(String texto) {
        return new BigDecimal(texto).setScale(2, RoundingMode.UNNECESSARY);
    }

    // toPlainString evita notação científica (5E+2)
    public static String escreverValor(BigDecimal valor) {
        return valor == null ? null : valor.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }
}
