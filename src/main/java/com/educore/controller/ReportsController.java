package com.educore.controller;

import com.educore.service.ReportService;
import com.educore.util.AlertHelper;
import com.educore.util.ChartHelper;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.Map;

public class ReportsController {

    @FXML private FlowPane statsPane;
    @FXML private VBox chartsBox;

    private final ReportService reportService = new ReportService();

    @FXML
    private void initialize() {
        refresh();
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    private void refresh() {
        try {
            statsPane.getChildren().clear();
            for (Map.Entry<String, Integer> entry : reportService.getSchoolStatistics().entrySet()) {
                Label value = new Label(String.valueOf(entry.getValue()));
                value.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
                Label title = new Label(entry.getKey());

                VBox card = new VBox(4, value, title);
                card.setAlignment(Pos.CENTER);
                card.setPrefWidth(120);
                card.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 12; "
                        + "-fx-background-radius: 6;");
                statsPane.getChildren().add(card);
            }

            BarChart<String, Number> scoreChart = ChartHelper.createBarChart(
                    "Average score by subject (%)", "Subject", "Average %",
                    reportService.getAverageScoreBySubject());
            PieChart attendanceChart = ChartHelper.createPieChart(
                    "Attendance", reportService.getAttendanceSummary());
            BarChart<String, Number> ratingChart = ChartHelper.createBarChart(
                    "Teacher ratings", "Teacher", "Average (1-5)",
                    reportService.getTeacherRatings());

            scoreChart.setPrefHeight(320);
            attendanceChart.setPrefHeight(320);
            ratingChart.setPrefHeight(320);

            chartsBox.getChildren().setAll(scoreChart, attendanceChart, ratingChart);
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }
}