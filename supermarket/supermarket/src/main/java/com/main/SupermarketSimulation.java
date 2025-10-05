package com.main;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SupermarketSimulation {

    private ConcurrentLinkedQueue<Customer> regularQueue;
    private ConcurrentLinkedQueue<Customer> expressQueue;
    private ConcurrentLinkedQueue<Customer> vipQueue;
    private List<Thread> counterThreads;
    private Random random;
    private List<Customer> allCustomers;
    private List<Item> inventory;
    private int customerIdCounter;

    public SupermarketSimulation(int regularCounters, int expressCounters, int vipCounters) {
        this.regularQueue = new ConcurrentLinkedQueue<>();
        this.expressQueue = new ConcurrentLinkedQueue<>();
        this.vipQueue = new ConcurrentLinkedQueue<>();
        this.counterThreads = new ArrayList<>();
        this.random = new Random();
        this.allCustomers = new ArrayList<>();
        this.inventory = new ArrayList<>();
        this.customerIdCounter = 1;

        initializeInventory();
        initializeCounters(regularCounters, expressCounters, vipCounters);
    }

    private void initializeInventory() {
        String[] items = {"Milk", "Bread", "Eggs", "Cheese", "Juice", "Apple"};
        for (int i = 0; i < items.length; i++) {
            inventory.add(new Item(i + 1, items[i], random.nextDouble() * 10));
        }
    }

    private void initializeCounters(int regular, int express, int vip) {
        for (int i = 0; i < regular; i++) {
            CheckoutQueue counter = new CheckoutQueue(i + 1, regularQueue, "Regular");
            Thread thread = new Thread(counter);
            counterThreads.add(thread);
            thread.start();
        }
        for (int i = 0; i < express; i++) {
            CheckoutQueue counter = new CheckoutQueue(i + regular + 1, expressQueue, "Express");
            Thread thread = new Thread(counter);
            counterThreads.add(thread);
            thread.start();
        }
        for (int i = 0; i < vip; i++) {
            CheckoutQueue counter = new CheckoutQueue(i + regular + express + 1, vipQueue, "VIP");
            Thread thread = new Thread(counter);
            counterThreads.add(thread);
            thread.start();
        }
    }

    public void runSimulation(int durationSeconds) {
        System.out.println("Starting supermarket simulation for " + durationSeconds + " seconds...");
        long endTime = System.currentTimeMillis() + durationSeconds * 1000;

        while (System.currentTimeMillis() < endTime) {
            generateCustomer();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        stopCounters();
        printResults();
    }

    private void generateCustomer() {
        Customer customer = new Customer(customerIdCounter++);
        int itemCount = random.nextInt(1, 31);

        for (int i = 0; i < itemCount; i++) {
            Item item = inventory.get(random.nextInt(inventory.size()));
            if (item.decreaseStock(1)) {
                customer.addItem(item);
            }
        }
        allCustomers.add(customer);

        // Precise queue routing
        if (itemCount <= 5) {
            expressQueue.add(customer);
            customer.setQueueType(" Express ");
            System.out.printf("Customer %d with %d items added to Express Queue%n", customer.getId(), itemCount);
        } else if (random.nextDouble() < 0.3) {
            vipQueue.add(customer);
            customer.setQueueType(" VIP     ");
            System.out.printf("Customer %d with %d items added to VIP Queue%n", customer.getId(), itemCount);
        } else {
            regularQueue.add(customer);
            customer.setQueueType(" Regular ");
            System.out.printf("Customer %d with %d items added to Regular Queue%n", customer.getId(), itemCount);
        }
    }

    private void stopCounters() {
        for (Thread thread : counterThreads) {
            thread.interrupt();
        }
    }
    
    private void printAverageWaitTime(){
        long totalWaitTime = 0;
        int customerCount = allCustomers.size();
        for (Customer customer : allCustomers) {
            totalWaitTime += customer.getWaitTime();
        }
        
        double averageWaitTime = (double) totalWaitTime / customerCount;
        System.out.printf("Average Wait Time per Customer: %.2f ms%n", averageWaitTime);
    }

    private void printResults() {
        System.out.println("\nSimulation Results:");
        for (Customer customer : allCustomers) {
            long waitTime = Math.max(0, customer.getWaitTime());
            long totalTime = Math.max(0, customer.getTotalTime());
            int itemCount = customer.getSelectedItems().size();

            System.out.printf("Customer %d | Items: %d | Queue: %s | Wait Time = %dms, Total Time = %dms%n",
                    customer.getId(), itemCount, customer.getQueueType(), waitTime, totalTime);
        }
        System.out.println();
        
        printAverageWaitTime();

        System.out.println("\nRemaining Inventory:");
        for (Item item : inventory) {
            System.out.printf("%s: %d remaining out of %d%n", item.getName(), item.getStockQuantity(), Item.INITIAL_STOCK);
        }
    }

}
