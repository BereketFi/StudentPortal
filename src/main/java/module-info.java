module com.university.portal.studentportal {
    requires javafx.controls;
    requires javafx.fxml;
    requires jbcrypt;
    requires java.sql;

    // Open the package containing your FXML files and controllers
    opens com.university.portal.studentportal to javafx.fxml;
    opens com.university.portal.studentportal.controllers to javafx.fxml;

    exports com.university.portal.studentportal;
    exports com.university.portal.studentportal.controllers;
}