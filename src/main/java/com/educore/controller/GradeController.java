package com.educore.controller;

import com.educore.model.Classroom;
import com.educore.model.Exam;
import com.educore.model.Grade;
import com.educore.model.Student;
import com.educore.model.Subject;
import com.educore.service.ClassroomService;
import com.educore.service.GradeService;
import com.educore.service.StudentService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradeController {

    private static final String SEPARATOR = " - ";

    // ===== تبويب الامتحانات =====
    @FXML private TableView<Exam> examTable;
    @FXML private TableColumn<Exam, String> examIdColumn;
    @FXML private TableColumn<Exam, String> examClassColumn;
    @FXML private TableColumn<Exam, String> examSubjectColumn;
    @FXML private TableColumn<Exam, String> examTitleColumn;
    @FXML private TableColumn<Exam, String> examDateColumn;
    @FXML private TableColumn<Exam, String> examMaxColumn;

    @FXML private TextField examIdField;
    @FXML private ComboBox<String> examClassBox;
    @FXML private ComboBox<String> examSubjectBox;
    @FXML private TextField examTitleField;
    @FXML private DatePicker examDatePicker;
    @FXML private TextField examMaxField;
    @FXML private Button addExamButton;

    // ===== تبويب العلامات =====
    @FXML private ComboBox<String> gradeExamBox;
    @FXML private ComboBox<String> gradeStudentBox;
    @FXML private TextField scoreField;
    @FXML private Label maxLabel;
    @FXML private Button addGradeButton;

    @FXML private TableView<Grade> gradeTable;
    @FXML private TableColumn<Grade, String> gradeStudentColumn;
    @FXML private TableColumn<Grade, String> gradeScoreColumn;
    @FXML private TableColumn<Grade, String> gradePercentColumn;

    private final GradeService gradeService = new GradeService();
    private final ClassroomService classroomService = new ClassroomService();
    private final StudentService studentService = new StudentService();

    private final Map<String, String> classNames = new HashMap<>();
    private final Map<String, String> subjectNames = new HashMap<>();
    private final Map<String, String> studentNames = new HashMap<>();
    private List<Exam> exams = new ArrayList<>();

    @FXML
    private void initialize() {
        examIdColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getExamId()));
        examClassColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(classNames, d.getValue().getClassId())));
        examSubjectColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(subjectNames, d.getValue().getSubjectId())));
        examTitleColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        examDateColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getExamDate()));
        examMaxColumn.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getMaxScore())));
        examTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        gradeStudentColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(studentNames, d.getValue().getStudentId())));
        gradeScoreColumn.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getScore())));
        gradePercentColumn.setCellValueFactory(d -> {
            Exam exam = selectedExam();
            String text = exam == null ? "" :
                    String.format("%.1f%%", d.getValue().getScore() / exam.getMaxScore() * 100);
            return new SimpleStringProperty(text);
        });
        gradeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        examTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillExamForm(selected);
                    }
                });
        gradeTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillGradeForm(selected);
                    }
                });
        gradeExamBox.valueProperty().addListener((obs, oldValue, newValue) -> onExamChosen());

        loadOptions();
        refreshExams();
    }

    // ===================== الامتحانات =====================

    @FXML
    private void handleAddExam() {
        try {
            gradeService.addExam(readExam(examIdField.getText().trim()));
            AlertHelper.showInfo("Exam added successfully");
            clearExamForm();
            refreshExams();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateExam() {
        Exam selected = examTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select an exam first");
            return;
        }
        try {
            gradeService.updateExam(readExam(selected.getExamId()));
            AlertHelper.showInfo("Exam updated successfully");
            clearExamForm();
            refreshExams();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeleteExam() {
        Exam selected = examTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select an exam first");
            return;
        }
        if (!AlertHelper.confirm("Delete exam " + selected.getTitle()
                + " and all its grades?")) {
            return;
        }
        try {
            for (Grade g : gradeService.findGradesByExam(selected.getExamId())) {
                gradeService.deleteGrade(g.getGradeId());
            }
            gradeService.deleteExam(selected.getExamId());
            clearExamForm();
            refreshExams();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleClearExam() {
        clearExamForm();
    }

    private Exam readExam(String examId) {
        String classId = idOf(examClassBox.getValue(), "class");
        String subjectId = idOf(examSubjectBox.getValue(), "subject");
        LocalDate date = examDatePicker.getValue();
        if (date == null) {
            throw new IllegalArgumentException("Select the exam date");
        }
        double max = parseNumber(examMaxField.getText(), "Maximum score");
        return new Exam(examId, classId, subjectId, examTitleField.getText(), date.toString(), max);
    }

    // ===================== العلامات =====================

    @FXML
    private void handleAddGrade() {
        try {
            Exam exam = requireExam();
            String studentId = idOf(gradeStudentBox.getValue(), "student");
            double score = parseNumber(scoreField.getText(), "Score");
            gradeService.addGrade(new Grade(exam.getExamId() + "-" + studentId,
                    exam.getExamId(), studentId, score));
            clearGradeForm();
            refreshGrades();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateGrade() {
        Grade selected = gradeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a grade first");
            return;
        }
        try {
            double score = parseNumber(scoreField.getText(), "Score");
            gradeService.updateGrade(new Grade(selected.getGradeId(), selected.getExamId(),
                    selected.getStudentId(), score));
            clearGradeForm();
            refreshGrades();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeleteGrade() {
        Grade selected = gradeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a grade first");
            return;
        }
        if (!AlertHelper.confirm("Delete this grade?")) {
            return;
        }
        try {
            gradeService.deleteGrade(selected.getGradeId());
            clearGradeForm();
            refreshGrades();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleClearGrade() {
        clearGradeForm();
    }

    // يتغير الامتحان المختار: نعرض طلاب صفه وعلاماته
    private void onExamChosen() {
        Exam exam = selectedExam();
        clearGradeForm();
        if (exam == null) {
            gradeStudentBox.setItems(FXCollections.observableArrayList());
            gradeTable.setItems(FXCollections.observableArrayList());
            maxLabel.setText("");
            return;
        }
        maxLabel.setText("Max score: " + exam.getMaxScore());

        List<String> items = new ArrayList<>();
        String className = classNames.get(exam.getClassId());
        if (className != null) {
            try {
                for (Student s : studentService.filterByClass(className)) {
                    items.add(s.getStudentId() + SEPARATOR + s.getFirstName() + " " + s.getLastName());
                }
            } catch (RuntimeException e) {
                AlertHelper.showError(e.getMessage());
            }
        }
        gradeStudentBox.setItems(FXCollections.observableArrayList(items));
        refreshGrades();
    }

    private void refreshGrades() {
        Exam exam = selectedExam();
        if (exam == null) {
            return;
        }
        try {
            gradeTable.setItems(FXCollections.observableArrayList(
                    gradeService.findGradesByExam(exam.getExamId())));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    // ===================== أدوات مساعدة =====================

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
            for (Student s : studentService.findAll()) {
                studentNames.put(s.getStudentId(), s.getFirstName() + " " + s.getLastName());
            }
            examClassBox.setItems(FXCollections.observableArrayList(classItems));
            examSubjectBox.setItems(FXCollections.observableArrayList(subjectItems));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void refreshExams() {
        try {
            exams = gradeService.findAllExams();
            examTable.setItems(FXCollections.observableArrayList(exams));

            String current = gradeExamBox.getValue();
            List<String> items = new ArrayList<>();
            for (Exam e : exams) {
                items.add(e.getExamId() + SEPARATOR + e.getTitle());
            }
            gradeExamBox.setItems(FXCollections.observableArrayList(items));
            if (current != null && items.contains(current)) {
                gradeExamBox.setValue(current);
            }
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private Exam selectedExam() {
        String value = gradeExamBox.getValue();
        if (value == null || value.isBlank()) {
            return null;
        }
        String id = idOf(value, "exam");
        for (Exam e : exams) {
            if (e.getExamId().equals(id)) {
                return e;
            }
        }
        return null;
    }

    private Exam requireExam() {
        Exam exam = selectedExam();
        if (exam == null) {
            throw new IllegalArgumentException("Select an exam first");
        }
        return exam;
    }

    private double parseNumber(String text, String what) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(what + " must be a number");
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

    private void fillExamForm(Exam e) {
        examIdField.setText(e.getExamId());
        examClassBox.setValue(label(classNames, e.getClassId()));
        examSubjectBox.setValue(label(subjectNames, e.getSubjectId()));
        examTitleField.setText(e.getTitle());
        examMaxField.setText(String.valueOf(e.getMaxScore()));
        try {
            examDatePicker.setValue(LocalDate.parse(e.getExamDate()));
        } catch (DateTimeParseException ex) {
            examDatePicker.setValue(null);
        }
        examIdField.setDisable(true);
        addExamButton.setDisable(true);
    }

    private void clearExamForm() {
        examTable.getSelectionModel().clearSelection();
        examIdField.clear();
        examClassBox.setValue(null);
        examSubjectBox.setValue(null);
        examTitleField.clear();
        examDatePicker.setValue(null);
        examMaxField.clear();
        examIdField.setDisable(false);
        addExamButton.setDisable(false);
    }

    private void fillGradeForm(Grade g) {
        gradeStudentBox.setValue(label(studentNames, g.getStudentId()));
        scoreField.setText(String.valueOf(g.getScore()));
        gradeStudentBox.setDisable(true);
        addGradeButton.setDisable(true);
    }

    private void clearGradeForm() {
        gradeTable.getSelectionModel().clearSelection();
        gradeStudentBox.setValue(null);
        scoreField.clear();
        gradeStudentBox.setDisable(false);
        addGradeButton.setDisable(false);
    }
}