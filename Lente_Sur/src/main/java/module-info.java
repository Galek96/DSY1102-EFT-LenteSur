module cl.lentesur.lente_sur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.lentesur.lente_sur to javafx.fxml;
    exports cl.lentesur.lente_sur;
    exports cl.lentesur.lente_sur.config;
    opens cl.lentesur.lente_sur.config to javafx.fxml;
    opens cl.lentesur.lente_sur.model to javafx.base, javafx.fxml;
}