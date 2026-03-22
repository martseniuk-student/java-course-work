package storage;

import model.Client;
import model.DeclaredGoods;
import model.Direction;
import model.Inspector;
import service.ICustomsService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Збереження та завантаження даних митниці у простий TXT-формат (сепарація за допомогою табуляції)
public class TxtStorage {

    private static final String SEP = "\t";

    // Інспектори
    // Зберегти всіх інспекторів у файл
    public static void saveInspectors(ICustomsService service, File file) throws IOException {
        List<Inspector> inspectors = service.getInspectors();

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(writer)) {

            // заголовок
            bw.write("fullName" + SEP + "phoneNumber" + SEP + "rank");
            bw.newLine();

            for (Inspector inspector : inspectors) {
                bw.write(inspector.getFullName());
                bw.write(SEP);
                bw.write(inspector.getPhoneNumber());
                bw.write(SEP);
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

                String[] parts = line.split(SEP, -1);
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
    // Зберегти всіх клієнтів у файл
    public static void saveClients(ICustomsService service, File file) throws IOException {
        List<Client> clients = service.getClients();

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(writer)) {

            // заголовок
            bw.write("fullName" + SEP + "phoneNumber" + SEP + "goodsId");
            bw.newLine();

            for (Client client : clients) {
                bw.write(client.getFullName());
                bw.write(SEP);
                bw.write(client.getPhoneNumber());
                bw.write(SEP);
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

            String line = br.readLine(); // заголовок

            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] parts = line.split(SEP, -1);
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
    // Зберегти всі декларовані товари у файл
    public static void saveGoods(ICustomsService service, File file) throws IOException {
        List<DeclaredGoods> goods = service.getDeclaredGoods();

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(writer)) {

            bw.write("id" + SEP + "type" + SEP + "name" + SEP + "quantity" + SEP +
                    "value" + SEP + "direction" + SEP + "customsFee" + SEP + "customsTax");
            bw.newLine();

            for (DeclaredGoods g : goods) {
                bw.write(Long.toString(g.getId())); bw.write(SEP);
                bw.write(g.getType());              bw.write(SEP);
                bw.write(g.getName());              bw.write(SEP);
                bw.write(Integer.toString(g.getQuantity())); bw.write(SEP);
                bw.write(Double.toString(g.getValue()));     bw.write(SEP);
                bw.write(g.getDirection().name());           bw.write(SEP);
                bw.write(Double.toString(g.getCustomsFee()));bw.write(SEP);
                bw.write(Double.toString(g.getCustomsTax()));
                bw.newLine();
            }
        }
    }

    // Завантажити декларовані товари із файлу
    public static void loadGoods(ICustomsService service, File file) throws IOException {
        if (!file.exists()) {
            throw new FileNotFoundException("Файл не знайдено: " + file.getAbsolutePath());
        }

        // очищаємо поточний список товарів
        service.getDeclaredGoods().clear();

        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(reader)) {

            String line = br.readLine(); // заголовок

            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] parts = line.split(SEP, -1);
                if (parts.length < 8) continue;

                long id = Long.parseLong(parts[0]);
                String type = parts[1];
                String name = parts[2];
                int quantity = Integer.parseInt(parts[3]);
                double value = Double.parseDouble(parts[4]);
                Direction direction = Direction.valueOf(parts[5]);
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