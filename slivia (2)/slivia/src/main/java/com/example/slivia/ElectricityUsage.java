package com.example.slivia;

import javafx.beans.property.*;

public class ElectricityUsage {
    private final IntegerProperty usageId;
    private final StringProperty customerId;
    private final StringProperty customerName;
    private final StringProperty usageDate;
    private final DoubleProperty kwhUsed;
    private final DoubleProperty rate;
    private final DoubleProperty billAmount;
    private final StringProperty status;

    public ElectricityUsage() {
        this(0, "", "", "", 0.0, 0.0, 0.0, "Pending");
    }

    public ElectricityUsage(int usageId, String customerId, String customerName, String usageDate,
                            double kwhUsed, double rate, double billAmount, String status) {
        this.usageId = new SimpleIntegerProperty(usageId);
        this.customerId = new SimpleStringProperty(customerId);
        this.customerName = new SimpleStringProperty(customerName);
        this.usageDate = new SimpleStringProperty(usageDate);
        this.kwhUsed = new SimpleDoubleProperty(kwhUsed);
        this.rate = new SimpleDoubleProperty(rate);
        this.billAmount = new SimpleDoubleProperty(billAmount);
        this.status = new SimpleStringProperty(status);
    }


    public int getUsageId() { return usageId.get(); }
    public void setUsageId(int usageId) { this.usageId.set(usageId); }
    public IntegerProperty usageIdProperty() { return usageId; }


    public String getCustomerId() { return customerId.get(); }
    public void setCustomerId(String customerId) { this.customerId.set(customerId); }
    public StringProperty customerIdProperty() { return customerId; }

    public String getCustomerName() { return customerName.get(); }
    public void setCustomerName(String customerName) { this.customerName.set(customerName); }
    public StringProperty customerNameProperty() { return customerName; }


    public String getUsageDate() { return usageDate.get(); }
    public void setUsageDate(String usageDate) { this.usageDate.set(usageDate); }
    public StringProperty usageDateProperty() { return usageDate; }


    public double getKwhUsed() { return kwhUsed.get(); }
    public void setKwhUsed(double kwhUsed) { this.kwhUsed.set(kwhUsed); }
    public DoubleProperty kwhUsedProperty() { return kwhUsed; }


    public double getRate() { return rate.get(); }
    public void setRate(double rate) { this.rate.set(rate); }
    public DoubleProperty rateProperty() { return rate; }


    public double getBillAmount() { return billAmount.get(); }
    public void setBillAmount(double billAmount) { this.billAmount.set(billAmount); }
    public DoubleProperty billAmountProperty() { return billAmount; }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public StringProperty statusProperty() { return status; }

    @Override
    public String toString() {
        return "ElectricityUsage{" +
                "usageId=" + getUsageId() +
                ", customerId='" + getCustomerId() + '\'' +
                ", customerName='" + getCustomerName() + '\'' +
                ", usageDate='" + getUsageDate() + '\'' +
                ", kwhUsed=" + getKwhUsed() +
                ", rate=" + getRate() +
                ", billAmount=" + getBillAmount() +
                ", status='" + getStatus() + '\'' +
                '}';
    }
}