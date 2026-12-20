package com.educore.controller;

import com.educore.model.Classroom;
import com.educore.model.Homework;
import com.educore.model.Subject;
import com.educore.service.ClassroomService;
import com.educore.service.HomeworkService;
import com.educore.service.SessionManager;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeworkController {

    private static final String SEPARATOR = " - ";

    @FXML private TableView<Homework> homeworkTable;
    @FXML private TableColumn<Homework, String> idColumn;
    @FXML private TableColumn<Homework, String> classColumn;
    @FXML private TableColumn<Homework, String> subjectColumn;
    @FXML private TableColumn<Homework, String> titleColumn;
    @FXML private TableColumn<Homework, String> dueColumn;

    @FXML private TextField idField;
    @FXML private ComboBox<String> classBox;
    @FXML private ComboBox<String> subjectBox;
    @FXML private TextField titleField;
    @FXML private DatePicker dueDatePicker;
    @FXML private TextArea descriptionArea;
    @FXML private Button addButton;

    private final HomeworkService homeworkService = new HomeworkService();
    private final ClassroomService classroomService = new ClassroomService();
    private final Map<String, String> classNames = new HashMap<>();
    private final Map<String, String> subjectNames = new HashMap<>();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getHomeworkId()));
        classColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(classNames, d.getValue().getClassId())));
        subjectColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(subjectNames, d.getValue().getSubjectId())));
        titleColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        dueColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDueDate()));
        homeworkTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        homeworkTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillForm(selected);
                    }
                });

        loadOptions();
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        try {
            homeworkService.addHomework(readHomework(idField.getText().trim()));
            AlertHelper.showInfo("Homework added successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Homework selected = homeworkTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a homework first");
            return;
        }
        try {
            homeworkService.updateHomework(readHomework(selected.getHomeworkId()));
            AlertHelper.showInfo("Homework updated successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Homework selected = homeworkTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a homework first");
            return;
        }
        if (!AlertHelper.confirm("Delete homework " + selected.getTitle() + "?")) {
            return;
        }
        try {
            homeworkService.deleteHomework(selected.getHomeworkId());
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

    private String currentTeacherId() {
        return SessionManager.getCurrentUser().getPersonId();
    }

    private Homework readHomework(String homeworkId) {
        String classId = idOf(classBox.getValue(), "class");
        String subjectId = idOf(subjectBox.getValue(), "subject");
        LocalDate due = dueDatePicker.getValue();
        if (due == null) {
            throw new IllegalArgumentException("Select a due date");
        }
        return new Homework(homeworkId, classId, subjectId, currentTeacherId(),
                titleField.getText(), descriptionArea.getText(), due.toString());
    }

    private void loadOptions() {
        try {
            List<String> classItems = new ArrayList<>();
            for (Classroom c : classroomService.findAllClassrooms()) {
                classNames.put(c.getClassId(), c.getName());
                classItems.add(c.getClassId() + SEPARATOR + c.getName());
            }
            List<String> subjectItems = new ArrayList<>();
            for (Subject s : classroomService.findAllSubjects()) {
                subjectNames.put(s.getSubjectId(), s.getName());
                subjectItems.add(s.getSubjectId() + SEPARATOR + s.getName());
            }
            classBox.setItems(FXCollections.observableArrayList(classItems));
            subjectBox.setItems(FXCollections.observableArrayList(subjectItems));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    // المعلم يشوف واجباته فقط
    private void refreshTable() {
        try {
            List<Homework> mine = new ArrayList<>();
            for (Homework h : homeworkService.findAll()) {
                if (h.getTeacherId().equals(currentTeacherId())) {
                    mine.add(h);
                }
            }
            homeworkTable.setItems(FXCollections.observableArrayList(mine));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private String label(Map<String, String> names, String id) {
        String name = names.get(id);
        return name == null ? id : id + SEPARATOR + name;
    }

    private String idOf(String value, String what) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Select a " + what);
        }
        int index = value.indexOf(SEPARATOR);
        return index < 0 ? value.trim() : value.substring(0, index).trim();
    }

    private void fillForm(Homework h) {
        idField.setText(h.getHomeworkId());
        classBox.setValue(label(classNames, h.getClassId()));
        subjectBox.setValue(label(subjectNames, h.getSubjectId()));
        titleField.setText(h.getTitle());
        descriptionArea.setText(h.getDescription());
        try {
            dueDatePicker.setValue(LocalDate.parse(h.getDueDate()));
        } catch (DateTimeParseException e) {
            dueDatePicker.setValue(null);
        }
        idField.setDisable(true);
        addButton.setDisable(true);
    }

    private void clearForm() {
        homeworkTable.getSelectionModel().clearSelection();
        idField.clear();
        classBox.setValue(null);
        subjectBox.setValue(null);
        titleField.clear();
        descriptionArea.clear();
        dueDatePicker.setValue(null);
        idField.setDisable(false);
        addButton.setDisable(false);
    }
}