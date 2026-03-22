package ui;

import model.DeclaredGoods;
import model.Direction;
import service.ICustomsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Панель для роботи з декларованими товарами
public class GoodsPanel extends JPanel {
    // Сервіс роботи з даними
    private final ICustomsService customsService;

    // Модель таблиці та сама таблиця
    private final DefaultTableModel tableModel;
    private final JTable goodsTable;

    // Поля введення
    private final JTextField typeField;
    private final JTextField nameField;
    private final JTextField quantityField;
    private final JTextField valueField;
    private final JComboBox<Direction> directionCombo;
    private final JTextField customsFeeField;
    private final JTextField customsTaxField;

    // Створення панелі товарів
    public GoodsPanel(ICustomsService customsService) {
        this.customsService = customsService;

        // Налаштування моделі таблиці
        this.tableModel = new DefaultTableModel(
                new Object[]{"Id", "Тип", "Назва", "Кількість", "Вартість", "Напрям", "Митний збір", "Митний податок"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Таблиця товарів
        this.goodsTable = new JTable(tableModel);
        goodsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        goodsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        goodsTable.getTableHeader().setReorderingAllowed(false);
        goodsTable.setShowGrid(true);
        Color headerBg = UIManager.getColor("TableHeader.background");
        goodsTable.setGridColor(headerBg);

        // Поля введення
        this.typeField = new JTextField(20);
        this.nameField = new JTextField(20);
        this.quantityField = new JTextField(8);
        this.valueField = new JTextField(10);
        this.directionCombo = new JComboBox<>(Direction.values());
        this.customsFeeField = new JTextField(8);
        this.customsTaxField = new JTextField(8);

        // Побудова інтерфейсу
        initUi();
        // Завантаження початкового списку товарів
        loadGoods();
    }

    // Побудова елементів інтерфейсу
    private void initUi() {
        setLayout(new BorderLayout(10, 10));

        // Таблиця товарів
        JScrollPane tableScrollPane = new JScrollPane(goodsTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // При виборі рядка заповнюємо поля форми
        goodsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int row = goodsTable.getSelectedRow();
            if (row >= 0) {
                fillFormFromRow(row);
            }
        });

        // Нижня панель: форма + кнопки
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        // Форма з рядками тип, назва, кількість, вартість, напрям руху, митний збір, митний податок
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Тип
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Тип:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(typeField, gbc);

        row++;

        // Назва
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Назва:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nameField, gbc);

        row++;

        // Кількість
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Кількість:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(quantityField, gbc);

        row++;

        // Вартість
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Вартість:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(valueField, gbc);

        row++;

        // Напрям
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Напрям:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(directionCombo, gbc);

        row++;

        // Митний збір
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Митний збір:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(customsFeeField, gbc);

        row++;

        // Митний податок
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Митний податок:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(customsTaxField, gbc);

        // Панель кнопок
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");
        JButton deleteButton = new JButton("Видалити");
        JButton clearButton = new JButton("Очистити поля");

        // Оброблення подій кнопок
        addButton.addActionListener(e -> onAddGoods());
        updateButton.addActionListener(e -> onUpdateGoods());
        deleteButton.addActionListener(e -> onDeleteGoods());
        clearButton.addActionListener(e -> clearForm());

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Завантаження всіх товарів із сервісу в таблицю
    private void loadGoods() {
        tableModel.setRowCount(0);
        for (DeclaredGoods g : customsService.getDeclaredGoods()) {
            addGoodsToTable(g);
        }
    }

    // Додавання одного товару в таблицю
    private void addGoodsToTable(DeclaredGoods g) {
        tableModel.addRow(new Object[]{
                g.getId(),
                g.getType(),
                g.getName(),
                g.getQuantity(),
                g.getValue(),
                g.getDirection(),
                g.getCustomsFee(),
                g.getCustomsTax()
        });
    }

    // Оновлення рядка таблиці для товару
    private void updateGoodsRow(int row, DeclaredGoods g) {
        tableModel.setValueAt(g.getId(), row, 0);
        tableModel.setValueAt(g.getType(), row, 1);
        tableModel.setValueAt(g.getName(), row, 2);
        tableModel.setValueAt(g.getQuantity(), row, 3);
        tableModel.setValueAt(g.getValue(), row, 4);
        tableModel.setValueAt(g.getDirection(), row, 5);
        tableModel.setValueAt(g.getCustomsFee(), row, 6);
        tableModel.setValueAt(g.getCustomsTax(), row, 7);
    }

    // Додавання нового товару
    private void onAddGoods() {
        String type = typeField.getText().trim();
        String name = nameField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String valueText = valueField.getText().trim();
        Direction direction = (Direction) directionCombo.getSelectedItem();
        String feeText = customsFeeField.getText().trim();
        String taxText = customsTaxField.getText().trim();

        try {
            int quantity = Integer.parseInt(quantityText);
            double value = Double.parseDouble(valueText);
            double fee = Double.parseDouble(feeText);
            double tax = Double.parseDouble(taxText);

            // Створення нового товару
            DeclaredGoods goods = new DeclaredGoods(type, name, quantity, value, direction, fee, tax);

            // Додавання в сервіс і таблицю
            customsService.addDeclaredGoods(goods);
            addGoodsToTable(goods);

            // Очищення форми
            clearForm();

        } catch (NumberFormatException ex) {
            showError(
                    "Кількість, вартість, митний збір і митний податок мають бути числовими.",
                    "Помилка введення"
            );
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Помилка введення");
        }
    }

    // Оновлення обраного товару
    private void onUpdateGoods() {
        int selectedRow = goodsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Оберіть товар для оновлення.", "Немає вибору");
            return;
        }

        String type = typeField.getText().trim();
        String name = nameField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String valueText = valueField.getText().trim();
        Direction direction = (Direction) directionCombo.getSelectedItem();
        String feeText = customsFeeField.getText().trim();
        String taxText = customsTaxField.getText().trim();

        try {
            int quantity = Integer.parseInt(quantityText);
            double value = Double.parseDouble(valueText);
            double fee = Double.parseDouble(feeText);
            double tax = Double.parseDouble(taxText);

            // Використання ідентифікатора старого товару
            DeclaredGoods old = customsService.getDeclaredGoods().get(selectedRow);
            long id = old.getId();

            // Створення оновленого об'єкта з попереднім ідентифікатором
            DeclaredGoods updated = new DeclaredGoods(id, type, name, quantity, value, direction, fee, tax);

            // Оновлення у сервісі й таблиці
            customsService.updateDeclaredGoods(selectedRow, updated);
            updateGoodsRow(selectedRow, updated);

        } catch (NumberFormatException ex) {
            showError(
                    "Кількість, вартість, митний збір і митний податок мають бути числовими.",
                    "Помилка введення"
            );
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Помилка введення");
        }
    }

