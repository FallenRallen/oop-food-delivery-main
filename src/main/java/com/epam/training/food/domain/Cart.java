package com.epam.training.food.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Cart {
    private List<OrderItem> orderItems;
    private BigDecimal price;

    public Cart() {
    }

    private Cart(List<OrderItem> orderItems, BigDecimal price) {
        this.orderItems = orderItems;
        this.price = price;
    }

    public static Cart getEmptyCart() {
        return new Cart(new ArrayList<>(), BigDecimal.ZERO);
    }


    public void updateFood(Food food, int pieces) {
    
        java.util.Optional<OrderItem> existingItem = orderItems.stream()
                .filter(item -> item.getFood().getName().equalsIgnoreCase(food.getName()))
                .findFirst();

        if (pieces == 0) {
        
        existingItem.ifPresent(item -> orderItems.remove(item));
        } else {
            if (existingItem.isPresent()) {
            
                OrderItem item = existingItem.get();
                item.setAmount(pieces);
                item.setPrice(food.getPrice().multiply(java.math.BigDecimal.valueOf(pieces)));
            } else {
            
                OrderItem newItem = new OrderItem(food, pieces, food.getPrice().multiply(java.math.BigDecimal.valueOf(pieces)));
                orderItems.add(newItem);
            }
        }
    
        this.price = orderItems.stream()
                .map(OrderItem::getPrice)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }

    private void recalculateTotal() {
        this.price = orderItems.stream()
                .map(OrderItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
        recalculateTotal(); // Asegurar balance si se cambia la lista completa
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cart cart = (Cart) o;
        return Objects.equals(orderItems, cart.orderItems) && Objects.equals(price, cart.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderItems, price);
    }
}