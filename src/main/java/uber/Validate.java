package uber;

/** Validaciones compartidas por los modelos: un objeto nunca llega a existir con datos inválidos. */
public final class Validate {

    private Validate() {
    }

    public static String text(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Falta " + field);
        }
        return value.strip();
    }

    public static String email(String value) {
        String email = text(value, "el correo").toLowerCase();
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Correo inválido: " + value);
        }
        return email;
    }
}
