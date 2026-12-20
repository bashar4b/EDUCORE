package com.educore.controller;

import com.educore.model.Attendance;
import com.educore.model.Classroom;
import com.educore.model.Student;
import com.educore.service.AttendanceService;
import com.educore.service.ClassroomService;
import com.educore.service.StudentService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceController {

    @FXML private ComboBox<String> classBox;
    @FXML private DatePicker datePicker;
    @FXML private Label summaryLabel;

    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> idColumn;
    @FXML private TableColumn<Student, String> nameColumn;
    @FXML private TableColumn<Student, String> statusColumn;

    private final AttendanceService attendanceService = new AttendanceService();
    private final StudentService studentService = new StudentService();
    private final ClassroomService classroomService = new ClassroomService();

    // سجلات الحضور لليوم المختار (رقم الطالب ← السجل)
    private final Map<String, Attendance> records = new HashMap<>();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStudentId()));
        nameColumn.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFirstName() + " " + d.getValue().getLastName()));
        statusColumn.setCellValueFactory(d -> {
            Attendance record = records.get(d.getValue().getStudentId());
            return new SimpleStringProperty(record == null ? "Not marked" : record.getStatus());
        });
        studentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        studentTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        datePicker.setValue(LocalDate.now());

        try {
            List<String> names = new ArrayList<>();
            for (Classroom c : classroomService.findAllClassrooms()) {
                names.add(c.getName());
            }
            classBox.setItems(FXCollections.observableArrayList(names));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }

        classBox.valueProperty().addListener((obs, oldValue, newValue) -> refresh());
        datePicker.valueProperty().addListener((obs, oldValue, newValue) -> refresh());
    }

    @FXML
    private void handlePresent() {
        mark(AttendanceService.PRESENT);
    }

    @FXML
    private void handleAbsent() {
        mark(AttendanceService.ABSENT);
    }

    @FXML
    private void handleLate() {
        mark(AttendanceService.LATE);
    }

    @FXML
    private void handleAllPresent() {
        studentTable.getSelectionModel().selectAll();
        mark(AttendanceService.PRESENT);
    }

    private void mark(String status) {
        List<Student> selected = new ArrayList<>(studentTable.getSelectionModel().getSelectedItems());
        if (selected.isEmpty()) {
            AlertHelper.showError("Select one or more students first");
            return;
        }
        String date = datePicker.getValue().toString();
        try {
            for (Student s : selected) {
                Attendance existing = records.get(s.getStudentId());
                if (existing == null) {
                    attendanceService.markAttendance(
                            new Attendance(date + "-" + s.getStudentId(), s.getStudentId(), date, status));
                } else if (!existing.getStatus().equals(status)) {
                    attendanceService.updateAttendance(
                            new Attendance(existing.getAttendanceId(), s.getStudentId(), date, status));
                }
            }
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
        refresh();
    }

    private void refresh() {
        records.clear();
        String className = classBox.getValue();
        LocalDate date = datePicker.getValue();
        if (className == null || date == null) {
            studentTable.setItems(FXCollections.observableArrayList());
            summaryLabel.setText("");
            return;
        }
        try {
            List<Student> students = studentService.filterByClass(className);
            for (Attendance a : attendanceService.findAll()) {
                if (a.getDate().equals(date.toString())) {
                    records.put(a.getStudentId(), a);
                }
            }
            studentTable.setItems(FXCollections.observableArrayList(students));

            int present = 0;
            int absent = 0;
            int late = 0;
            for (Student s : students) {
                Attendance a = records.get(s.getStudentId());
                if (a == null) {
                    continue;
                }
                switch (a.getStatus()) {
                    case AttendanceService.PRESENT -> present++;
                    case AttendanceService.ABSENT -> absent++;
                    case AttendanceService.LATE -> late++;
                    default -> { }
                }
            }
            int notMarked = students.size() - present - absent - late;
            summaryLabel.setText("Present: " + present + "   Absent: " + absent
                    + "   Late: " + late + "   Not marked: " + notMarked);
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }
}