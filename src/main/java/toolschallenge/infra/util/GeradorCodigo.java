package toolschallenge.infra.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** Gera o NSU (10 dígitos) e o código de autorização (9 dígitos) da transação. */
@Component
public class GeradorCodigo {
    private final SecureRandom aleatorio = new SecureRandom();

    public String nsu() {
        return digitos(10);
    }

    public String codigoAutorizacao() {
        return digitos(9);
    }

    private String digitos(int tamanho) {
        StringBuilder codigo = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) {
            codigo.append(aleatorio.nextInt(10));
        }
        return codigo.toString();
    }
}
