package storage;

import model.Client;
import model.DeclaredGoods;
import model.Inspector;
import model.Direction;
import service.ICustomsService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Збереження та завантаження даних митниці у форматі CSV
public class CsvStorage {

    // Інспектори
    // Зберегти всіх інспекторів у файл
    public static void saveInspectors(ICustomsService service, File file) throws IOException {
        List<Inspector> inspectors = service.getInspectors();

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(writer)) {

            bw.write("fullName;phoneNumber;rank");
            bw.newLine();

            for (Inspector inspector : inspectors) {
                bw.write(inspector.getFullName());
                bw.write(';');
                bw.write(inspector.getPhoneNumber());
                bw.write(';');
                bw.write(inspector.getRank());
                bw.newLine();
            }
        }
    }

    // Завантажити інспекторів із файлу
    public static void loadInspectors(ICustomsService service, File file) throws IOException {
        if (!file.exists()) {
            throw new FileNotFoundException("Файл не знайдено: " + file.getAbsolutePath());
        }

        // очищаємо поточний список інспекторів
        service.getInspectors().clear();

        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(reader)) {

            // пропускаємо заголовок
            String line = br.readLine();

            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] parts = line.split(";", -1);
                if (parts.length < 3) continue;

                String fullName = parts[0];
                String phone = parts[1];
                String rank = parts[2];

                Inspector inspector = new Inspector(fullName, phone, rank);
                // додаємо через сервіс
                service.addInspectorFromFile(inspector);
            }
        }
    }

    // Клієнти
    // Зберегти всіх клієнтів у CSV-файл
    public static void saveClients(ICustomsService service, File file) throws IOException {
        List<Client> clients = service.getClients();

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(writer)) {

            // заголовок
            bw.write("fullName;phoneNumber;goodsId");
            bw.newLine();

            for (Client client : clients) {
                bw.write(client.getFullName());
                bw.write(';');
                bw.write(client.getPhoneNumber());
                bw.write(';');
                bw.write(Long.toString(client.getGoodsId()));
                bw.newLine();
            }
        }
    }

    // Завантажити клієнтів із файлу
    public static void loadClients(ICustomsService service, File file) throws IOException {
        if (!file.exists()) {
            throw new FileNotFoundException("Файл не знайдено: " + file.getAbsolutePath());
        }

        // очищаємо поточний список клієнтів
        service.getClients().clear();

        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(reader)) {

            // пропускаємо заголовок
            String line = br.readLine();

            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] parts = line.split(";", -1);
                if (parts.length < 3) continue;

                String fullName = parts[0];
                String phone = parts[1];
                long goodsId = Long.parseLong(parts[2]);

                Client client = new Client(fullName, phone, goodsId);
                // додаємо через сервіс
                service.addClient(client);
            }
        }
    }

    // Товари
    // Зберегти всі товари у CSV-файл
    public static void saveGoods(ICustomsService service, File file) throws IOException {
        List<DeclaredGoods> goods = service.getDeclaredGoods();

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(writer)) {

            // заголовок
            bw.write("id;type;name;quantity;value;direction;customsFee;customsTax");
            bw.newLine();

            for (DeclaredGoods g : goods) {
                bw.write(Long.toString(g.getId()));
                bw.write(';');
                bw.write(g.getType());
                bw.write(';');
                bw.write(g.getName());
                bw.write(';');
                bw.write(Integer.toString(g.getQuantity()));
                bw.write(';');
                bw.write(Double.toString(g.getValue()));
                bw.write(';');
                bw.write(g.getDirection().name());
                bw.write(';');
                bw.write(Double.toString(g.getCustomsFee()));
                bw.write(';');
                bw.write(Double.toString(g.getCustomsTax()));
                bw.newLine();
            }
        }
    }

    // Завантажити товари з файлу
    public static void loadGoods(ICustomsService service, File file) throws IOException {
        if (!file.exists()) {
            throw new FileNotFoundException("Файл не знайдено: " + file.getAbsolutePath());
        }

        // очищаємо поточний список товарів
        service.getDeclaredGoods().clear();

        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(reader)) {

            // пропускаємо заголовок
            String line = br.readLine();

            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] parts = line.split(";", -1);
                if (parts.length < 8) continue;

                long id = Long.parseLong(parts[0]);
                String type = parts[1];
                String name = parts[2];
                int quantity = Integer.parseInt(parts[3]);
                double value = Double.parseDouble(parts[4]);
                Direction direction = Direction.valueOf(parts[5]); // IMPORT / EXPORT
                double customsFee = Double.parseDouble(parts[6]);
                double customsTax = Double.parseDouble(parts[7]);

                DeclaredGoods g = new DeclaredGoods(
                        id, type, name, quantity, value, direction, customsFee, customsTax
                );

                // додаємо через сервіс
                service.addDeclaredGoods(g);
            }
        }
    }
}