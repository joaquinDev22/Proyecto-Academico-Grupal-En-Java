package Sistema;

public class PrintPads {
    public static String padCenter(String texto, int length) {
        if (texto.length() >= length) return texto;

        int totalSpaces = length - texto.length();
        int left = totalSpaces / 2;
        int right = totalSpaces - left;

        return " ".repeat(left) + texto + " ".repeat(right);
    }
    public static String padCenterSimple(String texto, int length) {
        if (texto.length() >= length) return texto;

        int totalSpaces = length - texto.length();
        int left = totalSpaces / 2;
        int right = totalSpaces - left;

        return "─".repeat(left) + texto + "─".repeat(right);
    }
    public static String padRight(String texto, int length) {
        if (texto.length() >= length) return texto;
        return texto + " ".repeat(length - texto.length());
    }
}
