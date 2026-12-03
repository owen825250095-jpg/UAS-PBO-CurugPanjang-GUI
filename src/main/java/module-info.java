module com.curugpanjang {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens com.curugpanjang to javafx.fxml;
    opens com.curugpanjang.controller to javafx.fxml;
    opens com.curugpanjang.model to javafx.base;

    exports com.curugpanjang;
    exports com.curugpanjang.controller;
    exports com.curugpanjang.model;
    exports com.curugpanjang.dao;
}
