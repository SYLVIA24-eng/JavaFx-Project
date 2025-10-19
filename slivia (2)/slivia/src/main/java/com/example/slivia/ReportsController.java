package com.example.slivia;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;
import java.time.LocalDate;

public class ReportsController implements Initializable {

    @FXML private ComboBox<String> reportTypeComboBox;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button generateButton;
    @FXML private Button printButton;
    @FXML private Button exportCsvButton;
    @FXML private Button exportPdfButton;
    @FXML private Label totalCustomersLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label pendingBillsLabel;
    @FXML private Label overdueBillsLabel;
    @FXML private BarChart<String, Number> revenueChart;
    @FXML private PieChart statusChart;
    @FXML private TableView<ElectricityUsage> reportTable;
    @FXML private TableColumn<ElectricityUsage, String> reportDateColumn;
    @FXML private TableColumn<ElectricityUsage, String> reportCustomerColumn;
    @FXML private TableColumn<ElectricityUsage, Double> reportUsageColumn;
    @FXML private TableColumn<ElectricityUsage, Double> reportAmountColumn;
    @FXML private TableColumn<ElectricityUsage, String> reportStatusColumn;

    private ElectricityUsageDAO usageDao = new ElectricityUsageDAO();
    private CustomerDAO customerDao = new CustomerDAO();
    private ObservableList<ElectricityUsage> reportData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupReportTypes();
        setupTableColumns();
        setDefaultDateRange();
        loadSummaryData();
        loadInitialReport();
        setupCharts();
    }

    private void setupReportTypes() {
        ObservableList<String> reportTypes = FXCollections.observableArrayList(
                "Monthly Revenue Report",
                "Customer Usage Report",
                "Bill Status Report",
                "Overdue Payments Report",
                "Customer Analytics Report"
        );
        reportTypeComboBox.setItems(reportTypes);
        reportTypeComboBox.setValue("Monthly Revenue Report");
    }

    private void setupCharts() {
        revenueChart.setTitle("Monthly Revenue");
        statusChart.setTitle("Bill Status Distribution");
    }

    private void setupTableColumns() {
        reportDateColumn.setCellValueFactory(new PropertyValueFactory<>("usageDate"));
        reportCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        reportUsageColumn.setCellValueFactory(new PropertyValueFactory<>("kwhUsed"));
        reportAmountColumn.setCellValueFactory(new PropertyValueFactory<>("billAmount"));
        reportStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        reportAmountColumn.setCellFactory(column -> new TableCell<ElectricityUsage, Double>() {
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

        reportUsageColumn.setCellFactory(column -> new TableCell<ElectricityUsage, Double>() {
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
    }

    private void setDefaultDateRange() {
        endDatePicker.setValue(LocalDate.now());
        startDatePicker.setValue(LocalDate.now().minusDays(30));
    }

    private void loadSummaryData() {
        int totalCustomers = customerDao.getAllCustomers().size();
        totalCustomersLabel.setText(String.valueOf(totalCustomers));

        double totalRevenue = usageDao.getTotalRevenue();
        totalRevenueLabel.setText(String.format("M%.2f", totalRevenue));

        int pendingBills = usageDao.getBillsByStatus("Pending").size();
        pendingBillsLabel.setText(String.valueOf(pendingBills));

        int overdueBills = usageDao.getBillsByStatus("Overdue").size();
        overdueBillsLabel.setText(String.valueOf(overdueBills));
    }

    private void loadInitialReport() {
        List<ElectricityUsage> allRecords = usageDao.getAllBillingRecords();
        reportData.setAll(allRecords);
        reportTable.setItems(reportData);
        updateCharts();
    }

    @FXML
    private void handleGenerateReport() {
        String reportType = reportTypeComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate == null || endDate == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select both start and end dates.");
            return;
        }

        if (startDate.isAfter(endDate)) {
            showAlert(Alert.AlertType.ERROR, "Error", "Start date cannot be after end date.");
            return;
        }

        List<ElectricityUsage> filteredData = usageDao.getBillingRecordsByDateRange(
                startDate.toString(), endDate.toString());

        reportData.setAll(filteredData);
        reportTable.setItems(reportData);
        updateCharts();
        updateSummaryForDateRange(filteredData);
    }

    private void updateCharts() {
        updateRevenueChart();
        updateStatusChart();
    }

    private void updateRevenueChart() {
        revenueChart.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Monthly Revenue");

        double monthlyTotal = reportData.stream()
                .filter(usage -> "Paid".equals(usage.getStatus()))
                .mapToDouble(ElectricityUsage::getBillAmount)
                .sum();

        series.getData().add(new XYChart.Data<>("Current Period", monthlyTotal));
        revenueChart.getData().add(series);
    }

    private void updateStatusChart() {
        statusChart.getData().clear();

        long paidCount = reportData.stream().filter(u -> "Paid".equals(u.getStatus())).count();
        long pendingCount = reportData.stream().filter(u -> "Pending".equals(u.getStatus())).count();
        long overdueCount = reportData.stream().filter(u -> "Overdue".equals(u.getStatus())).count();

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Paid (" + paidCount + ")", paidCount),
                new PieChart.Data("Pending (" + pendingCount + ")", pendingCount),
                new PieChart.Data("Overdue (" + overdueCount + ")", overdueCount)
        );

        statusChart.setData(pieChartData);
    }

    private void updateSummaryForDateRange(List<ElectricityUsage> data) {
        double periodRevenue = data.stream()
                .filter(usage -> "Paid".equals(usage.getStatus()))
                .mapToDouble(ElectricityUsage::getBillAmount)
                .sum();

        long periodPending = data.stream().filter(u -> "Pending".equals(u.getStatus())).count();
        long periodOverdue = data.stream().filter(u -> "Overdue".equals(u.getStatus())).count();

        totalRevenueLabel.setText(String.format("M%.2f", periodRevenue));
        pendingBillsLabel.setText(String.valueOf(periodPending));
        overdueBillsLabel.setText(String.valueOf(periodOverdue));
    }

    @FXML
    private void handlePrintReport() {
        showAlert(Alert.AlertType.INFORMATION, "Print Report",
                "Print functionality would be implemented here.");
    }

    @FXML
    private void handleExportCSV() {
        showAlert(Alert.AlertType.INFORMATION, "Export CSV",
                "CSV export functionality would be implemented here.");
    }

    @FXML
    private void handleExportPDF() {
        showAlert(Alert.AlertType.INFORMATION, "Export PDF",
                "PDF export functionality would be implemented here.");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}