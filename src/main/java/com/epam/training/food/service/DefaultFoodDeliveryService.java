package com.epam.training.food.service;

import java.math.BigDecimal;
import java.util.List;

import com.epam.training.food.data.FileDataStore;
import com.epam.training.food.domain.Cart;
import com.epam.training.food.domain.Credentials;
import com.epam.training.food.domain.Customer;
import com.epam.training.food.domain.Food;
import com.epam.training.food.domain.Order;
import com.epam.training.food.domain.OrderItem;

public class DefaultFoodDeliveryService implements FoodDeliveryService {
    private final FileDataStore fileDataStore;

    public DefaultFoodDeliveryService(FileDataStore fileDataStore) {
        this.fileDataStore = fileDataStore;
    }

    @Override
    public Customer authenticate(Credentials credentials) throws AuthenticationException {
        return fileDataStore.getCustomers().stream()
                .filter(c -> c.getUserName().equals(credentials.getUserName()) && 
                             c.getPassword().equals(credentials.getPassword()))
                .findFirst()
                .orElseThrow(() -> new AuthenticationException("Login failed! Invalid username or password."));
    }

    @Override
    public List<Food> listAllFood() {
        return fileDataStore.getFoods();
    }

    @Override
    public void updateCart(Customer customer, Food food, int pieces) throws LowBalanceException {
        BigDecimal potentialTotal = customer.getCart().getPrice();
        
        // Buscamos si ya existe el item para restar su precio actual antes de sumar el nuevo
        BigDecimal currentItemPrice = customer.getCart().getOrderItems().stream()
                .filter(item -> item.getFood().getName().equals(food.getName()))
                .map(OrderItem::getPrice)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        BigDecimal newItemPrice = food.getPrice().multiply(BigDecimal.valueOf(pieces));
        
        // Calculamos cuánto quedaría el total si añadiéramos esta nueva cantidad
        BigDecimal finalTotal = potentialTotal.subtract(currentItemPrice).add(newItemPrice);

        // Validación de balance con el mensaje exacto solicitado
        if (finalTotal.compareTo(customer.getBalance()) > 0) {
            throw new LowBalanceException("Unable to add current order for " + food 
                + ", as with current cart content it would exceed available balance!");
        }

        // Si pasa la validación, actualizamos el carrito físicamente
        customer.getCart().updateFood(food, pieces);
    }

    @Override
    public Order createOrder(Customer customer) throws IllegalStateException {
        Cart cart = customer.getCart();
        
        if (cart.getOrderItems().isEmpty()) {
            throw new IllegalStateException("Your cart is empty!");
        }

        // 1. Creamos la orden (el constructor de Order debe copiar los items del cart)
        Order newOrder = new Order(customer);
        
        // 2. Registramos en el DataStore (genera ID y añade a la lista global)
        Order savedOrder = fileDataStore.createOrder(newOrder);
        
        // 3. Descontamos el dinero del balance del cliente
        customer.setBalance(customer.getBalance().subtract(cart.getPrice()));
        
        // 4. Limpiamos el carrito del cliente para futuras compras
        customer.setCart(Cart.getEmptyCart());
        
        return savedOrder;
    }
}