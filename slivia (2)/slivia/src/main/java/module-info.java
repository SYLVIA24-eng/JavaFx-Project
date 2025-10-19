module com.example.slivia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.slivia to javafx.fxml;
    exports com.example.slivia;
}