    // Видалення обраного товару
    private void onDeleteGoods() {
        int selectedRow = goodsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Оберіть товар для видалення.", "Немає вибору");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Ви впевнені, що хочете видалити обраний товар?",
                "Підтвердження",
                JOptionPane.YES_NO_OPTION
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        // Видалення із сервісу і таблиці
        customsService.removeDeclaredGoods(selectedRow);
        tableModel.removeRow(selectedRow);

        // Очищення форми
        clearForm();
    }

    // Заповнення форми з рядка таблиці
    private void fillFormFromRow(int row) {
        typeField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        quantityField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        valueField.setText(String.valueOf(tableModel.getValueAt(row, 4)));

        Object dirValue = tableModel.getValueAt(row, 5);
        if (dirValue instanceof Direction) {
            directionCombo.setSelectedItem(dirValue);
        } else if (dirValue != null) {
            try {
                directionCombo.setSelectedItem(Direction.valueOf(dirValue.toString()));
            } catch (IllegalArgumentException ignored) {}
        }

        customsFeeField.setText(String.valueOf(tableModel.getValueAt(row, 6)));
        customsTaxField.setText(String.valueOf(tableModel.getValueAt(row, 7)));
    }

    // Очищення форми
    private void clearForm() {
        typeField.setText("");
        nameField.setText("");
        quantityField.setText("");
        valueField.setText("");
        customsFeeField.setText("");
        customsTaxField.setText("");
        directionCombo.setSelectedIndex(0);
        goodsTable.clearSelection();
    }

    // Показ повідомлення про помилку
    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    // Показ попередження
    private void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    // Оновлення таблиці після завантаження з файлу або інших подій
    public void reloadTable() {
        loadGoods();
    }
}