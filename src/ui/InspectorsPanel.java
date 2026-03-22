package ui;

import model.Inspector;
import service.ICustomsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Панель для роботи з інспекторами
public class InspectorsPanel extends JPanel {
    // Сервіс роботи з даними
    private final ICustomsService customsService;

    // Модель таблиці та таблиця
    private final DefaultTableModel tableModel;
    private final JTable inspectorsTable;

    // Поля введення
    private final JTextField fullNameField;
    private final JTextField phoneField;
    private final JTextField rankField;

    // Створення панелі для роботи з інспекторами
    public InspectorsPanel(ICustomsService customsService) {
        this.customsService = customsService;

        // Налаштування моделі таблиці
        this.tableModel = new DefaultTableModel(
                new Object[]{"ПІБ", "Телефон", "Звання", "Митниця"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // таблиця тільки для перегляду
            }
        };

        // Створення таблиці на основі моделі
        this.inspectorsTable = new JTable(tableModel);
        inspectorsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);  // одна стрічка за раз
        inspectorsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);      // авто-ширина колонок
        inspectorsTable.getTableHeader().setReorderingAllowed(false);           // заборона змінювати положення колонки
        inspectorsTable.setShowGrid(true);                                      // показ сітки
        Color headerBg = UIManager.getColor("TableHeader.background");
        inspectorsTable.setGridColor(headerBg);                                 // колір сітки як у заголовку

        // Поля введення для форми
        this.fullNameField = new JTextField(30);
        this.phoneField = new JTextField(15);
        this.rankField = new JTextField(20);

        // Побудова інтерфейсу
        initUi();
        // Підвантаження інспекторів у таблицю
        loadInspectors();
    }

    // Побудова елементів інтерфейсу: таблиця, форма, кнопки
    private void initUi() {
        setLayout(new BorderLayout(10, 10));

        // Таблиця інспекторів
        JScrollPane tableScrollPane = new JScrollPane(inspectorsTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // При виборі рядка заповнюємо поля форми
        inspectorsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = inspectorsTable.getSelectedRow();
            if (row >= 0) {
                fillFormFromRow(row);
            }
        });

        // Нижня панель: форма з кнопками знизу
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        // Форма з рядками ПІБ, номер телефону, звання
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

        // Звання
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Звання:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(rankField, gbc);

        // Панель кнопок
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton addButton = new JButton("Додати");
        JButton updateButton = new JButton("Оновити");
        JButton deleteButton = new JButton("Видалити");
        JButton clearButton = new JButton("Очистити поля");

        // Оброблення подій кнопок
        addButton.addActionListener(e -> onAddInspector());
        updateButton.addActionListener(e -> onUpdateInspector());
        deleteButton.addActionListener(e -> onDeleteInspector());
        clearButton.addActionListener(e -> clearForm());

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Завантаження інспекторів із сервісу в таблицю
    private void loadInspectors() {
        tableModel.setRowCount(0);
        for (Inspector inspector : customsService.getInspectors()) {
            addInspectorToTable(inspector);
        }
    }

    // Додавання нового інспектора
    private void onAddInspector() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String rank = rankField.getText().trim();

        try {
            // Створення нового інспектора
            Inspector inspector = new Inspector(fullName, phone, rank);

            // Додавання в сервіс і таблицю
            customsService.addInspector(inspector);
            addInspectorToTable(inspector);

            // Очищення форми після успішного додавання
            clearForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Помилка введення");
        }
    }

    // Оновлення обраного інспектора
    private void onUpdateInspector() {
        int selectedRow = inspectorsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Оберіть інспектора для оновлення.", "Немає вибору");
            return;
        }

        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String rank = rankField.getText().trim();

        try {
            // Створення оновленого об'єкта
            Inspector updated = new Inspector(fullName, phone, rank);

            // Оновлення сутності у сервісі й таблиці
            customsService.updateInspector(selectedRow, updated);
            updateInspectorRow(selectedRow, updated);

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), "Помилка введення");
        }
    }

    // Видалення обраного інспектора
    private void onDeleteInspector() {
        int selectedRow = inspectorsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Оберіть інспектора для видалення.", "Немає вибору");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Ви впевнені, що хочете видалити обраного інспектора?",
                "Підтвердження",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        // Видаляємо із сервісу й таблиці
        customsService.removeInspector(selectedRow);
        tableModel.removeRow(selectedRow);
        // Очищення форму
        clearForm();
    }

    // Додавання інспектора в таблицю
    private void addInspectorToTable(Inspector inspector) {
        tableModel.addRow(new Object[]{
                inspector.getFullName(),
                inspector.getPhoneNumber(),
                inspector.getRank(),
                Inspector.getCustomsName()
        });
    }

    // Оновлення рядка таблиці
    private void updateInspectorRow(int row, Inspector inspector) {
        tableModel.setValueAt(inspector.getFullName(), row, 0);
        tableModel.setValueAt(inspector.getPhoneNumber(), row, 1);
        tableModel.setValueAt(inspector.getRank(), row, 2);
        tableModel.setValueAt(Inspector.getCustomsName(), row, 3);
    }

    // Заповнення поля форми з рядка таблиці
    private void fillFormFromRow(int row) {
        fullNameField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        rankField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
    }

    // Очищення форми
    private void clearForm() {
        fullNameField.setText("");
        phoneField.setText("");
        rankField.setText("");
        inspectorsTable.clearSelection();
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
        loadInspectors();
    }
}