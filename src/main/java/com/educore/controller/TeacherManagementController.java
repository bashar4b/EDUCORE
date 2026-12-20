package com.educore.controller;

import com.educore.model.Subject;
import com.educore.model.Teacher;
import com.educore.service.ClassroomService;
import com.educore.service.TeacherService;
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

public class TeacherManagementController {

    private static final String ALL = "All subjects";

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> subjectFilterBox;

    @FXML
    private TableView<Teacher> teacherTable;
    @FXML
    private TableColumn<Teacher, String> idColumn;
    @FXML
    private TableColumn<Teacher, String> firstNameColumn;
    @FXML
    private TableColumn<Teacher, String> lastNameColumn;
    @FXML
    private TableColumn<Teacher, String> emailColumn;
    @FXML
    private TableColumn<Teacher, String> phoneColumn;
    @FXML
    private TableColumn<Teacher, String> subjectColumn;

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
    private ComboBox<String> subjectBox;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    @FXML
    private Button addButton;

    private final TeacherService teacherService = new TeacherService();
    private final ClassroomService classroomService = new ClassroomService();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTeacherId()));
        firstNameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLastName()));
        emailColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        phoneColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        subjectColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSubject()));
        teacherTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        teacherTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillForm(selected);
                    }
                });
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshTable());

        loadSubjectNames();
        refreshTable();
    }

    @FXML
    private void handleSearch() {
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        try {
            Teacher teacher = readTeacher(idField.getText().trim());
            teacherService.addTeacher(teacher, usernameField.getText(), passwordField.getText());
            AlertHelper.showInfo("Teacher added successfully");
            clearForm();
            loadSubjectNames();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Teacher selected = teacherTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a teacher first");
            return;
        }
        try {
            teacherService.updateTeacher(readTeacher(selected.getTeacherId()));
            AlertHelper.showInfo("Teacher updated successfully");
            clearForm();
            loadSubjectNames();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Teacher selected = teacherTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a teacher first");
            return;
        }
        if (!AlertHelper.confirm("Delete teacher " + selected.getFirstName() + " "
                + selected.getLastName() + "?")) {
            return;
        }
        try {
            teacherService.deleteTeacher(selected.getTeacherId());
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

    private Teacher readTeacher(String teacherId) {
        return new Teacher(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                phoneField.getText(),
                teacherId,
                subjectBox.getEditor().getText());
    }

    private void refreshTable() {
        try {
            String selectedSubject = subjectFilterBox.getValue();
            List<Teacher> result = new ArrayList<>();
            for (Teacher t : teacherService.search(searchField.getText())) {
                if (selectedSubject == null || ALL.equals(selectedSubject)
                        || t.getSubject().equalsIgnoreCase(selectedSubject)) {
                    result.add(t);
                }
            }
            teacherTable.setItems(FXCollections.observableArrayList(result));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void loadSubjectNames() {
        try {
            Set<String> names = new TreeSet<>();
            for (Subject s : classroomService.findAllSubjects()) {
                names.add(s.getName());
            }
            for (Teacher t : teacherService.findAll()) {
                names.add(t.getSubject());
            }
            subjectBox.setItems(FXCollections.observableArrayList(names));

            String current = subjectFilterBox.getValue();
            List<String> filterItems = new ArrayList<>();
            filterItems.add(ALL);
            filterItems.addAll(names);
            subjectFilterBox.setItems(FXCollections.observableArrayList(filterItems));
            subjectFilterBox.setValue(current != null && filterItems.contains(current) ? current : ALL);
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void fillForm(Teacher t) {
        idField.setText(t.getTeacherId());
        firstNameField.setText(t.getFirstName());
        lastNameField.setText(t.getLastName());
        emailField.setText(t.getEmail());
        phoneField.setText(t.getPhone());
        subjectBox.setValue(t.getSubject());

        idField.setDisable(true);
        usernameField.setDisable(true);
        passwordField.setDisable(true);
        usernameField.clear();
        passwordField.clear();
        addButton.setDisable(true);
    }

    private void clearForm() {
        teacherTable.getSelectionModel().clearSelection();
        idField.clear();
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
        subjectBox.setValue(null);
        subjectBox.getEditor().clear();
        usernameField.clear();
        passwordField.clear();

        idField.setDisable(false);
        usernameField.setDisable(false);
        passwordField.setDisable(false);
        addButton.setDisable(false);
    }
}