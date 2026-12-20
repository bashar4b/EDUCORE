package com.educore.controller;

import com.educore.model.Notification;
import com.educore.service.NotificationService;
import com.educore.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;

public class NotificationController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TableView<Notification> notificationTable;
    @FXML private TableColumn<Notification, String> timeColumn;
    @FXML private TableColumn<Notification, String> messageColumn;
    @FXML private TableColumn<Notification, String> statusColumn;

    private final NotificationService notificationService = new NotificationService();

    @FXML
    private void initialize() {
        timeColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getCreatedAt().format(TIME_FORMAT)));
        messageColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMessage()));
        statusColumn.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().isRead() ? "Read" : "New"));
        notificationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // الإشعارات الجديدة بخط عريض
        notificationTable.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(Notification item, boolean empty) {
                super.updateItem(item, empty);
                setStyle(!empty && item != null && !item.isRead() ? "-fx-font-weight: bold;" : "");
            }
        });

        refresh();
    }

    @FXML
    private void handleMarkRead() {
        Notification selected = notificationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Select a notification first");
            return;
        }
        try {
            if (!selected.isRead()) {
                notificationService.markAsRead(selected.getId());
            }
            refresh();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleMarkAllRead() {
        try {
            for (Notification n : notificationService.findUnreadForCurrentParent()) {
                notificationService.markAsRead(n.getId());
            }
            refresh();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    private void refresh() {
        try {
            notificationTable.setItems(FXCollections.observableArrayList(
                    notificationService.findForCurrentParent()));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }
}