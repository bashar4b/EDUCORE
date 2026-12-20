package com.educore.controller;

import com.educore.model.EarlyDeparture;
import com.educore.model.GateLog;
import com.educore.model.Student;
import com.educore.service.SecurityService;
import com.educore.service.StudentService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GateLogController {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String SEPARATOR = " - ";

    @FXML private ComboBox<String> studentBox;

    @FXML private TableView<GateLog> gateTable;
    @FXML private TableColumn<GateLog, String> gateTimeColumn;
    @FXML private TableColumn<GateLog, String> gateStudentColumn;
    @FXML private TableColumn<GateLog, String> gateTypeColumn;

    @FXML private TableView<EarlyDeparture> requestTable;
    @FXML private TableColumn<EarlyDeparture, String> reqIdColumn;
    @FXML private TableColumn<EarlyDeparture, String> reqStudentColumn;
    @FXML private TableColumn<EarlyDeparture, String> reqReasonColumn;
    @FXML private TableColumn<EarlyDeparture, String> reqTimeColumn;
    @FXML private TableColumn<EarlyDeparture, String> reqStatusColumn;

    private final SecurityService securityService = new SecurityService();
    private final StudentService studentService = new StudentService();
    private final Map<String, String> studentNames = new HashMap<>();

    @FXML
    private void initialize() {
        gateTimeColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getEventTime().format(FORMAT)));
        gateStudentColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(d.getValue().getStudentId())));
        gateTypeColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getEventType()));
        gateTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        reqIdColumn.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        reqStudentColumn.setCellValueFactory(d ->
                new SimpleStringProperty(label(d.getValue().getStudentId())));
        reqReasonColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getReason()));
        reqTimeColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getDepartureTime().format(FORMAT)));
        reqStatusColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus()));
        requestTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        loadStudents();
        refreshGateLog();
        refreshRequests();
    }

    @FXML
    private void handleEntry() {
        try {
            securityService.recordEntry(selectedStudentId());
            refreshGateLog();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        try {
            securityService.recordExit(selectedStudentId());
            refreshGateLog();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleApprove() {
        decide(true);
    }

    @FXML
    private void handleReject() {
        decide(false);
    }

    @FXML
    private void handleRefresh() {
        refreshGateLog();
        refreshRequests();
    }

    private void decide(boolean approve) {
        EarlyDeparture selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a request first");
            return;
        }
        try {
            if (approve) {
                securityService.approve(selected.getId());
            } else {
                securityService.reject(selected.getId());
            }
            refreshRequests();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void loadStudents() {
        try {
            List<String> items = new ArrayList<>();
            for (Student s : studentService.findAll()) {
                String name = s.getFirstName() + " " + s.getLastName();
                studentNames.put(s.getStudentId(), name);
                items.add(s.getStudentId() + SEPARATOR + name);
            }
            studentBox.setItems(FXCollections.observableArrayList(items));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private String selectedStudentId() {
        String value = studentBox.getValue();
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Select a student first");
        }
        int index = value.indexOf(SEPARATOR);
        return index < 0 ? value.trim() : value.substring(0, index).trim();
    }

    private String label(String studentId) {
        String name = studentNames.get(studentId);
        return name == null ? studentId : studentId + SEPARATOR + name;
    }

    private void refreshGateLog() {
        try {
            gateTable.setItems(FXCollections.observableArrayList(securityService.findAllGateLogs()));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void refreshRequests() {
        try {
            requestTable.setItems(FXCollections.observableArrayList(securityService.findAllRequests()));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }
}