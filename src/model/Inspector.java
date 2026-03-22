package model;

// Класс нащадок для опису інспектора
public class Inspector extends Person {
    private static String customsName = "Одеська митниця";  // Назва митниці
    private String rank;                                    // Звання

    // Конструктор з параметрами та валідаціями
    public Inspector(String fullName, String phoneNumber, String rank) {
        super(fullName, phoneNumber);
        this.rank = validateRank(rank);
    }

    // Метод для валідації значення звання
    private String validateRank(String rank) {
        // Перевірка на відсутність значення
        if (rank == null) {
            throw new IllegalArgumentException("Поле «Звання» не може бути порожнім.");
        }

        // Нормалізація пробілів
        String trimmed = rank.trim();

        // Перевірка на непорожній рядок після обрізання пробілів
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Поле «Звання» не може бути порожнім.");
        }
        return trimmed;
    }

    // Геттери
    public static String getCustomsName() { return customsName; }
    public String getRank() { return rank; }

    // Сеттер
    public static void setCustomsName(String name) {
        // Перевірка на відсутність значення
        if (name == null) {
            throw new IllegalArgumentException("Поле «Назва митниці» не може бути порожнім.");
        }

        // Нормалізація пробілів
        String trimmed = name.trim();

        // Перевірка на непорожній рядок після обрізання пробілів
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Поле «Назва митниці» не може бути порожнім.");
        }
        customsName = trimmed;
    }

    // Реалізація методу getRole()
    @Override
    public String getRole() { return "Інспектор"; }

    // Виведення повної інформації про інспектора
    @Override
    public String toString() {
        return super.toString()
                + ", звання: " + rank
                + ", митниця: " + customsName;
    }
}
