module com.example.javafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;

    opens com.example.javafx to javafx.fxml;
    exports com.example.javafx;

    // Open the entities package to Hibernate and JavaFX (PropertyValueFactory)
    opens com.example.javafx.entities to org.hibernate.orm.core, javafx.base;
}