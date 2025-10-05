package com.main;

import java.util.concurrent.ConcurrentLinkedQueue;
public class CheckoutQueue implements Runnable {

    private ConcurrentLinkedQueue<Customer> queue;
    private int counterId;
    private boolean isRunning;
    private String queueType;

    public CheckoutQueue(int counterId, ConcurrentLinkedQueue<Customer> queue, String queueType) {
        this.counterId = counterId;
        this.queue = queue;
        this.queueType = queueType;
        this.isRunning = true;
    }

    public void stop() {
        isRunning = false;
    }

    @Override
    public void run() {
        while (isRunning) {
            processCustomer();
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void processCustomer() {
        long cumulativeProcessingTime = 0;
        for (Customer customer : queue) {
            // Ensure only one counter processes this customer
            cumulativeProcessingTime = customer.getProcessingTime();
            if (!customer.isProcessed()) {
                if (customer.startProcessing()) {
                    long startTime = System.currentTimeMillis();
                    customer.setCheckoutStartTime(startTime + cumulativeProcessingTime);

                    // Simulate processing time
                    try {
                        Thread.sleep(customer.getProcessingTime());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    long endTime = System.currentTimeMillis();
                    customer.setCheckoutEndTime(endTime + customer.getProcessingTime());

                    System.out.printf("Counter %d completed customer %d from %s Queue%n",
                            counterId, customer.getId(), queueType);

                    // Remove from queue after processing
                    queue.remove(customer);
                    break;
                }
            }
        }
    }
}
