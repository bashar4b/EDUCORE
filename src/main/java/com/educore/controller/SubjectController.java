package com.educore.controller;

import com.educore.model.Subject;
import com.educore.service.ClassroomService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class SubjectController {

    @FXML private TableView<Subject> subjectTable;
    @FXML private TableColumn<Subject, String> idColumn;
    @FXML private TableColumn<Subject, String> nameColumn;

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private Button addButton;

    private final ClassroomService classroomService = new ClassroomService();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSubjectId()));
        nameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        subjectTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        subjectTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillForm(selected);
                    }
                });

        refreshTable();
    }

    @FXML
    private void handleAdd() {
        try {
            classroomService.addSubject(
                    new Subject(idField.getText().trim(), nameField.getText().trim()));
            AlertHelper.showInfo("Subject added successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Subject selected = subjectTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a subject first");
            return;
        }
        try {
            classroomService.updateSubject(
                    new Subject(selected.getSubjectId(), nameField.getText().trim()));
            AlertHelper.showInfo("Subject updated successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Subject selected = subjectTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a subject first");
            return;
        }
        if (!AlertHelper.confirm("Delete subject " + selected.getName() + "?")) {
            return;
        }
        try {
            classroomService.deleteSubject(selected.getSubjectId());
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

    private void refreshTable() {
        try {
            subjectTable.setItems(FXCollections.observableArrayList(
                    classroomService.findAllSubjects()));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void fillForm(Subject s) {
        idField.setText(s.getSubjectId());
        nameField.setText(s.getName());
        idField.setDisable(true);
        addButton.setDisable(true);
    }

    private void clearForm() {
        subjectTable.getSelectionModel().clearSelection();
        idField.clear();
        nameField.clear();
        idField.setDisable(false);
        addButton.setDisable(false);
    }
}