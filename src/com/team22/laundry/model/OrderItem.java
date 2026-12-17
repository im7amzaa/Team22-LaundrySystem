package com.team22.laundry.model;

public class OrderItem {
    private int detailId;
    private int orderId;
    private int serviceId;
    private int quantity;
    private double subtotal;

    public OrderItem(int detailId, int orderId, int serviceId, int quantity, double subtotal) {
        this.detailId = detailId;
        this.orderId = orderId;
        this.serviceId = serviceId;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public int getDetailId() { return detailId; }
    public void setDetailId(int detailId) { this.detailId = detailId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    @Override
    public String toString() {
        return "  detail#" + detailId + " | service#" + serviceId + " | qty=" + quantity
                + " | subtotal=" + String.format("%.2f", subtotal);
    }
}
