package be.kdg.integration2.mvpglobal.view.endgamesummary;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.Map;

public class MoveDurationGraphView extends VBox {
    private static final String CHART_TITLE = "Move Duration Analysis";
    private static final String Y_AXIS_LABEL = "Average Duration (seconds)";
    private static final int CHART_WIDTH = 800;
    private static final int CHART_HEIGHT = 500;

    public MoveDurationGraphView() {
        initializeChart();
    }

    private void initializeChart() {
        try {
            // Create chart with invisible category axis
            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setTickLabelsVisible(false);
            xAxis.setOpacity(0);

            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel(Y_AXIS_LABEL);
            yAxis.setTickLabelFill(Color.BLACK); // Set numbers to black

            BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
            barChart.setTitle(CHART_TITLE);
            barChart.setLegendVisible(false);
            barChart.setPrefSize(CHART_WIDTH, CHART_HEIGHT);
            barChart.setStyle("-fx-font-size: 14px; -fx-text-fill: black;"); // Set default text color

            // Get data from database
            Map<String, Double> moveDurations = GameStatisticsDatabase.getMoveDurationData();

            if (moveDurations.isEmpty()) {
                this.getChildren().add(new Label("No move duration data available"));
                return;
            }

            XYChart.Series<String, Number> series = new XYChart.Series<>();

            // Create container for custom labels
            HBox labelContainer = new HBox();
            labelContainer.setStyle("-fx-alignment: center; -fx-spacing: 20;");

            // Add data and create custom labels
            moveDurations.forEach((player, duration) -> {
                XYChart.Data<String, Number> data = new XYChart.Data<>(player, duration);
                series.getData().add(data);

                // Create custom label for this player
                Label playerLabel = new Label(player);
                playerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3e2723;");
                labelContainer.getChildren().add(playerLabel);

                // Style the bar and data label
                data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                    if (newNode != null) {
                        double hue = 120 - (duration * 2);
                        newNode.setStyle(String.format(
                                "-fx-bar-fill: hsl(%.0f, 80%%, 60%%);",
                                Math.max(0, Math.min(120, hue))
                        ));

                        // Find and style the data label
                        newNode.lookup(".chart-bar-label").setStyle(
                                "-fx-text-fill: black; " +  // Make numbers black
                                        "-fx-font-weight: bold; " +
                                        "-fx-font-size: 12px;"
                        );
                    }
                });
            });

            barChart.getData().add(series);
            this.getChildren().addAll(barChart, labelContainer);

            // Style the chart numbers globally
            barChart.lookupAll(".chart-vertical-grid-lines").forEach(node ->
                    node.setStyle("-fx-stroke: lightgray;"));
            barChart.lookupAll(".chart-horizontal-grid-lines").forEach(node ->
                    node.setStyle("-fx-stroke: lightgray;"));
            barChart.lookupAll(".axis-label").forEach(node ->
                    node.setStyle("-fx-text-fill: black;"));
            barChart.lookupAll(".axis-tick-mark").forEach(node ->
                    node.setStyle("-fx-stroke: black;"));

        } catch (Exception e) {
            this.getChildren().add(new Label("Error loading move duration data"));
            e.printStackTrace();
        }
    }
}