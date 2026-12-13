
module git_ReLoop {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens View to javafx.graphics, javafx.fxml;
    exports View;
}