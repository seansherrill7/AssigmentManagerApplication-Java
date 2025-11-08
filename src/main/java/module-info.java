module com.example.asstapptemp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens com.example.asstapptemp to javafx.fxml;
    exports com.example.asstapptemp;
}