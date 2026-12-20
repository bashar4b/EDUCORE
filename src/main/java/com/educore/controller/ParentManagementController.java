package com.educore.controller;

import com.educore.model.Parent;
import com.educore.model.Permission;
import com.educore.service.ParentService;
import com.educore.service.SessionManager;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ParentManagementController {

    @FXML private TextField searchField;
    @FXML private TableView<Parent> parentTable;
    @FXML private TableColumn<Parent, String> idColumn;
    @FXML private TableColumn<Parent, String> firstNameColumn;
    @FXML private TableColumn<Parent, String> lastNameColumn;
    @FXML private TableColumn<Parent, String> emailColumn;
    @FXML private TableColumn<Parent, String> phoneColumn;
    @FXML private TableColumn<Parent, String> studentsColumn;

    @FXML private TextField idField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField studentIdsField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    private final ParentService parentService = new ParentService();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getParentId()));
        firstNameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLastName()));
        emailColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        phoneColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        studentsColumn.setCellValueFactory(d ->
                new SimpleStringProperty(String.join(", ", d.getValue().getStudentIds())));
        parentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // المعلم يضيف فقط، الأدمن يعدّل ويحذف
        boolean canManage = SessionManager.can(Permission.MANAGE_PARENTS);
        updateButton.setDisable(!canManage);
        deleteButton.setDisable(!canManage);

        parentTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillForm(selected);
                    }
                });
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshTable());

        refreshTable();
    }

    @FXML
    private void handleAdd() {
        try {
            Parent parent = readParent(idField.getText().trim());
            parentService.addParent(parent, usernameField.getText(), passwordField.getText());
            AlertHelper.showInfo("Parent added successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Parent selected = parentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a parent first");
            return;
        }
        try {
            parentService.updateParent(readParent(selected.getParentId()));
            AlertHelper.showInfo("Parent updated successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Parent selected = parentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a parent first");
            return;
        }
        if (!AlertHelper.confirm("Delete parent " + selected.getFirstName() + " "
                + selected.getLastName() + "?")) {
            return;
        }
        try {
            parentService.deleteParent(selected.getParentId());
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

    private Parent readParent(String parentId) {
        List<String> studentIds = parseIds(studentIdsField.getText());
        if (studentIds.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one student ID");
        }
        Parent parent = new Parent(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                phoneField.getText(),
                parentId);
        for (String studentId : studentIds) {
            parent.addStudentId(studentId);
        }
        return parent;
    }

    // يقسم "S1, S2 S3" إلى قائمة بدون تكرار
    private List<String> parseIds(String text) {
        Set<String> ids = new LinkedHashSet<>();
        if (text != null) {
            for (String part : text.split("[,;\\u060C\\s]+")) {
                if (!part.isBlank()) {
                    ids.add(part.trim());
                }
            }
        }
        return new ArrayList<>(ids);
    }

    private void refreshTable() {
        try {
            String keyword = searchField.getText() == null
                    ? "" : searchField.getText().trim().toLowerCase();
            List<Parent> result = new ArrayList<>();
            for (Parent p : parentService.findAll()) {
                if (keyword.isEmpty() || matches(p, keyword)) {
                    result.add(p);
                }
            }
            parentTable.setItems(FXCollections.observableArrayList(result));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private boolean matches(Parent p, String k) {
        return p.getFirstName().toLowerCase().contains(k)
                || p.getLastName().toLowerCase().contains(k)
                || p.getParentId().toLowerCase().contains(k)
                || p.getEmail().toLowerCase().contains(k)
                || String.join(" ", p.getStudentIds()).toLowerCase().contains(k);
    }

    private void fillForm(Parent p) {
        idField.setText(p.getParentId());
        firstNameField.setText(p.getFirstName());
        lastNameField.setText(p.getLastName());
        emailField.setText(p.getEmail());
        phoneField.setText(p.getPhone());
        studentIdsField.setText(String.join(", ", p.getStudentIds()));

        idField.setDisable(true);
        usernameField.setDisable(true);
        passwordField.setDisable(true);
        usernameField.clear();
        passwordField.clear();
        addButton.setDisable(true);
    }

    private void clearForm() {
        parentTable.getSelectionModel().clearSelection();
        idField.clear();
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
        studentIdsField.clear();
        usernameField.clear();
        passwordField.clear();

        idField.setDisable(false);
        usernameField.setDisable(false);
        passwordField.setDisable(false);
        addButton.setDisable(false);
    }
}