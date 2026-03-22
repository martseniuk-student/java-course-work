package util;

public class Validator {
    public static String requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле «" + fieldName + "» не може бути порожнім.");
        }
        return value.trim();
    }

    public static String requirePattern(String value, String regex, String errorMessage) {
        if (!value.matches(regex)) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value;
    }

    public static double requirePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException("Поле «" + fieldName + "» має бути більше за 0.");
        }
        return value;
    }

    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException("Поле «" + fieldName + "» має бути більше за 0.");
        }
        return value;
    }

    public static <T> T requireNotNull(T obj, String errorMessage) {
        if (obj == null) {
            throw new IllegalArgumentException(errorMessage);
        }
        return obj;
    }
}
