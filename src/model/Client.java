package model;

public class Client extends Person {
    private long goodsId;   // Ідентифікатор товару, пов'язаний з клієнтом

    // Конструктор з параметрами та перевірками
    public Client(String fullName, String phoneNumber, long goodsId) {
        super(fullName, phoneNumber);
        this.goodsId = validateGoodsId(goodsId);
    }

    // Метод для валідації значення ідентифікатора товару
    private long validateGoodsId(long goodsId) {
        // Перевірка, що ідентифікатор > 0
        if (goodsId <= 0) {
            throw new IllegalArgumentException("Поле «Ідентифікатор товару» має бути додатним числом.");
        }
        return goodsId;
    }

    // Геттер
    public long getGoodsId() { return goodsId; }

    // Реалізація методу getRole()
    @Override
    public String getRole() { return "Клієнт"; }

    // Виведення повної інформації про клієнта
    @Override
    public String toString() {
        return super.toString() + ", Id товару: " + goodsId;
    }
}
