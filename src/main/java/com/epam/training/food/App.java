package com.epam.training.food;

import com.epam.training.food.data.FileDataStore;
import com.epam.training.food.domain.Customer;
import com.epam.training.food.domain.Order;
import com.epam.training.food.service.AuthenticationException;
import com.epam.training.food.service.DefaultFoodDeliveryService;
import com.epam.training.food.service.FoodDeliveryService;
import com.epam.training.food.service.LowBalanceException;
import com.epam.training.food.values.FoodSelection;
import com.epam.training.food.view.CLIView;
import com.epam.training.food.view.View;

public class App {
    private static final String BASE_PATH = "C:\\Users\\Ralle\\Documents\\Github\\oop-food-delivery-main\\test";

    public static void main(String[] args) {
        // 1. Inicialización de datos (Punto 1 de las instrucciones)
        FileDataStore fileDataStore = new FileDataStore(BASE_PATH);
        fileDataStore.init();

        FoodDeliveryService service = new DefaultFoodDeliveryService(fileDataStore);
        View view = new CLIView();

        try {
            // 2. Autenticación (Punto 2)
            Customer customer = service.authenticate(view.readCredentials());
            view.printWelcomeMessage(customer);

            // 3. Listar comidas (Punto 3)
            view.printAllFoods(service.listAllFood());

            // 4. Bucle de compra (Punto 4 y 5a)
            boolean isShopping = true;
            while (isShopping) {
                // El usuario selecciona comida y cantidad
                FoodSelection selection = view.readFoodSelection(service.listAllFood());

                // Si el input es vacío, se asume que no desea seguir comprando (Punto 5b)
                if (selection == FoodSelection.NONE) {
                    isShopping = false;
                } else {
                    try {
                        // Actualiza el carrito: sobreescribe o elimina si es 0 (Punto 4)
                        service.updateCart(customer, selection.food(), selection.amount());
                        view.printAddedToCart(selection.food(), selection.amount());
                    } catch (LowBalanceException e) {
                        view.printErrorMessage(e.getMessage());
                    }
                }
            }

            // 5. Finalización del pedido (Punto 5b y 6)
            if (customer.getCart() != null && !customer.getCart().getOrderItems().isEmpty()) {
                // Crear la orden (Punto 5b)
                Order order = service.createOrder(customer);
                
                // Escribir en orders.csv (Punto 7)
                fileDataStore.writeOrders(); 
                
                // Imprimir detalles y agradecimiento (Punto 6)
                view.printOrderCreatedStatement(order, customer.getBalance());
            } else {
                System.out.println("No items in cart. Thank you for visiting. Goodbye!");
            }

        } catch (AuthenticationException e) {
            view.printErrorMessage(e.getMessage());
            System.out.println("Application is shutting down...");
        } catch (Exception e) {
            view.printErrorMessage("An unexpected error occurred: " + e.getMessage());
        }
    }
}