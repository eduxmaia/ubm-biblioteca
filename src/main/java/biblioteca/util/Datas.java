package biblioteca.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Converte datas entre o formato das PESSOAS (16/10/2026) e o tipo LocalDate.
 * Classe utilitaria: so tem membros static. O construtor privado impede que
 * alguem crie um objeto Datas -- nao ha estado nenhum a guardar -- e o final
 * impede que alguem a estenda.
 */
public final class Datas {

    // O formato brasileiro, em modo ESTRITO.
    // uuuu = ano. Com STRICT, "31/02/2026" e RECUSADO. Com o padrao "dd/MM/yyyy"
    // e o modo padrao do Java (SMART), a mesma data viraria 28/02/2026 em silencio.
    public static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Datas() {
        // nao instanciavel
    }

    // LocalDate -> texto para a tela: 2026-10-16 vira "16/10/2026".
    public static String formatar(LocalDate data) {
        return data.format(FORMATO);
    }

    // Texto digitado -> LocalDate. Se o texto nao for uma data valida, lanca
    // DateTimeParseException -- NAO verificada, como a NumberFormatException.
    public static LocalDate ler(String texto) {
        return LocalDate.parse(texto, FORMATO);
    }
}
