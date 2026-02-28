module org.example.farmacie_iss {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.xerial.sqlitejdbc;


    opens org.example.farmacie_iss to javafx.fxml;
    exports org.example.farmacie_iss;
}