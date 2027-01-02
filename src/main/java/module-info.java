module ratmaze {
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.base;
    requires java.desktop;
    opens lab.controllers to javafx.fxml;
    opens lab to javafx.fxml;
    exports lab;
    exports lab.entities;
    opens lab.entities to javafx.fxml;
    exports lab.config;
    opens lab.config to javafx.fxml;
    exports lab.level;
    opens lab.level to javafx.fxml;
    exports lab.audio;
    exports lab.controllers;}
