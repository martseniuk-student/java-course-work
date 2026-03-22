package ui;

import service.CustomsService;
import service.ICustomsService;
import storage.CsvStorage;
import storage.TxtStorage;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

// Головне вікно застосунку
public class CustomsApp extends JFrame {
    // Сервіс для роботи з даними
    private final ICustomsService customsService;
    // Вкладки інтерфейсу
    private final JTabbedPane tabbedPane;

    // Посилання на панелі вкладок
    private InspectorsPanel inspectorsPanel;
    private ClientsPanel clientsPanel;
    private GoodsPanel goodsPanel;
    private QueriesPanel queriesPanel;

    // Конструктор головного вікна
    public CustomsApp() {
        this.customsService = new CustomsService();
        this.tabbedPane = new JTabbedPane();

        initUi();
    }

    // Ініціалізація графічного інтерфейсу вікна
    private void initUi() {
        setTitle("Митниця");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initMenuBar();
        initTabs();

        add(tabbedPane, BorderLayout.CENTER);
    }

    // Створення меню "Файл" з підменю для CSV і TXT
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");

        // Підменю "Зберегти як..."
        JMenu saveAsMenu = new JMenu("Зберегти як...");
        JMenuItem saveCsvItem = new JMenuItem("CSV");
        JMenuItem saveTxtItem = new JMenuItem("TXT");

        saveCsvItem.addActionListener(e -> onSaveCsv());
        saveTxtItem.addActionListener(e -> onSaveTxt());

        saveAsMenu.add(saveCsvItem);
        saveAsMenu.add(saveTxtItem);

        // Підменю "Завантажити..."
        JMenu loadMenu = new JMenu("Завантажити...");
        JMenuItem loadCsvItem = new JMenuItem("CSV");
        JMenuItem loadTxtItem = new JMenuItem("TXT");

        loadCsvItem.addActionListener(e -> onLoadCsv());
        loadTxtItem.addActionListener(e -> onLoadTxt());

        loadMenu.add(loadCsvItem);
        loadMenu.add(loadTxtItem);

        // Пункт "Вихід"
        JMenuItem exitItem = new JMenuItem("Вихід");
        exitItem.addActionListener(e -> System.exit(0));

        // Додаємо все в меню "Файл"
        fileMenu.add(saveAsMenu);
        fileMenu.add(loadMenu);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    // Створення вкладок (інспектори, клієнти, товари, запити)
    private void initTabs() {
        inspectorsPanel = new InspectorsPanel(customsService);
        clientsPanel = new ClientsPanel(customsService);
        goodsPanel = new GoodsPanel(customsService);
        queriesPanel = new QueriesPanel(customsService);

        tabbedPane.addTab("Інспектори", inspectorsPanel);
        tabbedPane.addTab("Клієнти", clientsPanel);
        tabbedPane.addTab("Товари", goodsPanel);
        tabbedPane.addTab("Запити", queriesPanel);
    }

    // Допоміжний метод вибору папки через діалог (відкривається в папці проєкту)
    private File chooseDirectory(String title, boolean saveDialog) {
        File projectDir = new File(System.getProperty("user.dir")); // каталог, звідки запускається програма

        JFileChooser chooser = new JFileChooser(projectDir);
        chooser.setDialogTitle(title);
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        int result = saveDialog
                ? chooser.showSaveDialog(this)
                : chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        return chooser.getSelectedFile();
    }

