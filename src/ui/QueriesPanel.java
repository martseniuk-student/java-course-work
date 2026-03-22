package ui;

import model.DeclaredGoods;
import model.Inspector;
import model.Direction;
import service.ICustomsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Панель для виконання запитів до системи митниці
public class QueriesPanel extends JPanel {
    // Сервіс роботи з даними
    private final ICustomsService customsService;

    // Таблиця з товарами, які вивезено
    private final DefaultTableModel exportedTableModel;
    private final JTable exportedTable;

    // Таблиця зі звітами по інспекторах
    private final DefaultTableModel inspectorsTableModel;
    private final JTable inspectorsTable;

    // Комбо бокс для назв імпортованих товарів (запит "кількість ввезеного товару")
    private final DefaultComboBoxModel<String> importedNamesModel;
    private final JComboBox<String> importedNamesCombo;
    private final JLabel importedResultLabel;

    // Комбо бокс для всіх товарів (запит "сума митного податку по назві")
    private final DefaultComboBoxModel<String> taxNamesModel;
    private final JComboBox<String> taxNamesCombo;
    private final JLabel taxResultLabel;

    // Показники середнього та максимального митного збору
    private final JLabel averageFeeLabel;
    private final JLabel maxFeeLabel;

    // Створення панелі запитів
    public QueriesPanel(ICustomsService customsService) {
        this.customsService = customsService;

        // Налаштування моделі таблиці для EXPORT-товарів
        this.exportedTableModel = new DefaultTableModel(
                new Object[]{"Id", "Тип", "Назва", "Кількість", "Вартість", "Напрям", "Митний збір", "Митний податок"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.exportedTable = new JTable(exportedTableModel);
        exportedTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        exportedTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        exportedTable.getTableHeader().setReorderingAllowed(false);
        exportedTable.setShowGrid(true);
        Color headerBg = UIManager.getColor("TableHeader.background");
        exportedTable.setGridColor(headerBg);

        // Налаштування моделі таблиці для інспекторів (звіт)
        this.inspectorsTableModel = new DefaultTableModel(
                new Object[]{"ПІБ", "Телефон", "Звання", "Митниця"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.inspectorsTable = new JTable(inspectorsTableModel);
        inspectorsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inspectorsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        inspectorsTable.getTableHeader().setReorderingAllowed(false);
        inspectorsTable.setShowGrid(true);
        inspectorsTable.setGridColor(headerBg);

        // Комбо для імпортованих товарів (для запиту кількості)
        this.importedNamesModel = new DefaultComboBoxModel<>();
        this.importedNamesCombo = new JComboBox<>(importedNamesModel);
        this.importedResultLabel = new JLabel("—");

        // Комбо для всіх товарів (для запиту сумарного податку)
        this.taxNamesModel = new DefaultComboBoxModel<>();
        this.taxNamesCombo = new JComboBox<>(taxNamesModel);
        this.taxResultLabel = new JLabel("—");

        // Показники за митними зборами
        this.averageFeeLabel = new JLabel("—");
        this.maxFeeLabel = new JLabel("—");

        // Побудова інтерфейсу
        initUi();
        // Оновлення даних для комбо боксів і показників
        reloadData();
    }

    // Побудова елементів інтерфейсу
    private void initUi() {
        setLayout(new BorderLayout(10, 10));

        // Верхня панель із кнопками запитів за таблицями
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JButton btnExported = new JButton("Товари, які вивезено");
        JButton btnInspectorsReport = new JButton("Список інспекторів");

        // Оброблення подій кнопок
        btnExported.addActionListener(e -> loadExportedGoods());
        btnInspectorsReport.addActionListener(e -> loadInspectorsReport());

        topPanel.add(btnExported);
        topPanel.add(btnInspectorsReport);

        add(topPanel, BorderLayout.NORTH);

        // Центральна область з двома таблицями (з товарами які вивезено і звітом по інспекторах)
        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        centerSplit.setResizeWeight(0.5);

        JScrollPane exportedScroll = new JScrollPane(exportedTable);
        exportedScroll.setBorder(BorderFactory.createTitledBorder("Список товарів, які вивезено з країни"));

        JScrollPane inspectorsScroll = new JScrollPane(inspectorsTable);
        inspectorsScroll.setBorder(BorderFactory.createTitledBorder("Список інспекторів митниці"));

        centerSplit.setTopComponent(exportedScroll);
        centerSplit.setBottomComponent(inspectorsScroll);

        add(centerSplit, BorderLayout.CENTER);

        // Нижня панель із запитами
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Кнопка "оновити назви товарів" для комбо боксів
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        bottomPanel.add(new JLabel("Оновити назви товарів:"), gbc);

        JButton btnRefreshNames = new JButton("Оновити");
        btnRefreshNames.addActionListener(e -> reloadNamesOnly());

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        bottomPanel.add(btnRefreshNames, gbc);

        row++;

        // Кількість певного товару ввезеного в країну
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        bottomPanel.add(new JLabel("Кількість певного товару ввезеного в країну:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        bottomPanel.add(importedNamesCombo, gbc);

        JButton btnImportedQty = new JButton("Обчислити");
        btnImportedQty.addActionListener(e -> showImportedQuantity());

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        bottomPanel.add(btnImportedQty, gbc);

        gbc.gridx = 3;
        bottomPanel.add(importedResultLabel, gbc);

        row++;

        // Сумарний митний податок для певного товару
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        bottomPanel.add(new JLabel("Сумарний митний податок для певного товару:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        bottomPanel.add(taxNamesCombo, gbc);

        JButton btnTotalTax = new JButton("Обчислити");
        btnTotalTax.addActionListener(e -> showTotalTaxByName());

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        bottomPanel.add(btnTotalTax, gbc);

        gbc.gridx = 3;
        bottomPanel.add(taxResultLabel, gbc);

        row++;

        // Середній митний збір
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        bottomPanel.add(new JLabel("Середній митний збір:"), gbc);

        JButton btnAverageFee = new JButton("Обчислити");
        btnAverageFee.addActionListener(e -> showAverageFee());

        gbc.gridx = 1;
        gbc.weightx = 0;
        bottomPanel.add(btnAverageFee, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        bottomPanel.add(averageFeeLabel, gbc);

        row++;

        // Максимальний митний збір
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        bottomPanel.add(new JLabel("Найбільший митний збір:"), gbc);

        JButton btnMaxFee = new JButton("Обчислити");
        btnMaxFee.addActionListener(e -> showMaxFee());

        gbc.gridx = 1;
        gbc.weightx = 0;
        bottomPanel.add(btnMaxFee, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        bottomPanel.add(maxFeeLabel, gbc);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Загальне оновлення даних
    // Оновлення комбо боксів та очищення результатів і таблиць
    public void reloadData() {
        reloadNamesOnly();
        importedResultLabel.setText("—");
        taxResultLabel.setText("—");
        averageFeeLabel.setText("—");
        maxFeeLabel.setText("—");
        exportedTableModel.setRowCount(0);
        inspectorsTableModel.setRowCount(0);
    }

    // Оновити лише списки назв товарів у комбо боксах
    private void reloadNamesOnly() {
        reloadImportedNames();
        reloadAllGoodsNames();
    }

    // Перезавантажити назви імпортованих товарів для комбо боксу кількості
    private void reloadImportedNames() {
        importedNamesModel.removeAllElements();

        Set<String> namesSet = new HashSet<>();
        for (DeclaredGoods g : customsService.getDeclaredGoods()) {
            if (g.getDirection() == Direction.IMPORT) {
                namesSet.add(g.getName());
            }
        }

        List<String> names = new ArrayList<>(namesSet);
        names.sort(String::compareToIgnoreCase);
        for (String n : names) {
            importedNamesModel.addElement(n);
        }

        if (importedNamesModel.getSize() == 0) {
            importedNamesCombo.setSelectedItem(null);
        }
    }

    // Перезавантажити всі назви товарів для комбо боксу суми податку
    private void reloadAllGoodsNames() {
        taxNamesModel.removeAllElements();

        Set<String> namesSet = new HashSet<>();
        for (DeclaredGoods g : customsService.getDeclaredGoods()) {
            namesSet.add(g.getName());
        }

        List<String> names = new ArrayList<>(namesSet);
        names.sort(String::compareToIgnoreCase);
        for (String n : names) {
            taxNamesModel.addElement(n);
        }

        if (taxNamesModel.getSize() == 0) {
            taxNamesCombo.setSelectedItem(null);
        }
    }

    // Реалізація запитів
    // 1. Список товарів, які вивезено з країни
    private void loadExportedGoods() {
        exportedTableModel.setRowCount(0);

        for (DeclaredGoods g : customsService.findExportedGoods()) {
            exportedTableModel.addRow(new Object[]{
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
    }

    // 2. Кількість певного товару ввезеного в країну за назвою
    private void showImportedQuantity() {
        String name = (String) importedNamesCombo.getSelectedItem();
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Виберіть назву товару.",
                    "Помилка",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            int quantity = customsService.getImportedQuantityByName(name);
            importedResultLabel.setText(String.valueOf(quantity));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Помилка запиту",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // 3. Список інспекторів митниці
    private void loadInspectorsReport() {
        inspectorsTableModel.setRowCount(0);

        for (Inspector inspector : customsService.getInspectors()) {
            inspectorsTableModel.addRow(new Object[]{
                    inspector.getFullName(),
                    inspector.getPhoneNumber(),
                    inspector.getRank(),
                    Inspector.getCustomsName()
            });
        }
    }

    // 4. Сумарний митний податок для певного товару за назвою
    private void showTotalTaxByName() {
        String name = (String) taxNamesCombo.getSelectedItem();
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Виберіть назву товару.",
                    "Помилка",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            double totalTax = customsService.getTotalCustomsTaxByName(name);
            taxResultLabel.setText(String.valueOf(totalTax));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Помилка запиту",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // 5. Середній митний збір
    private void showAverageFee() {
        double avg = customsService.getAverageCustomsFee();
        averageFeeLabel.setText(String.valueOf(avg));
    }

    // 6. Найбільший митний збір
    private void showMaxFee() {
        double max = customsService.getMaxCustomsFee();
        maxFeeLabel.setText(String.valueOf(max));
    }
}