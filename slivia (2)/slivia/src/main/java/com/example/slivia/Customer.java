package com.example.slivia;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Customer {
    private StringProperty customerId = new SimpleStringProperty();
    private StringProperty name = new SimpleStringProperty();
    private StringProperty address = new SimpleStringProperty();
    private StringProperty meterNumber = new SimpleStringProperty();
    private ObjectProperty<LocalDate> registrationDate = new SimpleObjectProperty<>();

    public Customer() {}

    public Customer(String customerId, String name, String address, String meterNumber) {
        setCustomerId(customerId);
        setName(name);
        setAddress(address);
        setMeterNumber(meterNumber);
        setRegistrationDate(LocalDate.now());
    }


    public String getCustomerId() { return customerId.get(); }
    public void setCustomerId(String customerId) { this.customerId.set(customerId); }
    public StringProperty customerIdProperty() { return customerId; }


    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public StringProperty nameProperty() { return name; }


    public String getAddress() { return address.get(); }
    public void setAddress(String address) { this.address.set(address); }
    public StringProperty addressProperty() { return address; }


    public String getMeterNumber() { return meterNumber.get(); }
    public void setMeterNumber(String meterNumber) { this.meterNumber.set(meterNumber); }
    public StringProperty meterNumberProperty() { return meterNumber; }


    public LocalDate getRegistrationDate() { return registrationDate.get(); }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate.set(registrationDate); }
    public ObjectProperty<LocalDate> registrationDateProperty() { return registrationDate; }

    @Override
    public String toString() {
        return "Customer{" +
                "customerId='" + getCustomerId() + '\'' +
                ", name='" + getName() + '\'' +
                ", address='" + getAddress() + '\'' +
                ", meterNumber='" + getMeterNumber() + '\'' +
                ", registrationDate=" + getRegistrationDate() +
                '}';
    }
}