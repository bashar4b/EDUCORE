package com.educore.controller;

import com.educore.model.Teacher;
import com.educore.model.TeacherEvaluation;
import com.educore.service.EvaluationService;
import com.educore.service.TeacherService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EvaluationController {

    private static final String SEPARATOR = " - ";

    @FXML private ComboBox<String> teacherBox;
    @FXML private ComboBox<Integer> scoreBox;
    @FXML private TextField commentField;
    @FXML private Label averageLabel;

    @FXML private TableView<TeacherEvaluation> evaluationTable;
    @FXML private TableColumn<TeacherEvaluation, String> dateColumn;
    @FXML private TableColumn<TeacherEvaluation, String> teacherColumn;
    @FXML private TableColumn<TeacherEvaluation, String> scoreColumn;
    @FXML private TableColumn<TeacherEvaluation, String> commentColumn;

    private final EvaluationService evaluationService = new EvaluationService();
    private final TeacherService teacherService = new TeacherService();
    private final Map<String, String> teacherNames = new HashMap<>();

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getEvaluationDate().toString()));
        teacherColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(d.getValue().getTeacherId())));
        scoreColumn.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getScore())));
        commentColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getComment()));
        evaluationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        scoreBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        loadTeachers();

        // عند اختيار معلم نعرض تقييماته فقط ومعدله
        teacherBox.valueProperty().addListener((obs, oldValue, newValue) -> refreshTable());
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        try {
            String teacherId = selectedTeacherId();
            if (teacherId == null) {
                throw new IllegalArgumentException("Select a teacher first");
            }
            Integer score = scoreBox.getValue();
            if (score == null) {
                throw new IllegalArgumentException("Select a score from 1 to 5");
            }
            evaluationService.addEvaluation(teacherId, score, commentField.getText());
            commentField.clear();
            scoreBox.setValue(null);
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        TeacherEvaluation selected = evaluationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select an evaluation first");
            return;
        }
        if (!AlertHelper.confirm("Delete this evaluation?")) {
            return;
        }
        try {
            evaluationService.deleteEvaluation(selected.getId());
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleShowAll() {
        teacherBox.setValue(null);
    }

    private void loadTeachers() {
        try {
            List<String> items = new ArrayList<>();
            for (Teacher t : teacherService.findAll()) {
                String name = t.getFirstName() + " " + t.getLastName();
                teacherNames.put(t.getTeacherId(), name);
                items.add(t.getTeacherId() + SEPARATOR + name);
            }
            teacherBox.setItems(FXCollections.observableArrayList(items));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    // يرجع null إذا ما في معلم مختار
    private String selectedTeacherId() {
        String value = teacherBox.getValue();
        if (value == null || value.isBlank()) {
            return null;
        }
        int index = value.indexOf(SEPARATOR);
        return index < 0 ? value.trim() : value.substring(0, index).trim();
    }

    private String label(String teacherId) {
        String name = teacherNames.get(teacherId);
        return name == null ? teacherId : teacherId + SEPARATOR + name;
    }

    private void refreshTable() {
        try {
            String teacherId = selectedTeacherId();
            List<TeacherEvaluation> list = teacherId == null
                    ? evaluationService.findAll()
                    : evaluationService.findByTeacher(teacherId);
            evaluationTable.setItems(FXCollections.observableArrayList(list));

            if (teacherId == null) {
                averageLabel.setText("Select a teacher to see the average score");
            } else {
                averageLabel.setText(String.format("Average score: %.2f / 5  (%d evaluations)",
                        evaluationService.getAverageScore(teacherId), list.size()));
            }
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }
}