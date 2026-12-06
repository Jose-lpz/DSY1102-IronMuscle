module cl.ironmuscle.ironmusclebase {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.ironmuscle.ironmusclebase to javafx.fxml;
    exports cl.ironmuscle.ironmusclebase;
}