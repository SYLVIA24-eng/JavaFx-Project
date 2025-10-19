package com.example.slivia;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;
import java.time.LocalDate;

public class BillingController implements Initializable {

    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private TextField kwhUsedField;
    @FXML private TextField billAmountField;
    @FXML private Button markPaidButton;
    @FXML private Label selectedBillLabel;
    @FXML private Label totalPaidLabel;
    @FXML private TableView<ElectricityUsage> usageTable;
    @FXML private TableColumn<ElectricityUsage, String> dateColumn;
    @FXML private TableColumn<ElectricityUsage, Double> usageColumn;
    @FXML private TableColumn<ElectricityUsage, Double> amountColumn;
    @FXML private TableColumn<ElectricityUsage, String> statusColumn;
    @FXML private Button calculateButton;
    @FXML private Button recordButton;
    @FXML private Button clearButton;

    private CustomerDAO customerDao = new CustomerDAO();
    private ElectricityUsageDAO usageDao = new ElectricityUsageDAO();
    private ObservableList<Customer> customerList = FXCollections.observableArrayList();
    private ObservableList<ElectricityUsage> usageList = FXCollections.observableArrayList();
    private ElectricityUsage selectedUsage;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadCustomers();
        setupUsageTable();
        setupCustomerSelectionListener();
        setupTableSelectionListener();
        updateTotalPaid();
    }

    private void loadCustomers() {
        List<Customer> customers = customerDao.getAllCustomers();
        customerList.setAll(customers);
        customerComboBox.setItems(customerList);

        customerComboBox.setCellFactory(param -> new ListCell<Customer>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getCustomerId() + " - " + item.getName());
                }
            }
        });

        customerComboBox.setConverter(new javafx.util.StringConverter<Customer>() {
            @Override
            public String toString(Customer customer) {
                return customer != null ? customer.getCustomerId() + " - " + customer.getName() : "";
            }

            @Override
            public Customer fromString(String string) {
                return null;
            }
        });
    }

    private void setupUsageTable() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("usageDate"));
        usageColumn.setCellValueFactory(new PropertyValueFactory<>("kwhUsed"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("billAmount"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        amountColumn.setCellFactory(column -> new TableCell<ElectricityUsage, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("M%.2f", amount));
                }
            }
        });

        usageColumn.setCellFactory(column -> new TableCell<ElectricityUsage, Double>() {
            @Override
            protected void updateItem(Double usage, boolean empty) {
                super.updateItem(usage, empty);
                if (empty || usage == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f kWh", usage));
                }
            }
        });

        statusColumn.setCellFactory(column -> new TableCell<ElectricityUsage, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "Paid":
                            setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                            break;
                        case "Pending":
                            setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                            break;
                        case "Overdue":
                            setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
    }

    private void setupCustomerSelectionListener() {
        customerComboBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        loadCustomerUsageHistory(newValue.getCustomerId());
                    }
                });
    }

    private void setupTableSelectionListener() {
        usageTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    selectedUsage = newValue;
                    if (newValue != null) {
                        selectedBillLabel.setText(String.format("Selected: %s - M%.2f - %s",
                                newValue.getUsageDate(),
                                newValue.getBillAmount(),
                                newValue.getStatus()));
                        markPaidButton.setDisable("Paid".equals(newValue.getStatus()));
                    } else {
                        selectedBillLabel.setText("No bill selected");
                        markPaidButton.setDisable(true);
                    }
                });
    }

    private void loadCustomerUsageHistory(String customerId) {
        List<ElectricityUsage> usageHistory = usageDao.getUsageByCustomer(customerId);
        usageList.setAll(usageHistory);
        usageTable.setItems(usageList);
        updateTotalPaid();
    }

    @FXML
    private void handleMarkAsPaid() {
        if (selectedUsage == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a bill to mark as paid.");
            return;
        }

        if ("Paid".equals(selectedUsage.getStatus())) {
            showAlert(Alert.AlertType.INFORMATION, "Info", "This bill is already marked as paid.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Payment");
        confirmAlert.setHeaderText("Mark Bill as Paid");
        confirmAlert.setContentText(String.format("Are you sure you want to mark this bill as paid?\n\nDate: %s\nAmount: M%.2f\nCustomer: %s",
                selectedUsage.getUsageDate(),
                selectedUsage.getBillAmount(),
                selectedUsage.getCustomerName()));

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            if (usageDao.updateBillStatus(selectedUsage.getUsageId(), "Paid")) {
                selectedUsage.setStatus("Paid");
                usageTable.refresh();
                selectedBillLabel.setText(String.format("Selected: %s - M%.2f - %s",
                        selectedUsage.getUsageDate(),
                        selectedUsage.getBillAmount(),
                        selectedUsage.getStatus()));
                markPaidButton.setDisable(true);
                updateTotalPaid();
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        String.format("Bill marked as paid successfully!\nAmount: M%.2f", selectedUsage.getBillAmount()));
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update bill status in database.");
            }
        }
    }

    private void updateTotalPaid() {
        double totalPaid = usageList.stream()
                .filter(usage -> "Paid".equals(usage.getStatus()))
                .mapToDouble(ElectricityUsage::getBillAmount)
                .sum();
        totalPaidLabel.setText(String.format("M%.2f", totalPaid));
    }

    @FXML
    private void handleCalculateBill() {
        if (customerComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a customer.");
            return;
        }

        try {
            double kwhUsed = Double.parseDouble(kwhUsedField.getText());
            if (kwhUsed <= 0) {
                showAlert(Alert.AlertType.ERROR, "Error", "Usage must be greater than 0.");
                return;
            }

            double billAmount = BillCalculator.calculateBill(kwhUsed);
            billAmountField.setText(String.format("M%.2f", billAmount));

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid number for kWh usage.");
        }
    }

    @FXML
    private void handleRecordUsage() {
        Customer selectedCustomer = customerComboBox.getValue();
        if (selectedCustomer == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a customer.");
            return;
        }

        try {
            double kwhUsed = Double.parseDouble(kwhUsedField.getText());
            if (kwhUsed <= 0) {
                showAlert(Alert.AlertType.ERROR, "Error", "Usage must be greater than 0.");
                return;
            }

            double billAmount = BillCalculator.calculateBill(kwhUsed);

            ElectricityUsage usage = new ElectricityUsage();
            usage.setCustomerId(selectedCustomer.getCustomerId());
            usage.setCustomerName(selectedCustomer.getName());
            usage.setUsageDate(LocalDate.now().toString());
            usage.setKwhUsed(kwhUsed);
            usage.setBillAmount(billAmount);
            usage.setStatus("Pending");

            double rate = (kwhUsed > 0) ? billAmount / kwhUsed : 0.0;
            usage.setRate(rate);

            if (usageDao.recordUsage(usage)) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        String.format("Usage recorded successfully!\nCustomer: %s\nUsage: %.2f kWh\nBill Amount: M%.2f",
                                selectedCustomer.getName(), kwhUsed, billAmount));
                loadCustomerUsageHistory(selectedCustomer.getCustomerId());
                clearFields();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to record usage.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid number for kWh usage.");
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
        customerComboBox.getSelectionModel().clearSelection();
        usageList.clear();
        selectedUsage = null;
        selectedBillLabel.setText("No bill selected");
        markPaidButton.setDisable(true);
        totalPaidLabel.setText("M0.00");
    }

    private void clearFields() {
        kwhUsedField.clear();
        billAmountField.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}