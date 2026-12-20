package com.educore.controller;

import com.educore.model.Classroom;
import com.educore.model.Schedule;
import com.educore.model.Subject;
import com.educore.model.UserAccount;
import com.educore.service.ClassroomService;
import com.educore.service.SessionManager;
import com.educore.service.TeacherService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyScheduleController {

    private static final List<String> DAYS = List.of(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

    @FXML private TableView<Schedule> scheduleTable;
    @FXML private TableColumn<Schedule, String> dayColumn;
    @FXML private TableColumn<Schedule, String> startColumn;
    @FXML private TableColumn<Schedule, String> endColumn;
    @FXML private TableColumn<Schedule, String> classColumn;
    @FXML private TableColumn<Schedule, String> subjectColumn;
    @FXML private TableColumn<Schedule, String> teacherColumn;

    private final ClassroomService classroomService = new ClassroomService();
    private final TeacherService teacherService = new TeacherService();

    private final Map<String, String> classNames = new HashMap<>();
    private final Map<String, String> subjectNames = new HashMap<>();
    private final Map<String, String> teacherNames = new HashMap<>();

    @FXML
    private void initialize() {
        dayColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDay()));
        startColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStartTime()));
        endColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEndTime()));
        classColumn.setCellValueFactory(d -> new SimpleStringProperty(
                classNames.getOrDefault(d.getValue().getClassId(), d.getValue().getClassId())));
        subjectColumn.setCellValueFactory(d -> new SimpleStringProperty(
                subjectNames.getOrDefault(d.getValue().getSubjectId(), d.getValue().getSubjectId())));
        teacherColumn.setCellValueFactory(d ->
                new SimpleStringProperty(teacherName(d.getValue().getTeacherId())));
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        try {
            for (Classroom c : classroomService.findAllClassrooms()) {
                classNames.put(c.getClassId(), c.getName());
            }
            for (Subject s : classroomService.findAllSubjects()) {
                subjectNames.put(s.getSubjectId(), s.getName());
            }

            UserAccount user = SessionManager.getCurrentUser();
            List<Schedule> list = new ArrayList<>();
            if ("TEACHER".equals(user.getRole())) {
                list = classroomService.findSchedulesByTeacher(user.getPersonId());
            } else if ("STUDENT".equals(user.getRole())) {
                list = classroomService.findSchedulesForStudent(user.getPersonId());
            }

            list = new ArrayList<>(list);
            list.sort(Comparator.comparingInt((Schedule s) -> DAYS.indexOf(s.getDay()))
                    .thenComparing(Schedule::getStartTime));
            scheduleTable.setItems(FXCollections.observableArrayList(list));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private String teacherName(String teacherId) {
        return teacherNames.computeIfAbsent(teacherId, id -> {
            try {
                var teacher = teacherService.findById(id);
                return teacher.getFirstName() + " " + teacher.getLastName();
            } catch (RuntimeException e) {
                return id;
            }
        });
    }
}