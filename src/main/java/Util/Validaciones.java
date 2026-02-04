package Util;

public class Validaciones {
    // Valida correos de dominios específicos como pide el PDF
    public static boolean esEmailValido(String email) {
        return email.matches("^[a-zA-Z0-9._%+-]+@(gmail|hotmail|outlook|yahoo)\\.com$");
    }

    // Valida que empiece con 09 y tenga 10 dígitos
    public static boolean esTelefonoValido(String tel) {
        return tel.matches("^09\\d{8}$");
    }

    public static boolean esRucValido(String ruc) {
        return ruc.matches("\\d{13}"); // RUC ecuatoriano tiene 13 dígitos
    }
}