package modelo;

final class Validacion {

    private Validacion() {
    }

    static <T> T obligatorio(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }
        return valor;
    }

    static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }
        return valor.trim();
    }

    static String textoOpcional(String valor) {
        return valor == null ? "" : valor.trim();
    }

    static String dni(String valor) {
        String dni = texto(valor, "El DNI");
        if (!dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos");
        }
        return dni;
    }

    static String emailOpcional(String valor) {
        String email = textoOpcional(valor);
        if (!email.isEmpty() && !email.contains("@")) {
            throw new IllegalArgumentException("El correo electrónico no es válido");
        }
        return email;
    }

    static double positivo(double valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(campo + " debe ser mayor que 0");
        }
        return valor;
    }
}
