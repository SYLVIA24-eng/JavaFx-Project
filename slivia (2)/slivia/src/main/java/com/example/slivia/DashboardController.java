package com.example.slivia;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class DashboardController {

    @FXML private Button customersButton;
    @FXML private Button billingButton;
    @FXML private Button reportsButton;

    @FXML
    private void handleCustomers() {
        loadScene("customer_management.fxml", "Customer Management");
    }

    @FXML
    private void handleBilling() {
        loadScene("billing.fxml", "Billing Management");
    }

    @FXML
    private void handleReports() {
        loadScene("reports.fxml", "Reports");
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("LEC Billing System - Login");
            stage.show();


            Stage currentStage = (Stage) customersButton.getScene().getWindow();
            currentStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadScene(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("LEC Billing System - " + title);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}