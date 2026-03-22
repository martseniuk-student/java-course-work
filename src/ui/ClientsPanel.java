package ui;

import model.Client;
import model.DeclaredGoods;
import service.ICustomsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

// Панель для роботи з клієнтами
public class ClientsPanel extends JPanel {
    // Сервіс роботи з даними
    private final ICustomsService customsService;

    // Модель таблиці та сама таблиця
    private final DefaultTableModel tableModel;
    private final JTable clientsTable;

    // Поля введення
    private final JTextField fullNameField;
    private final JTextField phoneField;
    // Комбо бокс з ідентифікаторами товарів
    private final DefaultComboBoxModel<Long> goodsIdComboModel;
    private final JComboBox<Long> goodsIdComboBox;

    // Створення панелі клієнтів
    public ClientsPanel(ICustomsService customsService) {
        this.customsService = customsService;

        // Налаштування моделі таблиці
        this.tableModel = new DefaultTableModel(
                new Object[]{"ПІБ", "Телефон", "Id товару"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Таблиця клієнтів
        this.clientsTable = new JTable(tableModel);
        clientsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clientsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        clientsTable.getTableHeader().setReorderingAllowed(false);
        clientsTable.setShowGrid(true);
        Color headerBg = UIManager.getColor("TableHeader.background");
        clientsTable.setGridColor(headerBg);

        // Поля вводу
        this.fullNameField = new JTextField(30);
        this.phoneField = new JTextField(15);

        // Комбо бокс з ідентифікаторами товарів
        this.goodsIdComboModel = new DefaultComboBoxModel<>();
        this.goodsIdComboBox = new JComboBox<>(goodsIdComboModel);

        // Побудова інтерфейсу
        initUi();
        // Підвантаження список наявних товарів у комбо бокс
        loadGoodsIds();
        // Підвантаження клієнтів у таблицю
        loadClients();
    }

    // Побудова елементів інтерфейсу
    private void initUi() {
        setLayout(new BorderLayout(10, 10));

        // Таблиця клієнтів
        JScrollPane tableScrollPane = new JScrollPane(clientsTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // При виборі рядка заповнюємо поля форми
        clientsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int row = clientsTable.getSelectedRow();
            if (row >= 0) {
                fillFormFromRow(row);
            }
        });

        // Нижня панель: форма + кнопки
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        // Форма з рядками ПІБ, номер телефону, ідентифікатор товару
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // ПІБ
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("ПІБ:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(fullNameField, gbc);

        row++;

        // Номер телефону
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Телефон:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(phoneField, gbc);

        row++;

        // Ідентифікатор товару
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Id товару:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(goodsIdComboBox, gbc);

        // Панель кнопок
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton refreshGoodsButton = new JButton("Оновити товари");
        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");
        JButton deleteButton = new JButton("Видалити");
        JButton clearButton = new JButton("Очистити поля");

        // Оброблення подій кнопок
        refreshGoodsButton.addActionListener(e -> loadGoodsIds());
        addButton.addActionListener(e -> onAddClient());
        updateButton.addActionListener(e -> onUpdateClient());
        deleteButton.addActionListener(e -> onDeleteClient());
        clearButton.addActionListener(e -> clearForm());

        buttonsPanel.add(refreshGoodsButton);
        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Завантаження ідентифікаторів товарів у комбо бокс
    private void loadGoodsIds() {
        goodsIdComboModel.removeAllElements();

        // Збираємо вже використані goodsId клієнтами
        Set<Long> usedIds = new HashSet<>();
        for (Client client : customsService.getClients()) {
            usedIds.add(client.getGoodsId());
        }

        // Додаємо тільки ті Id товарів, які ще не використані
        List<DeclaredGoods> goods = customsService.getDeclaredGoods();
        for (DeclaredGoods g : goods) {
            long id = g.getId();
            if (!usedIds.contains(id)) {
                goodsIdComboModel.addElement(id);
            }
        }

        if (goodsIdComboModel.getSize() == 0) {
            goodsIdComboBox.setSelectedItem(null);
        } else {
            goodsIdComboBox.setSelectedIndex(0);
        }
    }

    // Завантаження клієнтів у таблицю
    private void loadClients() {
        tableModel.setRowCount(0);
        for (Client client : customsService.getClients()) {
            addClientToTable(client);
        }
    }

    // Додавання нового клієнта
    private void onAddClient() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        Long goodsId = (Long) goodsIdComboBox.getSelectedItem();

        if (goodsId == null) {
            showError(
                    "Не вибрано товар. Спочатку додайте товар або оновіть список.",
                    "Помилка введення"
            );
            return;
        }

        try {
            // Створення нового клієнта
            Client client = new Client(fullName, phone, goodsId);

            // Додавання в сервіс і таблицю
            customsService.addClient(client);
            addClientToTable(client);

            // Очищення форми
            clearForm();

            // Прибираємо ідентифікатор доданого товару з комбо боксу
            goodsIdComboModel.removeElement(goodsId);

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Помилка введення");
        }
    }

    // Оновлення обраного клієнта
    private void onUpdateClient() {
        int selectedRow = clientsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Оберіть клієнта для оновлення.", "Немає вибору");
            return;
        }

        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        Long goodsId = (Long) goodsIdComboBox.getSelectedItem();

        if (goodsId == null) {
            showError("Не вибрано товар.", "Помилка введення");
            return;
        }

        try {
            // Створення оновленого об'єкта
            Client updated = new Client(fullName, phone, goodsId);

            // Оновлення сутності у сервісі й таблиці
            customsService.updateClient(selectedRow, updated);
            updateClientRow(selectedRow, updated);

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Помилка введення");
        }
    }

    // Видалення обраного клієнта
    private void onDeleteClient() {
        int selectedRow = clientsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Оберіть клієнта для видалення.", "Немає вибору");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Ви впевнені, що хочете видалити обраного клієнта?",
                "Підтвердження",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        Client removed = customsService.getClients().remove(selectedRow);
        long freedGoodsId = removed.getGoodsId();

        customsService.removeClient(selectedRow);
        tableModel.removeRow(selectedRow);

        // перевіряємо, чи товар ще існує
        boolean goodsExists = false;
        for (DeclaredGoods g : customsService.getDeclaredGoods()) {
            if (g.getId() == freedGoodsId) {
                goodsExists = true;
                break;
            }
        }

        if (goodsExists) {
            boolean alreadyInModel = false;
            for (int i = 0; i < goodsIdComboModel.getSize(); i++) {
                if (goodsIdComboModel.getElementAt(i).equals(freedGoodsId)) {
                    alreadyInModel = true;
                    break;
                }
            }
            if (!alreadyInModel) {
                goodsIdComboModel.addElement(freedGoodsId); // Повертаємо ідентифікатор у список
            }
        }

        clearForm();
    }

    // Додавання клієнта до таблиці
    private void addClientToTable(Client client) {
        tableModel.addRow(new Object[]{
                client.getFullName(),
                client.getPhoneNumber(),
                client.getGoodsId()
        });
    }

    // Оновлення рядка таблиці
    private void updateClientRow(int row, Client client) {
        tableModel.setValueAt(client.getFullName(), row, 0);
        tableModel.setValueAt(client.getPhoneNumber(), row, 1);
        tableModel.setValueAt(client.getGoodsId(), row, 2);
    }

    // Заповнення поля форми з рядка таблиці
    private void fillFormFromRow(int row) {
        fullNameField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(row, 1)));

        Object goodsIdValue = tableModel.getValueAt(row, 2);
        if (goodsIdValue != null) {
            try {
                Long id = (goodsIdValue instanceof Long)
                        ? (Long) goodsIdValue
                        : Long.valueOf(goodsIdValue.toString());
                goodsIdComboBox.setSelectedItem(id);
            } catch (NumberFormatException ignored) {
                // якщо значення не схоже на лонг - в ігнор
            }
        }
    }

    // Очищення форми
    private void clearForm() {
        fullNameField.setText("");
        phoneField.setText("");

        if (goodsIdComboModel.getSize() > 0) {
            goodsIdComboBox.setSelectedIndex(0);
        } else {
            goodsIdComboBox.setSelectedItem(null);
        }

        clientsTable.clearSelection();
    }

    // Показ помилки
    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Показ попередження
    private void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.WARNING_MESSAGE
        );
    }

    // Оновлення таблиці після завантаження з файлу або інших подій
    public void reloadTable() {
        loadClients();
    }

    // Оновлення списку ідентифікаторів товарів
    public void reloadGoodsIds() {
        loadGoodsIds();
    }
}