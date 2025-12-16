package project;

import java.util.*;

public class Order implements Taxable {

    public static List<OrderItem> cart = new ArrayList<>();

    public void addItem(Item item, int qty) throws OutOfStockException {
        item.buy(qty);
        cart.add(new OrderItem(item, qty));
    }

    public double getSubtotal() {
        return cart.stream().mapToDouble(OrderItem::getTotal).sum();
    }

    @Override
    public double calculateTax(double amount) {
        return amount * GST;
    }
}
