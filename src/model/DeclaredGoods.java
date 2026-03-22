package model;

import util.Validator;

public class DeclaredGoods {
    // Глобальний лічильник для автоматичної генерації унікальних ідентифікаторів товарів
    private static long nextId = 1;

    private long id;                // Ідентифікатор товару
    private String type;            // Тип товару
    private String name;            // Назва товару
    private int quantity;           // Кількість товару
    private double value;           // Вартість товару
    private Direction direction;    // Напрям руху товару
    private double customsFee;      // Митний збір
    private double customsTax;      // Митний податок

    // Конструктор з параметрами та валідаціями
    public DeclaredGoods(String type, String name, int quantity, double value,
                         Direction direction, double customsFee, double customsTax) {
        this.id = nextId++;
        this.type = Validator.requirePattern(Validator.requireNonEmpty(type, "Тип товару"), "[\\\\p{L} ]+", "Поле «Тип товару» може містити лише літери та пробіли.");
        this.name = Validator.requireNonEmpty(name, "Назва товару");
        this.quantity = Validator.requirePositive(quantity, "Кількість");
        this.value = Validator.requirePositive(value, "Вартість");
        this.direction = Validator.requireNotNull(direction, "Поле «Напрям руху товару» не може бути пустим.");
        this.customsFee = Validator.requirePositive(customsFee, "Митний збір");
        this.customsTax = Validator.requirePositive(customsTax, "Митний податок");
    }

    public DeclaredGoods(long id, String type, String name, int quantity, double value,
                         Direction direction, double customsFee, double customsTax) {
        this.id = id;
        this.type = Validator.requirePattern(Validator.requireNonEmpty(type, "Тип товару"), "[\\p{L} ]+", "Поле «Тип товару» може містити лише літери та пробіли.");
        this.name = Validator.requireNonEmpty(name, "Назва товару");
        this.quantity = Validator.requirePositive(quantity, "Кількість");
        this.value = Validator.requirePositive(value, "Вартість");
        this.direction = Validator.requireNotNull(direction, "Напрям руху товару");
        this.customsFee = Validator.requirePositive(customsFee, "Митний збір");
        this.customsTax = Validator.requirePositive(customsTax, "Митний податок");
    }

    // Реєстрація наявного ідентифікатора товару
    public static void registerExistingGoodsId(long usedId) {
        if (usedId >= nextId) nextId = usedId + 1;
    }

    // Геттери
    public long getId() { return id; }
    public String getType() { return type; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getValue() { return value; }
    public Direction getDirection() { return direction; }
    public double getCustomsFee() { return customsFee; }
    public double getCustomsTax() { return customsTax; }

    // Виведення повної інформації про товар
    @Override
    public String toString() {
        return "[" + id + "] " + name +
                ", тип: " + type +
                ", кількість: " + quantity +
                ", вартість: " + value +
                ", напрям: " + direction +
                ", митний збір: " + customsFee +
                ", митний податок: " + customsTax;
    }
}
