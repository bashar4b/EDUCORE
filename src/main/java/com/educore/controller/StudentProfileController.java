package com.educore.controller;

import com.educore.exception.NotFoundException;
import com.educore.model.Attendance;
import com.educore.model.Exam;
import com.educore.model.GateLog;
import com.educore.model.Grade;
import com.educore.model.Homework;
import com.educore.model.Parent;
import com.educore.model.Schedule;
import com.educore.model.Student;
import com.educore.model.Subject;
import com.educore.model.UserAccount;
import com.educore.service.AttendanceService;
import com.educore.service.ClassroomService;
import com.educore.service.GradeService;
import com.educore.service.HomeworkService;
import com.educore.service.ParentService;
import com.educore.service.SecurityService;
import com.educore.service.SessionManager;
import com.educore.service.StudentService;
import com.educore.util.AlertHelper;
import com.educore.util.ChartHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentProfileController {

    private static final String SEPARATOR = " - ";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final List<String> DAYS = List.of(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

    @FXML private HBox selectorBox;
    @FXML private ComboBox<String> studentBox;
    @FXML private TextField searchField;

    @FXML private Label nameLabel;
    @FXML private Label detailsLabel;
    @FXML private Label averageLabel;
    @FXML private Label attendanceLabel;

    @FXML private TableView<Grade> gradeTable;
    @FXML private TableColumn<Grade, String> gradeExamColumn;
    @FXML private TableColumn<Grade, String> gradeSubjectColumn;
    @FXML private TableColumn<Grade, String> gradeScoreColumn;
    @FXML private TableColumn<Grade, String> gradeMaxColumn;
    @FXML private TableColumn<Grade, String> gradePercentColumn;

    @FXML private TableView<Attendance> attendanceTable;
    @FXML private TableColumn<Attendance, String> attDateColumn;
    @FXML private TableColumn<Attendance, String> attStatusColumn;

    @FXML private TableView<Homework> homeworkTable;
    @FXML private TableColumn<Homework, String> hwSubjectColumn;
    @FXML private TableColumn<Homework, String> hwTitleColumn;
    @FXML private TableColumn<Homework, String> hwDueColumn;
    @FXML private TableColumn<Homework, String> hwDescriptionColumn;

    @FXML private TableView<Schedule> scheduleTable;
    @FXML private TableColumn<Schedule, String> schDayColumn;
    @FXML private TableColumn<Schedule, String> schStartColumn;
    @FXML private TableColumn<Schedule, String> schEndColumn;
    @FXML private TableColumn<Schedule, String> schSubjectColumn;

    @FXML private TableView<GateLog> gateTable;
    @FXML private TableColumn<GateLog, String> gateTimeColumn;
    @FXML private TableColumn<GateLog, String> gateTypeColumn;

    @FXML private VBox chartsBox;

    private final StudentService studentService = new StudentService();
    private final ParentService parentService = new ParentService();
    private final GradeService gradeService = new GradeService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final HomeworkService homeworkService = new HomeworkService();
    private final ClassroomService classroomService = new ClassroomService();
    private final SecurityService securityService = new SecurityService();

    private final Map<String, Exam> exams = new HashMap<>();
    private final Map<String, String> subjectNames = new HashMap<>();

    private Map<String, Double> examPercents = new LinkedHashMap<>();
    private Map<String, Integer> attendanceCounts = new LinkedHashMap<>();

    // قائمة الطلاب بعد فلترة البحث، وآخر طالب تم اختياره
    private FilteredList<String> filteredStudents;
    private String lastSelected;

    @FXML
    private void initialize() {
        setupColumns();
        loadReferenceData();

        UserAccount user = SessionManager.getCurrentUser();
        String role = user.getRole();

        // الطالب يشوف ملفه فقط
        if ("STUDENT".equals(role)) {
            selectorBox.setVisible(false);
            selectorBox.setManaged(false);
            loadStudent(user.getPersonId());
            return;
        }

        List<String> items;
        try {
            items = "PARENT".equals(role) ? childOptions(user.getPersonId()) : allStudentOptions();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
            return;
        }

        filteredStudents = new FilteredList<>(FXCollections.observableArrayList(items), item -> true);
        studentBox.setItems(filteredStudents);
        studentBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                lastSelected = newValue;
                loadStudent(idOf(newValue));
            }
        });
        setupSearch(role);

        if (items.isEmpty()) {
            nameLabel.setText("No students to show");
        } else {
            studentBox.setValue(items.get(0));
        }
    }

    // البحث للمدير والمعلم فقط، ولي الأمر عنده قائمة أبنائه فقط
    private void setupSearch(String role) {
        if ("PARENT".equals(role)) {
            searchField.setVisible(false);
            searchField.setManaged(false);
            return;
        }
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applySearch(newValue));
        searchField.setOnAction(e -> {
            if (!filteredStudents.isEmpty()) {
                studentBox.setValue(filteredStudents.get(0));
            }
        });
    }

    // يفلتر القائمة بالاسم أو برقم الطالب
    private void applySearch(String query) {
        String text = query == null ? "" : query.trim().toLowerCase();
        filteredStudents.setPredicate(item -> text.isEmpty() || item.toLowerCase().contains(text));

        if (!text.isEmpty() && filteredStudents.size() == 1) {
            studentBox.setValue(filteredStudents.get(0));
        } else if (studentBox.getValue() == null && lastSelected != null
                && filteredStudents.contains(lastSelected)) {
            studentBox.setValue(lastSelected);
        }
    }

    private void setupColumns() {
        gradeExamColumn.setCellValueFactory(d -> {
            Exam e = exams.get(d.getValue().getExamId());
            return text(e == null ? d.getValue().getExamId() : e.getTitle());
        });
        gradeSubjectColumn.setCellValueFactory(d -> {
            Exam e = exams.get(d.getValue().getExamId());
            return text(e == null ? "" : subjectNames.getOrDefault(e.getSubjectId(), e.getSubjectId()));
        });
        gradeScoreColumn.setCellValueFactory(d -> text(String.valueOf(d.getValue().getScore())));
        gradeMaxColumn.setCellValueFactory(d -> {
            Exam e = exams.get(d.getValue().getExamId());
            return text(e == null ? "" : String.valueOf(e.getMaxScore()));
        });
        gradePercentColumn.setCellValueFactory(d -> {
            Exam e = exams.get(d.getValue().getExamId());
            return text(e == null || e.getMaxScore() <= 0 ? ""
                    : String.format("%.1f%%", d.getValue().getScore() / e.getMaxScore() * 100));
        });

        attDateColumn.setCellValueFactory(d -> text(d.getValue().getDate()));
        attStatusColumn.setCellValueFactory(d -> text(d.getValue().getStatus()));

        hwSubjectColumn.setCellValueFactory(d ->
                text(subjectNames.getOrDefault(d.getValue().getSubjectId(), d.getValue().getSubjectId())));
        hwTitleColumn.setCellValueFactory(d -> text(d.getValue().getTitle()));
        hwDueColumn.setCellValueFactory(d -> text(d.getValue().getDueDate()));
        hwDescriptionColumn.setCellValueFactory(d -> text(d.getValue().getDescription()));

        schDayColumn.setCellValueFactory(d -> text(d.getValue().getDay()));
        schStartColumn.setCellValueFactory(d -> text(d.getValue().getStartTime()));
        schEndColumn.setCellValueFactory(d -> text(d.getValue().getEndTime()));
        schSubjectColumn.setCellValueFactory(d ->
                text(subjectNames.getOrDefault(d.getValue().getSubjectId(), d.getValue().getSubjectId())));

        gateTimeColumn.setCellValueFactory(d -> text(d.getValue().getEventTime().format(TIME_FORMAT)));
        gateTypeColumn.setCellValueFactory(d -> text(d.getValue().getEventType()));

        gradeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        attendanceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        homeworkTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        gateTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void loadReferenceData() {
        try {
            for (Exam e : gradeService.findAllExams()) {
                exams.put(e.getExamId(), e);
            }
            for (Subject s : classroomService.findAllSubjects()) {
                subjectNames.put(s.getSubjectId(), s.getName());
            }
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private List<String> childOptions(String parentId) {
        Parent parent = parentService.findById(parentId);
        List<String> items = new ArrayList<>();
        for (String id : parent.getStudentIds()) {
            try {
                Student s = studentService.findById(id);
                items.add(id + SEPARATOR + s.getFirstName() + " " + s.getLastName());
            } catch (NotFoundException e) {
                // ابن محذوف، نتجاهله
            }
        }
        return items;
    }

    private List<String> allStudentOptions() {
        List<String> items = new ArrayList<>();
        for (Student s : studentService.findAll()) {
            items.add(s.getStudentId() + SEPARATOR + s.getFirstName() + " " + s.getLastName());
        }
        return items;
    }

    // يحمّل ملف طالب واحد بكل أقسامه
    private void loadStudent(String studentId) {
        try {
            Student student = studentService.findById(studentId);
            nameLabel.setText(student.getFirstName() + " " + student.getLastName());
            detailsLabel.setText("ID: " + student.getStudentId()
                    + "   |   Class: " + student.getClassName()
                    + "   |   Email: " + student.getEmail()
                    + "   |   Phone: " + student.getPhone());
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
            return;
        }

        loadGrades(studentId);
        loadAttendance(studentId);
        loadHomework(studentId);
        loadSchedule(studentId);
        loadGateLog(studentId);
        buildCharts();
    }

    private void loadGrades(String studentId) {
        examPercents = new LinkedHashMap<>();
        try {
            List<Grade> grades = gradeService.findGradesByStudent(studentId);
            gradeTable.setItems(FXCollections.observableArrayList(grades));

            for (Grade g : grades) {
                Exam exam = exams.get(g.getExamId());
                if (exam != null && exam.getMaxScore() > 0) {
                    String key = exam.getTitle();
                    if (examPercents.containsKey(key)) {
                        key = key + " (" + exam.getExamId() + ")";
                    }
                    examPercents.put(key, g.getScore() / exam.getMaxScore() * 100);
                }
            }
            averageLabel.setText(grades.isEmpty() ? "Average score: no grades yet"
                    : String.format("Average score: %.1f%%", gradeService.getAverageForStudent(studentId)));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void loadAttendance(String studentId) {
        attendanceCounts = new LinkedHashMap<>();
        try {
            List<Attendance> list = new ArrayList<>(attendanceService.findByStudent(studentId));
            list.sort(Comparator.comparing(Attendance::getDate).reversed());
            attendanceTable.setItems(FXCollections.observableArrayList(list));

            for (Attendance a : list) {
                attendanceCounts.merge(a.getStatus(), 1, Integer::sum);
            }
            attendanceLabel.setText(list.isEmpty() ? "Attendance rate: no records yet"
                    : String.format("Attendance rate: %.1f%%", attendanceService.getAttendanceRate(studentId)));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void loadHomework(String studentId) {
        try {
            List<Homework> list = new ArrayList<>(homeworkService.findForStudent(studentId));
            list.sort(Comparator.comparing(Homework::getDueDate));
            homeworkTable.setItems(FXCollections.observableArrayList(list));
        } catch (NotFoundException e) {
            homeworkTable.setItems(FXCollections.observableArrayList());
            homeworkTable.setPlaceholder(new Label("This student's class was not found in Classrooms"));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void loadSchedule(String studentId) {
        try {
            List<Schedule> list = new ArrayList<>(classroomService.findSchedulesForStudent(studentId));
            list.sort(Comparator.comparingInt((Schedule s) -> DAYS.indexOf(s.getDay()))
                    .thenComparing(Schedule::getStartTime));
            scheduleTable.setItems(FXCollections.observableArrayList(list));
        } catch (NotFoundException e) {
            scheduleTable.setItems(FXCollections.observableArrayList());
            scheduleTable.setPlaceholder(new Label("This student's class was not found in Classrooms"));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void loadGateLog(String studentId) {
        try {
            gateTable.setItems(FXCollections.observableArrayList(
                    securityService.findGateLogsByStudent(studentId)));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void buildCharts() {
        BarChart<String, Number> barChart = ChartHelper.createBarChart(
                "Exam results (%)", "Exam", "Percent", examPercents);
        PieChart pieChart = ChartHelper.createPieChart("Attendance", attendanceCounts);
        barChart.setPrefHeight(320);
        pieChart.setPrefHeight(320);
        chartsBox.getChildren().setAll(barChart, pieChart);
    }

    private SimpleStringProperty text(String value) {
        return new SimpleStringProperty(value == null ? "" : value);
    }

    private String idOf(String value) {
        int index = value.indexOf(SEPARATOR);
        return index < 0 ? value.trim() : value.substring(0, index).trim();
    }
}