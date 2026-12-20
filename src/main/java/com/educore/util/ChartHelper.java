package com.educore.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

import java.util.Map;

public class ChartHelper {

    private ChartHelper() {
    }

    public static BarChart<String, Number> createBarChart(String title, String xLabel,
                                                          String yLabel,
                                                          Map<String, ? extends Number> data) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.getData().add(createSeries(title, data));
        return chart;
    }

    public static LineChart<String, Number> createLineChart(String title, String xLabel,
                                                            String yLabel,
                                                            Map<String, ? extends Number> data) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.getData().add(createSeries(title, data));
        return chart;
    }

    public static PieChart createPieChart(String title, Map<String, ? extends Number> data) {
        ObservableList<PieChart.Data> items = FXCollections.observableArrayList();
        for (Map.Entry<String, ? extends Number> entry : data.entrySet()) {
            items.add(new PieChart.Data(entry.getKey(), entry.getValue().doubleValue()));
        }

        PieChart chart = new PieChart(items);
        chart.setTitle(title);
        return chart;
    }

    private static XYChart.Series<String, Number> createSeries(String name,
                                                               Map<String, ? extends Number> data) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(name);
        for (Map.Entry<String, ? extends Number> entry : data.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        return series;
    }
}