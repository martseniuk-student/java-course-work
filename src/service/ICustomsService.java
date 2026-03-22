package service;

import model.Client;
import model.Inspector;
import model.DeclaredGoods;

import java.util.List;

// Сервіс для роботи з даними митниці
public interface ICustomsService {
    // Отримати списки сутностей
    List<Client> getClients();
    List<Inspector> getInspectors(); // 3. Список інспекторів
    List<DeclaredGoods> getDeclaredGoods();

    // Додати сутності
    void addClient(Client client);
    void addInspector(Inspector inspector);
    void addDeclaredGoods(DeclaredGoods declaredGoods);

    void addInspectorFromFile(Inspector inspector);

    // Оновити сутності за індексом
    void updateClient(int index, Client client);
    void updateInspector(int index, Inspector inspector);
    void updateDeclaredGoods(int index, DeclaredGoods declaredGoods);

    // Видалити сутності за індексом
    void removeClient(int index);
    void removeInspector(int index);
    void removeDeclaredGoods(int index);

    // Запити до системи
    // 1. Товари, які вивезено
    List<DeclaredGoods> findExportedGoods();

    // 2. Кількість товару, який ввезено (за назвою)
    int getImportedQuantityByName(String goodsName);

    // 4. Сумарний митний податок для товару (за назвою)
    double getTotalCustomsTaxByName(String goodsName);

    // 5. Середній митний збір по всіх товарах
    double getAverageCustomsFee();

    // 6. Найбільший митний збір серед усіх товарів
    double getMaxCustomsFee();
}