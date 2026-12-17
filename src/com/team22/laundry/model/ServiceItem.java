package com.team22.laundry.model;

public class ServiceItem {
    private int serviceId;
    private String itemName;
    private String serviceType;
    private double unitPrice;

    public ServiceItem(int serviceId, String itemName, String serviceType, double unitPrice) {
        this.serviceId = serviceId;
        this.itemName = itemName;
        this.serviceType = serviceType;
        this.unitPrice = unitPrice;
    }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        return "#" + serviceId + " | " + itemName + " (" + serviceType + ") | " + String.format("%.2f", unitPrice);
    }
}
