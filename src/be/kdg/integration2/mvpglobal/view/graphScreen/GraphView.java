package be.kdg.integration2.mvpglobal.view.graphScreen;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import be.kdg.integration2.mvpglobal.view.TransitionUtil.FadeInTransition;
import javafx.animation.*;
import javafx.application.Platform;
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
import javafx.util.Duration;

import java.util.Map;

public class GraphView extends BorderPane {
    private static final String CHART_TITLE = "Move Duration Analysis";
    private static final String Y_AXIS_LABEL = "Average Duration (seconds)";
    private static final int CHART_WIDTH = 800;
    private static final int CHART_HEIGHT = 500;

    private Button backToMenu;
    private BarChart<String, Number> barChart;
    private HBox labelContainer;

    public GraphView() {
        initializeNodes();
        layoutNodes();
        setupAnimations();
    }

    private void initializeNodes() {
        this.backToMenu = new Button("Back To Menu");
        backToMenu.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setTickLabelsVisible(false);
        xAxis.setOpacity(0);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(Y_AXIS_LABEL);
        yAxis.setTickLabelFill(Color.BLACK);

        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle(CHART_TITLE);
        barChart.setLegendVisible(false);
        barChart.setPrefSize(CHART_WIDTH, CHART_HEIGHT);
        barChart.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");
        barChart.setOpacity(0);

        labelContainer = new HBox();
        labelContainer.setAlignment(Pos.CENTER);
        labelContainer.setSpacing(20);
        labelContainer.setOpacity(0);
    }

    private void layoutNodes() {
        try {
            Map<String, Double> moveDurations = GameStatisticsDatabase.getMoveDurationData();

            if (moveDurations.isEmpty()) {
                Label noDataLabel = new Label("No move duration data available");
                noDataLabel.setOpacity(0); // Start invisible
                this.setCenter(noDataLabel);
                FadeInTransition.fadeIn(noDataLabel, 500);
                return;
            }

            XYChart.Series<String, Number> series = new XYChart.Series<>();

            moveDurations.forEach((player, duration) -> {
                XYChart.Data<String, Number> data = new XYChart.Data<>(player, duration);
                series.getData().add(data);

                Label playerLabel = new Label(player);
                playerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3e2723;");
                labelContainer.getChildren().add(playerLabel);

                data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                    if (newNode != null) {
                        // Animate bar appearance
                        ScaleTransition st = new ScaleTransition(Duration.millis(500), newNode);
                        st.setFromY(0);
                        st.setToY(1);
                        st.play();

                        double hue = 120 - (duration * 2);
                        newNode.setStyle(String.format(
                                "-fx-bar-fill: hsl(%.0f, 80%%, 60%%);",
                                Math.max(0, Math.min(120, hue))
                        ));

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

            VBox chartBox = new VBox(10, barChart, labelContainer);
            chartBox.setAlignment(Pos.CENTER);
            chartBox.setPadding(new Insets(20));
            this.setCenter(chartBox);

            HBox buttonBox = new HBox(backToMenu);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.setPadding(new Insets(20));
            buttonBox.setOpacity(1); // Start invisible
            this.setBottom(buttonBox);

        } catch (Exception e) {
            Label errorLabel = new Label("Error loading move duration data");
            errorLabel.setOpacity(0);
            this.setCenter(errorLabel);
            FadeInTransition.fadeIn(errorLabel, 500);
            e.printStackTrace();
        }
    }

    private void setupAnimations() {
        Platform.runLater(() -> {

            FadeTransition rootFade = new FadeTransition(Duration.millis(800), this);
            rootFade.setFromValue(0);
            rootFade.setToValue(1);
            rootFade.play();

            if (barChart != null && barChart.getOpacity() == 0) {
                FadeTransition chartFade = new FadeTransition(Duration.millis(600), barChart);
                chartFade.setFromValue(0);
                chartFade.setToValue(1);
                chartFade.setDelay(Duration.millis(200));
                chartFade.play();

                FadeTransition labelsFade = new FadeTransition(Duration.millis(400), labelContainer);
                labelsFade.setFromValue(0);
                labelsFade.setToValue(1);
                labelsFade.setDelay(Duration.millis(600));
                labelsFade.play();

                backToMenu.setOnMouseEntered(e -> {
                    ScaleTransition st = new ScaleTransition(Duration.millis(200), backToMenu);
                    st.setToX(1.05);
                    st.setToY(1.05);
                    st.play();
                });

                backToMenu.setOnMouseExited(e -> {
                    ScaleTransition st = new ScaleTransition(Duration.millis(200), backToMenu);
                    st.setToX(1);
                    st.setToY(1);
                    st.play();
                });
            }
        });
    }

    public Button getBackToMenu() {
        return backToMenu;
    }
}