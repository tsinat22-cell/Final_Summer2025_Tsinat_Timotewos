package app;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;

public class Controller {

    @FXML private TextField fullNameField;
    @FXML private TextField contactField;
    @FXML private TextField salaryField;
    @FXML private ComboBox<String> educationBox;
    @FXML private DatePicker datePicker;
    @FXML private ImageView companyImage;
    @FXML private Label messageLabel;

    @FXML
    public void initialize() {
        educationBox.getItems().addAll("Masters", "Bachelors", "College Diploma");
        Image img = new Image(getClass().getResourceAsStream("/images/Company.png"));
        companyImage.setImage(img);
    }

    @FXML
    public void handleSubmit() {
        String name = fullNameField.getText().trim();
        String contact = contactField.getText().trim();
        String education = educationBox.getValue();
        LocalDate date = datePicker.getValue();
        String salary = salaryField.getText().trim();

        if (!name.matches("[A-Za-z ]{1,50}")) {
            messageLabel.setText("Name must be letters only, up to 50 characters.");
            return;
        }
        if (!contact.matches("\\d{10}")) {
            messageLabel.setText("Contact number must be exactly 10 digits.");
            return;
        }
        if (education == null) {
            messageLabel.setText("Select highest education.");
            return;
        }
        if (date == null) {
            messageLabel.setText("Select a date.");
            return;
        }
        if (!salary.matches("\\d{1,8}\\.\\d{2}")) {
            messageLabel.setText("Salary must match format 12345678.50");
            return;
        }

        try (Connection conn = DBUtils.getConnection()) {
            conn.setAutoCommit(false);

            String sql1 = "INSERT INTO applicanttable (FullName, ContactNumber, HighestEducation, ApplicationDate, Salary) VALUES (?,?,?,?,?)";
            PreparedStatement ps1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, name);
            ps1.setString(2, contact);
            ps1.setString(3, education);
            ps1.setDate(4, Date.valueOf(date));
            ps1.setBigDecimal(5, new BigDecimal(salary));
            ps1.executeUpdate();

            ResultSet rs = ps1.getGeneratedKeys();
            int applicantId = 0;
            if (rs.next()) {
                applicantId = rs.getInt(1);
            }

            String sql2 = "INSERT INTO employmenttable (ApplicantID, CompanyName, CompanyImage) VALUES (?,?,?)";
            PreparedStatement ps2 = conn.prepareStatement(sql2);
            ps2.setInt(1, applicantId);
            ps2.setString(2, "MyCompany");
            ps2.setString(3, "Company.png");
            ps2.executeUpdate();

            conn.commit();
            messageLabel.setText("Submitted successfully! Data stored in database.");
        } catch (Exception e) {
            messageLabel.setText("Error inserting data: " + e.getMessage());
        }
    }
}
