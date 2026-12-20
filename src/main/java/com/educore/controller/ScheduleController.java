package com.educore.controller;

import com.educore.model.Classroom;
import com.educore.model.Schedule;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScheduleController {

    private static final String ALL = "All classes";
    private static final String SEPARATOR = " - ";
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter STORE_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final List<String> DAYS = List.of(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

    @FXML private ComboBox<String> filterBox;

    @FXML private TableView<Schedule> scheduleTable;
    @FXML private TableColumn<Schedule, String> idColumn;
    @FXML private TableColumn<Schedule, String> classColumn;
    @FXML private TableColumn<Schedule, String> subjectColumn;
    @FXML private TableColumn<Schedule, String> teacherColumn;
    @FXML private TableColumn<Schedule, String> dayColumn;
    @FXML private TableColumn<Schedule, String> startColumn;
    @FXML private TableColumn<Schedule, String> endColumn;

    @FXML private TextField idField;
    @FXML private ComboBox<String> classBox;
    @FXML private ComboBox<String> subjectBox;
    @FXML private ComboBox<String> teacherBox;
    @FXML private ComboBox<String> dayBox;
    @FXML private TextField startField;
    @FXML private TextField endField;
    @FXML private Button addButton;

    private final ClassroomService classroomService = new ClassroomService();
    private final TeacherService teacherService = new TeacherService();

    private final Map<String, String> classNames = new HashMap<>();
    private final Map<String, String> subjectNames = new HashMap<>();
    private final Map<String, String> teacherNames = new HashMap<>();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getScheduleId()));
        classColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(classNames, d.getValue().getClassId())));
        subjectColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(subjectNames, d.getValue().getSubjectId())));
        teacherColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(teacherNames, d.getValue().getTeacherId())));
        dayColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDay()));
        startColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStartTime()));
        endColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEndTime()));
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        dayBox.setItems(FXCollections.observableArrayList(DAYS));

        scheduleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, selected) -> {
                    if (selected != null) {
                        fillForm(selected);
                    }
                });

        loadOptions();
        refreshTable();
    }

    @FXML
    private void handleFilter() {
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        try {
            Schedule schedule = readSchedule(idField.getText().trim());
            checkConflicts(schedule);
            classroomService.addSchedule(schedule);
            AlertHelper.showInfo("Schedule added successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Schedule selected = scheduleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a schedule first");
            return;
        }
        try {
            Schedule schedule = readSchedule(selected.getScheduleId());
            checkConflicts(schedule);
            classroomService.updateSchedule(schedule);
            AlertHelper.showInfo("Schedule updated successfully");
            clearForm();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Schedule selected = scheduleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a schedule first");
            return;
        }
        if (!AlertHelper.confirm("Delete schedule " + selected.getScheduleId() + "?")) {
            return;
        }
        try {
            classroomService.deleteSchedule(selected.getScheduleId());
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

    private Schedule readSchedule(String scheduleId) {
        String classId = idOf(classBox.getValue(), "class");
        String subjectId = idOf(subjectBox.getValue(), "subject");
        String teacherId = idOf(teacherBox.getValue(), "teacher");

        String day = dayBox.getValue();
        if (day == null) {
            throw new IllegalArgumentException("Select a day");
        }

        String start = normalizeTime(startField.getText(), "Start time");
        String end = normalizeTime(endField.getText(), "End time");
        if (!LocalTime.parse(start).isBefore(LocalTime.parse(end))) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        return new Schedule(scheduleId, classId, subjectId, teacherId, day, start, end);
    }

    // يمنع تداخل الحصص لنفس الصف أو لنفس المعلم بنفس اليوم
    private void checkConflicts(Schedule candidate) {
        LocalTime start = LocalTime.parse(candidate.getStartTime());
        LocalTime end = LocalTime.parse(candidate.getEndTime());

        for (Schedule other : classroomService.findAllSchedules()) {
            if (other.getScheduleId().equals(candidate.getScheduleId())
                    || !other.getDay().equals(candidate.getDay())) {
                continue;
            }
            boolean sameClass = other.getClassId().equals(candidate.getClassId());
            boolean sameTeacher = other.getTeacherId().equals(candidate.getTeacherId());
            if (!sameClass && !sameTeacher) {
                continue;
            }
            try {
                LocalTime otherStart = LocalTime.parse(other.getStartTime());
                LocalTime otherEnd = LocalTime.parse(other.getEndTime());
                if (start.isBefore(otherEnd) && otherStart.isBefore(end)) {
                    throw new IllegalArgumentException("Time conflict with schedule "
                            + other.getScheduleId()
                            + (sameClass ? " (same class)" : " (same teacher)"));
                }
            } catch (DateTimeParseException e) {
                // سجل قديم بصيغة وقت غير معروفة، نتجاهله
            }
        }
    }

    private String normalizeTime(String text, String label) {
        try {
            return LocalTime.parse(text.trim(), INPUT_FORMAT).format(STORE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " must be in HH:mm format, e.g. 08:30");
        }
    }

    private void loadOptions() {
        try {
            classNames.clear();
            subjectNames.clear();
            teacherNames.clear();

            List<String> classItems = new ArrayList<>();
            for (Classroom c : classroomService.findAllClassrooms()) {
                classNames.put(c.getClassId(), c.getName());
                classItems.add(option(c.getClassId(), c.getName()));
            }
            List<String> subjectItems = new ArrayList<>();
            for (Subject s : classroomService.findAllSubjects()) {
                subjectNames.put(s.getSubjectId(), s.getName());
                subjectItems.add(option(s.getSubjectId(), s.getName()));
            }
            List<String> teacherItems = new ArrayList<>();
            for (Teacher t : teacherService.findAll()) {
                String name = t.getFirstName() + " " + t.getLastName();
                teacherNames.put(t.getTeacherId(), name);
                teacherItems.add(option(t.getTeacherId(), name));
            }

            classBox.setItems(FXCollections.observableArrayList(classItems));
            subjectBox.setItems(FXCollections.observableArrayList(subjectItems));
            teacherBox.setItems(FXCollections.observableArrayList(teacherItems));

            List<String> filterItems = new ArrayList<>();
            filterItems.add(ALL);
            filterItems.addAll(classItems);
            filterBox.setItems(FXCollections.observableArrayList(filterItems));
            filterBox.setValue(ALL);
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void refreshTable() {
        try {
            String filter = filterBox.getValue();
            String filterClassId = (filter == null || ALL.equals(filter)) ? null : idOf(filter, "class");

            List<Schedule> result = new ArrayList<>();
            for (Schedule s : classroomService.findAllSchedules()) {
                if (filterClassId == null || s.getClassId().equals(filterClassId)) {
                    result.add(s);
                }
            }
            result.sort(Comparator.comparingInt((Schedule s) -> DAYS.indexOf(s.getDay()))
                    .thenComparing(Schedule::getStartTime));
            scheduleTable.setItems(FXCollections.observableArrayList(result));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private String option(String id, String name) {
        return id + SEPARATOR + name;
    }

    private String label(Map<String, String> names, String id) {
        String name = names.get(id);
        return name == null ? id : option(id, name);
    }

    private String idOf(String value, String what) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Select a " + what);
        }
        int index = value.indexOf(SEPARATOR);
        return index < 0 ? value.trim() : value.substring(0, index).trim();
    }

    private void fillForm(Schedule s) {
        idField.setText(s.getScheduleId());
        classBox.setValue(label(classNames, s.getClassId()));
        subjectBox.setValue(label(subjectNames, s.getSubjectId()));
        teacherBox.setValue(label(teacherNames, s.getTeacherId()));
        dayBox.setValue(s.getDay());
        startField.setText(s.getStartTime());
        endField.setText(s.getEndTime());
        idField.setDisable(true);
        addButton.setDisable(true);
    }

    private void clearForm() {
        scheduleTable.getSelectionModel().clearSelection();
        idField.clear();
        classBox.setValue(null);
        subjectBox.setValue(null);
        teacherBox.setValue(null);
        dayBox.setValue(null);
        startField.clear();
        endField.clear();
        idField.setDisable(false);
        addButton.setDisable(false);
    }
}