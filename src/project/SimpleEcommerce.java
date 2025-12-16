package project;

import java.io.*;
import java.util.*;

public class SimpleEcommerce {

    static Map<String, Item> products = new HashMap<>();
    static Map<String, Map<String, Integer>> coupons = new HashMap<>();

    static int invoiceId = 1001;

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {

            loadProducts();
            loadCoupons();

            Customer customer = new Customer("Guest");
            Order order = new Order();

            while (true) {
                System.out.println("\n1. Add to Cart");
                System.out.println("2. View Cart");
                System.out.println("3. Checkout");
                System.out.println("4. Exit");
                System.out.print("Choice: ");
                int ch = sc.nextInt();

              
                if (ch == 1) {

                    System.out.println("\nAvailable Products:");
                    products.values().forEach(p ->
                        System.out.println(
                            p.id + " | " + p.name +
                            " | Rs." + p.price +
                            " | Available Qty: " + p.stock
                        )
                    );

                    System.out.print("Enter product id: ");
                    String id = sc.next();

                    Item selected = products.get(id);
                    if (selected == null) {
                        System.out.println("Invalid product ID");
                        continue;
                    }

                    System.out.print("Quantity to buy: ");
                    int qty = sc.nextInt();

                    order.addItem(selected, qty);
                    System.out.println("Item added to cart successfully");
                }

              
                else if (ch == 2) {

                    System.out.println("\n--- CART DETAILS ---");

                    if (Order.cart.isEmpty()) {
                        System.out.println("Cart is empty");
                        continue;
                    }

                    for (OrderItem oi : Order.cart) {

                        System.out.println(
                            oi.item.name + " x " + oi.qty +
                            " = Rs." + oi.getTotal()
                        );

                        System.out.println("  Available Coupons:");

                        Map<String, Integer> productCoupons =
                                coupons.get(oi.item.id);

                        if (productCoupons == null ||
                            productCoupons.isEmpty()) {

                            System.out.println("   No coupons available");

                        } else {
                            productCoupons.forEach((code, discount) ->
                                System.out.println(
                                    "   - " + code +
                                    " (" + discount + "% off)"
                                )
                            );
                        }
                    }
                }

                else if (ch == 3) {

                    if (Order.cart.isEmpty()) {
                        System.out.println("Cart is empty. Cannot checkout.");
                        continue;
                    }

                    System.out.print("Enter coupon code: ");
                    String code = sc.next();

                    double subtotal = order.getSubtotal();
                    double discount = applyCoupon(code, order);
                    double gst = order.calculateTax(subtotal - discount);
                    double total = subtotal - discount + gst;

                    generateInvoice(customer, subtotal, discount, gst, total);
                    break;
                }

                else {
                    break;
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    static void loadProducts() throws Exception {
        BufferedReader br = new BufferedReader(new FileReader("products.csv"));
        br.readLine(); 
        String line;

        while ((line = br.readLine()) != null) {
            String[] p = line.split(",");

            if (p.length != 4) {
                System.out.println("Invalid product row: " + line);
                continue;
            }

            products.put(
                p[0],
                new Item(
                    p[0], p[1],
                    Double.parseDouble(p[2]),
                    Integer.parseInt(p[3])
                )
            );
        }
        br.close();
    }
   static void loadCoupons() throws Exception {
    BufferedReader br = new BufferedReader(new FileReader("coupons.csv"));
    br.readLine(); 
    String line;

    while ((line = br.readLine()) != null) {

        line = line.trim();             
        if (line.isEmpty()) continue;   

        String[] c = line.split(",");

        if (c.length != 3) {
            System.out.println("Invalid coupon row skipped: " + line);
            continue;
        }

        String productId = c[0].trim();
        String code = c[1].trim();
        int discount = Integer.parseInt(c[2].trim());

        coupons.putIfAbsent(productId, new HashMap<>());
        coupons.get(productId).put(code, discount);
    }
    br.close();
}
    static double applyCoupon(String code, Order order)
            throws InvalidCouponException {

        for (OrderItem oi : Order.cart) {

            Map<String, Integer> productCoupons =
                    coupons.get(oi.item.id);

            if (productCoupons != null &&
                productCoupons.containsKey(code)) {

                int discount = productCoupons.get(code);
                return oi.getTotal() * discount / 100.0;
            }
        }

        throw new InvalidCouponException(
            "Invalid coupon for products in cart"
        );
    }
    static void generateInvoice(Customer c,
                                double sub, double dis,
                                double gst, double total)
            throws Exception {

        String file = "invoice_" + invoiceId++ + ".txt";
        PrintWriter pw = new PrintWriter(file);

        pw.println("Customer: " + c.name);
        pw.println("Subtotal: " + sub);
        pw.println("Discount: " + dis);
        pw.println("GST: " + gst);
        pw.println("Total: " + total);

        pw.close();
        System.out.println("Invoice generated: " + file);
    }
}