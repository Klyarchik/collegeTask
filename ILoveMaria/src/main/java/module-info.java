module vv.pugachev.ilovemaria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens vv.pugachev.ilovemaria to javafx.fxml;
    exports vv.pugachev.ilovemaria;
}