module cl.duoc.autofix.autofix {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens cl.duoc.autofix.autofix to javafx.fxml;
    exports cl.duoc.autofix.autofix;


}