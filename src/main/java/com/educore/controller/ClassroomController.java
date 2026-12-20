package com.educore.controller;

import com.educore.model.Classroom;
import com.educore.model.Student;
import com.educore.service.ClassroomService;
import com.educore.service.StudentService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.Map;

public class ClassroomController {

    @FXML private TableView<Classroom> classTable;
    @FXML private TableColumn<Classroom, String> idColumn;
    @FXML private TableColumn<Classroom, String> nameColumn;
    @FXML private TableColumn<Classroom, String> studentsColumn;

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private Button addButton;

    private final ClassroomService classroomService = new ClassroomService();
    private final StudentService studentService = new StudentService();
    private final Map<String, Integer> studentCounts = new HashMap<>();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClassId()));
        nameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        studentsColumn.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(countOf(d.getValue().getName()))));
        classTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        classTable.getSelectionModel().selectedItemProperty().addListener(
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
            classroomService.addClassroom(
                    new Classroom(idField.getText().trim(), nameField.getText().trim()));
            AlertHelper.showInfo("Classroom added successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Classroom selected = classTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a classroom first");
            return;
        }
        try {
            String newName = nameField.getText().trim();
            if (!newName.equalsIgnoreCase(selected.getName()) && countOf(selected.getName()) > 0
                    && !AlertHelper.confirm("Students are linked to this class by its name. "
                    + "Renaming will not update them. Continue?")) {
                return;
            }
            classroomService.updateClassroom(new Classroom(selected.getClassId(), newName));
            AlertHelper.showInfo("Classroom updated successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Classroom selected = classTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a classroom first");
            return;
        }
        int count = countOf(selected.getName());
        String message = count > 0
                ? count + " student(s) are in this class. Delete it anyway?"
                : "Delete classroom " + selected.getName() + "?";
        if (!AlertHelper.confirm(message)) {
            return;
        }
        try {
            classroomService.deleteClassroom(selected.getClassId());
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

    private int countOf(String className) {
        return studentCounts.getOrDefault(className.toLowerCase(), 0);
    }

    private void refreshTable() {
        try {
            studentCounts.clear();
            for (Student s : studentService.findAll()) {
                studentCounts.merge(s.getClassName().toLowerCase(), 1, Integer::sum);
            }
            classTable.setItems(FXCollections.observableArrayList(
                    classroomService.findAllClassrooms()));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void fillForm(Classroom c) {
        idField.setText(c.getClassId());
        nameField.setText(c.getName());
        idField.setDisable(true);
        addButton.setDisable(true);
    }

    private void clearForm() {
        classTable.getSelectionModel().clearSelection();
        idField.clear();
        nameField.clear();
        idField.setDisable(false);
        addButton.setDisable(false);
    }
}