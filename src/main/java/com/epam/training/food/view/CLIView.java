package com.epam.training.food.view;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import com.epam.training.food.domain.Credentials;
import com.epam.training.food.domain.Customer;
import com.epam.training.food.domain.Food;
import com.epam.training.food.domain.Order;
import com.epam.training.food.values.FoodSelection;

public class CLIView implements View {
    private final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    @Override
    public Credentials readCredentials() {
        System.out.print("Enter customer name:");
        String username = scanner.nextLine();
        System.out.print("Enter customer password:");
        String password = scanner.nextLine();
        return new Credentials(username, password);
    }

    @Override
    public void printWelcomeMessage(Customer customer) {
        System.out.printf("Welcome, %s. Your balance is: %s EUR.%n", 
                customer.getName(), customer.getBalance());
    }

    @Override
    public void printAllFoods(List<Food> foods) {
        System.out.println("\nFoods offered today:");
        for (Food f : foods) {
            System.out.printf("- %s %s EUR each%n", f.getName(), f.getPrice());
        }
    }

    @Override
    public FoodSelection readFoodSelection(List<Food> foods) {
        System.out.println("\nPlease enter the name and amount of food (separated by comma) you would like to buy:");
        String input = scanner.nextLine();

        // Si el usuario da Enter sin escribir nada, terminamos la compra
        if (input == null || input.isBlank()) {
            return FoodSelection.NONE;
        }

        try {
            String[] parts = input.split(",");
            if (parts.length != 2) return FoodSelection.NONE;

            String foodName = parts[0].trim();
            int amount = Integer.parseInt(parts[1].trim());

            return foods.stream()
                    .filter(f -> f.getName().equalsIgnoreCase(foodName))
                    .findFirst()
                    .map(f -> new FoodSelection(f, amount))
                    .orElse(FoodSelection.NONE);
        } catch (Exception e) {
            // En caso de error de formato (ej. no poner número), tratamos como fin de selección
            return FoodSelection.NONE;
        }
    }

    @Override
    public void printAddedToCart(Food food, int pieces) {
        System.out.printf("Added %d piece(s) of %s to the cart.%n", pieces, food.getName());
    }

    @Override
    public void printErrorMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void printOrderCreatedStatement(Order order, BigDecimal balance) {
        // Obtenemos la lista de nombres. toString() de List ya pone los corchetes [A, B]
        List<String> items = order.getOrderItems().stream()
                .map(item -> item.getFood().getName())
                .collect(Collectors.toList());

        System.out.printf("Order (items: %s, price: %s EUR, timestamp: %s) has been confirmed.%n",
                items, 
                order.getPrice(), 
                order.getTimestampCreated().format(FORMATTER));
        System.out.printf("Your balance is %s EUR.%n", balance);
        System.out.println("Thank you for your purchase.");
    }
}