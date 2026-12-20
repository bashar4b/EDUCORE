package com.educore.controller;

import com.educore.model.Classroom;
import com.educore.model.Permission;
import com.educore.model.Student;
import com.educore.service.ClassroomService;
import com.educore.service.SessionManager;
import com.educore.service.StudentService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class StudentManagementController {

    private static final String ALL = "All classes";

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> classFilterBox;

    @FXML
    private TableView<Student> studentTable;
    @FXML
    private TableColumn<Student, String> idColumn;
    @FXML
    private TableColumn<Student, String> firstNameColumn;
    @FXML
    private TableColumn<Student, String> lastNameColumn;
    @FXML
    private TableColumn<Student, String> emailColumn;
    @FXML
    private TableColumn<Student, String> phoneColumn;
    @FXML
    private TableColumn<Student, String> classColumn;

    @FXML
    private TextField idField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private ComboBox<String> classBox;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    @FXML
    private Button addButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;

    private final StudentService studentService = new StudentService();
    private final ClassroomService classroomService = new ClassroomService();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStudentId()));
        firstNameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLastName()));
        emailColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        phoneColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        classColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClassName()));
        studentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // المعلم يضيف فقط، الأدمن يعدّل ويحذف
        boolean canManage = SessionManager.can(Permission.MANAGE_STUDENTS);
        updateButton.setDisable(!canManage);
        deleteButton.setDisable(!canManage);

        studentTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillForm(selected);
                    }
                });
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshTable());

        loadClassNames();
        refreshTable();
    }

    @FXML
    private void handleSearch() {
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        try {
            Student student = readStudent(idField.getText().trim());
            studentService.addStudent(student, usernameField.getText(), passwordField.getText());
            AlertHelper.showInfo("Student added successfully");
            clearForm();
            loadClassNames();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a student first");
            return;
        }
        try {
            studentService.updateStudent(readStudent(selected.getStudentId()));
            AlertHelper.showInfo("Student updated successfully");
            clearForm();
            loadClassNames();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a student first");
            return;
        }
        if (!AlertHelper.confirm("Delete student " + selected.getFirstName() + " "
                + selected.getLastName() + "?")) {
            return;
        }
        try {
            studentService.deleteStudent(selected.getStudentId());
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private Student readStudent(String studentId) {
        return new Student(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                phoneField.getText(),
                studentId,
                classBox.getEditor().getText());
    }

    private void refreshTable() {
        try {
            String selectedClass = classFilterBox.getValue();
            List<Student> result = new ArrayList<>();
            for (Student s : studentService.search(searchField.getText())) {
                if (selectedClass == null || ALL.equals(selectedClass)
                        || s.getClassName().equalsIgnoreCase(selectedClass)) {
                    result.add(s);
                }
            }
            studentTable.setItems(FXCollections.observableArrayList(result));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    // يملأ قائمة الصفوف من الصفوف المسجلة ومن صفوف الطلاب الحاليين
    private void loadClassNames() {
        try {
            Set<String> names = new TreeSet<>();
            for (Classroom c : classroomService.findAllClassrooms()) {
                names.add(c.getName());
            }
            for (Student s : studentService.findAll()) {
                names.add(s.getClassName());
            }
            classBox.setItems(FXCollections.observableArrayList(names));

            String current = classFilterBox.getValue();
            List<String> filterItems = new ArrayList<>();
            filterItems.add(ALL);
            filterItems.addAll(names);
            classFilterBox.setItems(FXCollections.observableArrayList(filterItems));
            classFilterBox.setValue(current != null && filterItems.contains(current) ? current : ALL);
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void fillForm(Student s) {
        idField.setText(s.getStudentId());
        firstNameField.setText(s.getFirstName());
        lastNameField.setText(s.getLastName());
        emailField.setText(s.getEmail());
        phoneField.setText(s.getPhone());
        classBox.setValue(s.getClassName());

        // الرقم واسم المستخدم لا يتغيروا عند التعديل
        idField.setDisable(true);
        usernameField.setDisable(true);
        passwordField.setDisable(true);
        usernameField.clear();
        passwordField.clear();
        addButton.setDisable(true);
    }

    private void clearForm() {
        studentTable.getSelectionModel().clearSelection();
        idField.clear();
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
        classBox.setValue(null);
        classBox.getEditor().clear();
        usernameField.clear();
        passwordField.clear();

        idField.setDisable(false);
        usernameField.setDisable(false);
        passwordField.setDisable(false);
        addButton.setDisable(false);
    }
}