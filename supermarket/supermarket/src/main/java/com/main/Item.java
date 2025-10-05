package com.main;

public class Item {

    private int id;
    private String name;
    private double price;
    private int stockQuantity;
    public static final int INITIAL_STOCK = 800;

    public Item(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stockQuantity = INITIAL_STOCK;
    }

    public synchronized boolean decreaseStock(int quantity) {
        if (stockQuantity >= quantity) {
            stockQuantity -= quantity;
            return true;
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }
}