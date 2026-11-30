package biblioteca.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TextNormalizer {

    private static final Pattern ACCENT_MARKS = Pattern.compile("\\p{M}");

    private TextNormalizer() {
    }

    public static String normalize(String text) {
        String separated = Normalizer.normalize(text, Normalizer.Form.NFD);
        String withoutAccents = ACCENT_MARKS.matcher(separated).replaceAll("");
        return withoutAccents.toLowerCase(Locale.ROOT);
    }
}
