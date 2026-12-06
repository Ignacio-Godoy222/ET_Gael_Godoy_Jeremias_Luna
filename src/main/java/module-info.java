module org.example.et_gaelgodoy_jeremiasluna {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.et_gaelgodoy_jeremiasluna to javafx.fxml;
    opens org.example.et_gaelgodoy_jeremiasluna.controller to javafx.fxml;
    opens org.example.et_gaelgodoy_jeremiasluna.MODEL to javafx.base;

    exports org.example.et_gaelgodoy_jeremiasluna;
}