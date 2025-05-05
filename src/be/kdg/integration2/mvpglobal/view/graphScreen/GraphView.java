package be.kdg.integration2.mvpglobal.view.graphScreen;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.UISettings;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.util.Duration;

import java.util.Map;

public class GraphView extends BorderPane {
    private UISettings uiSettings;
    private static final String CHART_TITLE = "Move Duration Analysis";
    private static final String Y_AXIS_LABEL = "Average Duration (seconds)";
    private static final int CHART_WIDTH = 800;
    private static final int CHART_HEIGHT = 500;

    private Button backToMenu;
    private BarChart<String, Number> barChart;

    public GraphView() {
        initializeChart();
    }

    private void initializeChart() {
        try {
            this.backToMenu = new Button("Back To Menu");
            styleButton(backToMenu);

            // Create chart with invisible category axis
            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setTickLabelsVisible(false);
            xAxis.setOpacity(0);

            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel(Y_AXIS_LABEL);
            yAxis.setTickLabelFill(Color.BLACK);
            yAxis.setAnimated(true);

            barChart = new BarChart<>(xAxis, yAxis);
            barChart.setTitle(CHART_TITLE);
            barChart.setLegendVisible(false);
            barChart.setPrefSize(CHART_WIDTH, CHART_HEIGHT);
            barChart.setAnimated(true);

            // Add chart styling
            barChart.setStyle("-fx-font-size: 14px; -fx-text-fill: black; " +
                    "-fx-background-color: #f5f5f5; -fx-border-color: #ddd; -fx-border-radius: 5;");

            // Add drop shadow effect to chart
            DropShadow dropShadow = new DropShadow();
            dropShadow.setRadius(10.0);
            dropShadow.setOffsetX(3.0);
            dropShadow.setOffsetY(3.0);
            dropShadow.setColor(Color.color(0.4, 0.4, 0.4, 0.5));
            barChart.setEffect(dropShadow);

            Map<String, Double> moveDurations = GameStatisticsDatabase.getMoveDurationData();

            if (moveDurations.isEmpty()) {
                Label noDataLabel = new Label("No move duration data available");
                noDataLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #555;");
                this.setCenter(noDataLabel);
                return;
            }

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            HBox labelContainer = new HBox();
            labelContainer.setAlignment(Pos.CENTER);
            labelContainer.setSpacing(20);

            moveDurations.forEach((player, duration) -> {
                XYChart.Data<String, Number> data = new XYChart.Data<>(player, duration);
                series.getData().add(data);

                Label playerLabel = new Label(player);
                playerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3e2723; -fx-font-size: 14px;");

                // Add hover effect to labels
                playerLabel.setOnMouseEntered(e -> {
                    playerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #d32f2f; -fx-font-size: 14px;");
                    playerLabel.setEffect(new Glow(0.8));
                });
                playerLabel.setOnMouseExited(e -> {
                    playerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3e2723; -fx-font-size: 14px;");
                    playerLabel.setEffect(null);
                });

                labelContainer.getChildren().add(playerLabel);

                data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                    if (newNode != null) {
                        // Create gradient color based on duration
                        double hue = 120 - (duration * 2);
                        Color baseColor = Color.hsb(Math.max(0, Math.min(120, hue)), 0.8, 0.8);

                        LinearGradient gradient = new LinearGradient(
                                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                                new Stop(0, baseColor.brighter()),
                                new Stop(1, baseColor.darker())
                        );

                        newNode.setStyle(String.format(
                                "-fx-bar-fill: linear-gradient(to bottom, derive(hsl(%.0f, 80%%, 60%%), 20%%), derive(hsl(%.0f, 80%%, 60%%), -20%%);",
                                Math.max(0, Math.min(120, hue)), Math.max(0, Math.min(120, hue))
                        ));

                        // Add animation to bars
                        ScaleTransition st = new ScaleTransition(Duration.millis(300), newNode);
                        st.setFromX(1);
                        st.setToX(1);
                        st.setFromY(0);
                        st.setToY(1);
                        st.play();

                        // Add hover effect
                        newNode.setOnMouseEntered(e -> {
                            ScaleTransition hoverSt = new ScaleTransition(Duration.millis(100), newNode);
                            hoverSt.setToX(1.05);
                            hoverSt.setToY(1.05);
                            hoverSt.play();

                            newNode.setEffect(new Glow(0.5));
                        });

                        newNode.setOnMouseExited(e -> {
                            ScaleTransition hoverSt = new ScaleTransition(Duration.millis(100), newNode);
                            hoverSt.setToX(1);
                            hoverSt.setToY(1);
                            hoverSt.play();

                            newNode.setEffect(null);
                        });

                        var labelNode = newNode.lookup(".chart-bar-label");
                        if (labelNode != null) {
                            labelNode.setStyle(
                                    "-fx-text-fill: black; " +
                                            "-fx-font-weight: bold; " +
                                            "-fx-font-size: 12px;"
                            );
                        }
                    }
                });
            });

            barChart.getData().add(series);

            // Add chart title animation
            animateChartTitle();

            VBox chartBox = new VBox(10, barChart, labelContainer);
            chartBox.setAlignment(Pos.CENTER);
            chartBox.setPadding(new Insets(20));
            this.setCenter(chartBox);

            HBox buttonBox = new HBox(backToMenu);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.setPadding(new Insets(20));
            this.setBottom(buttonBox);

        } catch (Exception e) {
            Label errorLabel = new Label("Error loading move duration data");
            errorLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #d32f2f;");
            this.setCenter(errorLabel);
            e.printStackTrace();
        }
    }

    private void animateChartTitle() {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(barChart.titleProperty(), CHART_TITLE)),
                new KeyFrame(Duration.seconds(1), new KeyValue(barChart.titleProperty(), CHART_TITLE + " ")),
                new KeyFrame(Duration.seconds(2), new KeyValue(barChart.titleProperty(), CHART_TITLE))
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void styleButton(Button button) {
        button.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-background-color: linear-gradient(to bottom, #4a6491, #3a5678); " +
                "-fx-text-fill: white; -fx-padding: 8 16; -fx-background-radius: 5;");

        DropShadow buttonShadow = new DropShadow();
        buttonShadow.setRadius(3.0);
        buttonShadow.setOffsetX(2.0);
        buttonShadow.setOffsetY(2.0);
        buttonShadow.setColor(Color.color(0.4, 0.4, 0.4, 0.5));
        button.setEffect(buttonShadow);

        button.setOnMouseEntered(e -> {
            button.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; " +
                    "-fx-background-color: linear-gradient(to bottom, #5a74a1, #4a5678); " +
                    "-fx-text-fill: white; -fx-padding: 8 16; -fx-background-radius: 5;");
            button.setEffect(new Glow(0.3));
        });

        button.setOnMouseExited(e -> {
            button.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; " +
                    "-fx-background-color: linear-gradient(to bottom, #4a6491, #3a5678); " +
                    "-fx-text-fill: white; -fx-padding: 8 16; -fx-background-radius: 5;");
            button.setEffect(buttonShadow);
        });
    }

    public Button getBackToMenu() {
        return backToMenu;
    }
}