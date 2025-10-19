package com.example.slivia;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;

public class CustomerController implements Initializable {

    @FXML private TextField customerIdField;
    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField meterNumberField;
    @FXML private TextField searchField;

    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, String> idColumn;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> addressColumn;
    @FXML private TableColumn<Customer, String> meterColumn;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    @FXML private Button searchButton;

    private CustomerDAO customerDao = new CustomerDAO();
    private ObservableList<Customer> customerList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadAllCustomers();
        setupSelectionListener();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().customerIdProperty());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        addressColumn.setCellValueFactory(cellData -> cellData.getValue().addressProperty());
        meterColumn.setCellValueFactory(cellData -> cellData.getValue().meterNumberProperty());
    }

    private void loadAllCustomers() {
        List<Customer> customers = customerDao.getAllCustomers();
        customerList.setAll(customers);
        customerTable.setItems(customerList);
    }

    private void setupSelectionListener() {
        customerTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        displayCustomerDetails(newValue);
                    }
                });
    }

    private void displayCustomerDetails(Customer customer) {
        customerIdField.setText(customer.getCustomerId());
        nameField.setText(customer.getName());
        addressField.setText(customer.getAddress());
        meterNumberField.setText(customer.getMeterNumber());
    }

    @FXML
    private void handleAddCustomer() {
        if (validateInput()) {
            Customer customer = new Customer(
                    customerIdField.getText(),
                    nameField.getText(),
                    addressField.getText(),
                    meterNumberField.getText()
            );

            if (customerDao.addCustomer(customer)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Customer added successfully!");
                loadAllCustomers();
                clearFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add customer. Customer ID might already exist.");
            }
        }
    }

    @FXML
    private void handleUpdateCustomer() {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a customer to update.");
            return;
        }

        if (validateInput()) {
            selectedCustomer.setName(nameField.getText());
            selectedCustomer.setAddress(addressField.getText());
            selectedCustomer.setMeterNumber(meterNumberField.getText());

            if (customerDao.updateCustomer(selectedCustomer)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Customer updated successfully!");
                loadAllCustomers();
                clearFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update customer.");
            }
        }
    }

    @FXML
    private void handleDeleteCustomer() {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a customer to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Are you sure you want to delete customer: " + selectedCustomer.getName() + "?");

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            if (customerDao.deleteCustomer(selectedCustomer.getCustomerId())) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Customer deleted successfully!");
                loadAllCustomers();
                clearFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete customer.");
            }
        }
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadAllCustomers();
        } else {
            List<Customer> searchResults = customerDao.searchCustomers(searchTerm);
            customerList.setAll(searchResults);
            customerTable.setItems(customerList);
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
        customerTable.getSelectionModel().clearSelection();
    }

    private boolean validateInput() {
        if (customerIdField.getText().isEmpty() || nameField.getText().isEmpty() ||
                addressField.getText().isEmpty() || meterNumberField.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please fill in all fields.");
            return false;
        }
        return true;
    }

    private void clearFields() {
        customerIdField.clear();
        nameField.clear();
        addressField.clear();
        meterNumberField.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}