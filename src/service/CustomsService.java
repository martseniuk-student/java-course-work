package service;

import model.Client;
import model.Inspector;
import model.DeclaredGoods;
import model.Direction;
import util.Validator;

import java.util.ArrayList;
import java.util.List;

// Реалізація сервісу для роботи з даними митниці
public class CustomsService implements ICustomsService {
    private final List<Client> clients;
    private final List<Inspector> inspectors;
    private final List<DeclaredGoods> goods;

    public CustomsService() {
        this.clients = new ArrayList<>();
        this.inspectors = new ArrayList<>();
        this.goods = new ArrayList<>();
    }

    // Отримати списки сутностей
    @Override
    public List<Client> getClients() {
        return clients;
    }

    // 3. Отримання списку інспекторів
    @Override
    public List<Inspector> getInspectors() {
        return inspectors;
    }

    @Override
    public List<DeclaredGoods> getDeclaredGoods() {
        return goods;
    }

    // Додати сутності
    @Override
    public void addClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Client не може бути null.");
        }
        clients.add(client);
    }

    @Override
    public void addInspector(Inspector inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("Inspector не може бути null.");
        }

        // Перевірка на існуючого інспектора
        for (Inspector existing : inspectors) {
            if (existing.getFullName().equalsIgnoreCase(inspector.getFullName())
                    && existing.getPhoneNumber().equals(inspector.getPhoneNumber())) {
                throw new IllegalArgumentException(
                        "Інспектор з таким ПІБ і номером вже існує!"
                );
            }
        }

        inspectors.add(inspector);
    }

    public void addInspectorFromFile(Inspector inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("Inspector не може бути null.");
        }

        // Якщо вже існує - просто пропускаємо
        for (Inspector existing : inspectors) {
            if (existing.getFullName().equalsIgnoreCase(inspector.getFullName())
                    && existing.getPhoneNumber().equals(inspector.getPhoneNumber())) {
                return; // Пропускаємо дублікати
            }
        }

        inspectors.add(inspector);
    }

    @Override
    public void addDeclaredGoods(DeclaredGoods declaredGoods) {
        if (declaredGoods == null) {
            throw new IllegalArgumentException("DeclaredGoods не може бути null.");
        }
        goods.add(declaredGoods);
    }

    // Оновити сутності за індексом
    @Override
    public void updateClient(int index, Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Client не може бути null.");
        }
        clients.set(index, client);
    }

    @Override
    public void updateInspector(int index, Inspector inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("Inspector не може бути null.");
        }
        inspectors.set(index, inspector);
    }

    @Override
    public void updateDeclaredGoods(int index, DeclaredGoods declaredGoods) {
        if (declaredGoods == null) {
            throw new IllegalArgumentException("DeclaredGoods не може бути null.");
        }
        goods.set(index, declaredGoods);
    }

    // Видалити сутності за індексом
    @Override
    public void removeClient(int index) {
        clients.remove(index);
    }

    @Override
    public void removeInspector(int index) {
        inspectors.remove(index);
    }

    @Override
    public void removeDeclaredGoods(int index) {
        goods.remove(index);
    }

    // Допоміжний метод для валідації параметра "Назва товару"
    private String validateGoodsNameParam(String goodsName) {
        return Validator.requireNonEmpty(goodsName, "Назва товару");
    }

    // Запити до системи
    // 1. Товари, які вивезено
    @Override
    public List<DeclaredGoods> findExportedGoods() {
        // Створення списку результату
        List<DeclaredGoods> exportedGoods = new ArrayList<>();

        // Цикл для перевірки на напрям руху товару
        for (DeclaredGoods item : goods) {
            if (item.getDirection() == Direction.EXPORT) {
                exportedGoods.add(item);
            }
        }

        return exportedGoods;
    }

    // 2. Кількість товару, який ввезено (за назвою)
    @Override
    public int getImportedQuantityByName(String goodsName) {
        String trimmed = Validator.requireNonEmpty(goodsName, "Назва товару");

        return goods.stream()
                .filter(item -> item.getName().equalsIgnoreCase(trimmed) && item.getDirection() == Direction.IMPORT)
                .mapToInt(DeclaredGoods::getQuantity)
                .sum();
    }

    // 4. Сумарний митний податок для товару (за назвою)
    @Override
    public double getTotalCustomsTaxByName(String goodsName) {
        String trimmed = validateGoodsNameParam(goodsName);

        // Лічильник для сумарного митного податку
        double totalTax = 0.0;

        // Цикл додавання митного податку до лічильника
        for (DeclaredGoods item : goods) {
            if (item.getName().equalsIgnoreCase(trimmed)) {
                totalTax += item.getCustomsTax();
            }
        }

        return totalTax;
    }

    // 5. Середній митний збір по всіх товарах
    @Override
    public double getAverageCustomsFee() {
        // Перевірка на пустий список
        if (goods.isEmpty()) {
            return 0.0;
        }

        double sum = 0.0;   // Лічильник сумарного митного збору

        // Цикл оновлення лічильника
        for (DeclaredGoods item : goods) {
            sum += item.getCustomsFee();
        }

        // Повертаємо середнє значення
        return sum / goods.size();
    }

    // 6. Найбільший митний збір серед усіх товарів
    @Override
    public double getMaxCustomsFee() {
        return goods.stream()
                .mapToDouble(DeclaredGoods::getCustomsFee)
                .max()
                .orElse(0.0);
    }
}