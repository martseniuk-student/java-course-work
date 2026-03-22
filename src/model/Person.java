package model;

// Абстрактний клас, що описує особу
public abstract class Person {
    protected String fullName;      // Прізвище, ім'я, по батькові
    protected String phoneNumber;   // Контактний номер телефону

    // Конструктор з параметрами та валідаціями
    protected Person(String fullName, String phoneNumber) {
        // Присвоюємо ПІБ і номер телефону особі
        this.fullName = validateFullName(fullName);
        this.phoneNumber = validatePhoneNumber(phoneNumber);
    }

    // Метод для валідації значення ПІБ
    private String validateFullName(String fullName) {
        // Перевірка на відсутність значення
        if (fullName == null) {
            throw new IllegalArgumentException("Поле «ПІБ» не може бути порожнім.");
        }

        // Нормалізація пробілів
        String trimmed = fullName.trim();

        // Перевірка на непорожній рядок після обрізання пробілів
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Поле «ПІБ» не може бути порожнім.");
        }
        // Перевірка на допустимі символи (лише літери та пробіли)
        if (!trimmed.matches("[\\p{L} ]+")) {
            throw new IllegalArgumentException("Поле «ПІБ» може містити лише літери та пробіли.");
        }
        return trimmed;
    }

    // Метод для валідації значення номер телефону
    private String validatePhoneNumber(String phoneNumber) {
        // Перевірка на відсутність значення
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Поле «Номер телефону» не може бути порожнім.");
        }

        // Нормалізація пробілів
        String trimmed = phoneNumber.trim();

        // Перевірка на непорожній рядок після обрізання пробілів
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Поле «Номер телефону» не може бути порожнім.");
        }
        // Перевірка на допустимі символи (лише символ "+" та 12 цифр)
        if (!trimmed.matches("^\\+380\\d{9}$")) {
            throw new IllegalArgumentException("Поле «Номер телефону» має бути у форматі +380123456789.");
        }
        return trimmed;
    }

    // Геттери
    public String getFullName() { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }

    // Абстрактний метод для визначення ролі особи
    public abstract String getRole();

    // Виведення інформації про особу
    @Override
    public String toString() {
        return (fullName + " (тел.:" + phoneNumber + ")");
    }
}
