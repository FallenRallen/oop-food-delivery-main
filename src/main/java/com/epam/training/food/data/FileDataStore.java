package com.epam.training.food.data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.epam.training.food.domain.Cart;
import com.epam.training.food.domain.Customer;
import com.epam.training.food.domain.Food;
import com.epam.training.food.domain.Order;
import com.epam.training.food.domain.OrderItem;

public class FileDataStore implements DataStore {
    private final String inputFolderPath;
    private List<Customer> customers = new ArrayList<>();
    private List<Food> foods = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public FileDataStore(String inputFolderPath) {
        this.inputFolderPath = inputFolderPath;
    }

    public void init() {
        this.customers = loadCustomers();
        this.foods = loadFoods();
    }

    private List<Food> loadFoods() {
        try {
            return Files.lines(Paths.get(inputFolderPath, "foods.csv"))
                .map(line -> line.split(","))
                .map(parts -> new Food.Builder()
                    .name(parts[0])
                    .calorie(new BigDecimal(parts[1]))
                    .description(parts[2])
                    .price(new BigDecimal(parts[3]))
                    .build())
                .collect(Collectors.toList());
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

private List<Customer> loadCustomers() {
        List<Customer> loadedCustomers = new ArrayList<>();
        Path path = Paths.get(inputFolderPath, "customers.csv");

        if (!Files.exists(path)) return loadedCustomers;

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    loadedCustomers.add(new Customer.Builder()
                            .userName(parts[0].trim())
                            .password(parts[1].trim())
                            .id(Long.parseLong(parts[2].trim()))
                            .name(parts[3].trim())
                            .balance(new BigDecimal(parts[4].trim()))
                            .cart(Cart.getEmptyCart())
                            .build());
                }
            }
        } catch (IOException | NumberFormatException e) {
            // Silencioso en producción o logueado a un archivo
        }
        return loadedCustomers;
    }

    @Override public List<Customer> getCustomers() { return customers; }
    @Override public List<Food> getFoods() { return foods; }
    @Override public List<Order> getOrders() { return orders; }

    @Override
    public Order createOrder(Order order) {
        // Generar ID incremental basado en el máximo actual
        long nextId = orders.stream()
                .mapToLong(Order::getOrderId)
                .max().orElse(0L) + 1;
        
        order.setOrderId(nextId);
        orders.add(order);
        return order;
    }

@Override
    public void writeOrders() {
        Path path = Paths.get(inputFolderPath, "orders.csv");
        // Usamos APPEND para no borrar las órdenes de sesiones anteriores si el archivo ya existe
        try (BufferedWriter writer = Files.newBufferedWriter(path, 
                java.nio.file.StandardOpenOption.CREATE, 
                java.nio.file.StandardOpenOption.APPEND)) {
            
            for (Order order : orders) {
                for (OrderItem item : order.getOrderItems()) {
                    // Formato: OrderId;CustomerId;ItemName;Pieces;ItemPrice;Timestamp;TotalOrderPrice
                    String line = String.format("%d;%d;%s;%d;%s;%s;%s",
                        order.getOrderId(),
                        order.getCustomerId(),
                        item.getFood().getName(),
                        item.getPieces(),
                        item.getPrice(),
                        order.getTimestampCreated().format(DATE_FORMATTER),
                        order.getPrice());
                    writer.write(line);
                    writer.newLine();
                }
            }
            // Importante: Limpiamos la lista después de escribir para no duplicar si se llama dos veces
            orders.clear(); 
        } catch (IOException e) {
            System.err.println("Error al escribir orders.csv: " + e.getMessage());
        }
    }
}