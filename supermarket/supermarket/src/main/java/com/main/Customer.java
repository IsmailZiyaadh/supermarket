package com.main;

import java.util.*;


public class Customer {

    private int id;
    private List<Item> selectedItems;
    private long arrivalTime;
    private long checkoutStartTime;
    private long checkoutEndTime;
    private volatile boolean isBeingProcessed = false;
    private String queueType;

    public boolean isIsBeingProcessed() {
        return isBeingProcessed;
    }

    public void setIsBeingProcessed(boolean isBeingProcessed) {
        this.isBeingProcessed = isBeingProcessed;
    }

    public String getQueueType() {
        return queueType;
    }

    public void setQueueType(String queueType) {
        this.queueType = queueType;
    }

    public Customer(int id) {
        this.id = id;
        this.selectedItems = new ArrayList<>();
        this.arrivalTime = System.currentTimeMillis();
    }

    public void addItem(Item item) {
        selectedItems.add(item);
    }

    public int getId() {
        return id;
    }

    public List<Item> getSelectedItems() {
        return selectedItems;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    // Calculate processing time for the customer based on items
    public long getProcessingTime() {
        return selectedItems.size() * 2L; // 2ms per item
    }

    public synchronized boolean startProcessing() {
        if (!isBeingProcessed) {
            isBeingProcessed = true;
            checkoutStartTime = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    public synchronized void endProcessing() {
        isBeingProcessed = false;
        checkoutEndTime = System.currentTimeMillis();
    }

    public void setCheckoutStartTime(long startTime) {
        this.checkoutStartTime = startTime;
    }

    public void setCheckoutEndTime(long endTime) {
        this.checkoutEndTime = endTime;
    }

    public long getWaitTime() {
        if(checkoutStartTime > 0 && arrivalTime > 0){
            return Math.max(0, checkoutStartTime - arrivalTime);
        }
        return 0;
    }

    public long getTotalTime() {
        if(checkoutEndTime > 0 && arrivalTime > 0){
        return checkoutEndTime - arrivalTime;
        }
        return 0;
    }

    public boolean isProcessed() {
        return isBeingProcessed;
    }
}