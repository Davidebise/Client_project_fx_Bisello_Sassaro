module org.example.client_project_fx_bisello_sassaro {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.google.gson;

    opens org.example.client_project_fx_bisello_sassaro to javafx.fxml;

    opens Modello to com.google.gson;

    exports org.example.client_project_fx_bisello_sassaro;
}