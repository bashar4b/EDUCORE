package com.educore.controller;

import com.educore.service.ReportService;
import com.educore.util.AlertHelper;
import com.educore.util.ChartHelper;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.VBox;

public class ChartsController {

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
            BarChart<String, Number> scoreChart = ChartHelper.createBarChart(
                    "Average score by subject (%)", "Subject", "Average %",
                    reportService.getAverageScoreBySubject());
            PieChart attendanceChart = ChartHelper.createPieChart(
                    "Attendance", reportService.getAttendanceSummary());

            scoreChart.setPrefHeight(320);
            attendanceChart.setPrefHeight(320);
            chartsBox.getChildren().setAll(scoreChart, attendanceChart);
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }
}