    // Показ інформаційного повідомлення
    private void showInfo(String message, String title) {
        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Показ повідомлення про помилку
    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Збереження всіх даних у три CSV-файли в обраній папці
    private void onSaveCsv() {
        File dir = chooseDirectory("Виберіть папку для збереження CSV-файлів", true);
        if (dir == null) {
            return;
        }

        File inspectorsFile = new File(dir, "inspectors.csv");
        File clientsFile = new File(dir, "clients.csv");
        File goodsFile = new File(dir, "goods.csv");

        try {
            CsvStorage.saveInspectors(customsService, inspectorsFile);
            CsvStorage.saveClients(customsService, clientsFile);
            CsvStorage.saveGoods(customsService, goodsFile);

            showInfo(
                    "Дані збережено у файли:\n" +
                            inspectorsFile.getName() + "\n" +
                            clientsFile.getName() + "\n" +
                            goodsFile.getName(),
                    "Збереження завершено"
            );
        } catch (IOException ex) {
            showError("Помилка збереження: " + ex.getMessage(), "Помилка");
        }
    }

    // Завантаження даних із трьох CSV-файлів з обраної папки
    private void onLoadCsv() {
        File dir = chooseDirectory("Виберіть папку з CSV-файлами", false);
        if (dir == null) {
            return;
        }

        File inspectorsFile = new File(dir, "inspectors.csv");
        File clientsFile = new File(dir, "clients.csv");
        File goodsFile = new File(dir, "goods.csv");

        try {
            if (inspectorsFile.exists()) {
                CsvStorage.loadInspectors(customsService, inspectorsFile);
            }
            if (clientsFile.exists()) {
                CsvStorage.loadClients(customsService, clientsFile);
            }
            if (goodsFile.exists()) {
                CsvStorage.loadGoods(customsService, goodsFile);
            }

            // оновлюємо таблиці у вкладках
            if (inspectorsPanel != null) {
                inspectorsPanel.reloadTable();
            }
            if (goodsPanel != null) {
                goodsPanel.reloadTable();
            }
            if (clientsPanel != null) {
                clientsPanel.reloadGoodsIds();
                clientsPanel.reloadTable();
            }
            if (queriesPanel != null) {
                // оновити назви товарів та результати запитів
                queriesPanel.reloadData();
            }

            showInfo("Дані завантажено з CSV-файлів.", "Завантаження завершено");
        } catch (IOException ex) {
            showError("Помилка завантаження: " + ex.getMessage(), "Помилка");
        }
    }

    // Збереження всіх даних у три TXT-файли в обраній папці
    private void onSaveTxt() {
        File dir = chooseDirectory("Виберіть папку для збереження TXT-файлів", true);
        if (dir == null) {
            return;
        }

        File inspectorsFile = new File(dir, "inspectors.txt");
        File clientsFile = new File(dir, "clients.txt");
        File goodsFile = new File(dir, "goods.txt");

        try {
            TxtStorage.saveInspectors(customsService, inspectorsFile);
            TxtStorage.saveClients(customsService, clientsFile);
            TxtStorage.saveGoods(customsService, goodsFile);

            showInfo(
                    "Дані збережено у файли:\n" +
                            inspectorsFile.getName() + "\n" +
                            clientsFile.getName() + "\n" +
                            goodsFile.getName(),
                    "Збереження завершено"
            );
        } catch (IOException ex) {
            showError("Помилка збереження: " + ex.getMessage(), "Помилка");
        }
    }

    // Завантаження даних із трьох TXT-файлів з обраної папки
    private void onLoadTxt() {
        File dir = chooseDirectory("Виберіть папку з TXT-файлами", false);
        if (dir == null) {
            return;
        }

        File inspectorsFile = new File(dir, "inspectors.txt");
        File clientsFile = new File(dir, "clients.txt");
        File goodsFile = new File(dir, "goods.txt");

        try {
            if (inspectorsFile.exists()) {
                TxtStorage.loadInspectors(customsService, inspectorsFile);
            }
            if (clientsFile.exists()) {
                TxtStorage.loadClients(customsService, clientsFile);
            }
            if (goodsFile.exists()) {
                TxtStorage.loadGoods(customsService, goodsFile);
            }

            // оновлюємо таблиці у вкладках
            if (inspectorsPanel != null) {
                inspectorsPanel.reloadTable();
            }
            if (goodsPanel != null) {
                goodsPanel.reloadTable();
            }
            if (clientsPanel != null) {
                clientsPanel.reloadGoodsIds();
                clientsPanel.reloadTable();
            }
            if (queriesPanel != null) {
                queriesPanel.reloadData();
            }

            showInfo("Дані завантажено з TXT-файлів.", "Завантаження завершено");
        } catch (IOException ex) {
            showError("Помилка завантаження: " + ex.getMessage(), "Помилка");
        }
    }

    // Точка входу в програму
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CustomsApp frame = new CustomsApp();
            frame.setVisible(true);
        });
    }
}