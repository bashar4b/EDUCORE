package com.educore.controller;

import com.educore.exception.NotFoundException;
import com.educore.model.EarlyDeparture;
import com.educore.model.Parent;
import com.educore.model.Student;
import com.educore.service.ParentService;
import com.educore.service.SecurityService;
import com.educore.service.SessionManager;
import com.educore.service.StudentService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EarlyDepartureController {

    private static final String SEPARATOR = " - ";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("H:mm");

    @FXML private ComboBox<String> childBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField reasonField;

    @FXML private TableView<EarlyDeparture> requestTable;
    @FXML private TableColumn<EarlyDeparture, String> studentColumn;
    @FXML private TableColumn<EarlyDeparture, String> reasonColumn;
    @FXML private TableColumn<EarlyDeparture, String> timeColumn;
    @FXML private TableColumn<EarlyDeparture, String> statusColumn;

    private final SecurityService securityService = new SecurityService();
    private final StudentService studentService = new StudentService();
    private final ParentService parentService = new ParentService();

    // رقم الابن ← اسمه
    private final Map<String, String> childNames = new LinkedHashMap<>();

    @FXML
    private void initialize() {
        studentColumn.setCellValueFactory(d -> {
            String id = d.getValue().getStudentId();
            String name = childNames.get(id);
            return new SimpleStringProperty(name == null ? id : id + SEPARATOR + name);
        });
        reasonColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getReason()));
        timeColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getDepartureTime().format(TIME_FORMAT)));
        statusColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        requestTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        datePicker.setValue(LocalDate.now());
        loadChildren();
        refreshTable();
    }

    @FXML
    private void handleSubmit() {
        try {
            String studentId = idOf(childBox.getValue());
            LocalDate date = datePicker.getValue();
            if (date == null) {
                throw new IllegalArgumentException("Select the departure date");
            }
            LocalDateTime when = LocalDateTime.of(date, parseTime(timeField.getText()));
            if (when.isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("Departure time cannot be in the past");
            }

            securityService.requestEarlyDeparture(studentId, reasonField.getText(), when);
            AlertHelper.showInfo("Your request was sent to the school administration");
            reasonField.clear();
            timeField.clear();
            refreshTable();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        refreshTable();
    }

    private void loadChildren() {
        try {
            childNames.clear();
            Parent parent = parentService.findById(SessionManager.getCurrentUser().getPersonId());
            List<String> items = new ArrayList<>();
            for (String id : parent.getStudentIds()) {
                try {
                    Student s = studentService.findById(id);
                    String name = s.getFirstName() + " " + s.getLastName();
                    childNames.put(id, name);
                    items.add(id + SEPARATOR + name);
                } catch (NotFoundException e) {
                    // ابن محذوف، نتجاهله
                }
            }
            childBox.setItems(FXCollections.observableArrayList(items));
            if (!items.isEmpty()) {
                childBox.setValue(items.get(0));
            }
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    // كل طلبات أبناء هذا الأب
    private void refreshTable() {
        try {
            List<EarlyDeparture> all = new ArrayList<>();
            for (String id : childNames.keySet()) {
                all.addAll(securityService.findRequestsByStudent(id));
            }
            all.sort(Comparator.comparing(EarlyDeparture::getDepartureTime).reversed());
            requestTable.setItems(FXCollections.observableArrayList(all));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private LocalTime parseTime(String text) {
        try {
            return LocalTime.parse(text.trim(), INPUT_FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Time must be in HH:mm format, e.g. 10:30");
        }
    }

    private String idOf(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Select a child");
        }
        int index = value.indexOf(SEPARATOR);
        return index < 0 ? value.trim() : value.substring(0, index).trim();
    }
}