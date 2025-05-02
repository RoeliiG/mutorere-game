    package be.kdg.integration2.mvpglobal.view.graphScreen;

    import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
    import be.kdg.integration2.mvpglobal.view.UISettings;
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

    import java.util.Map;

    public class GraphView extends BorderPane {
        private UISettings uiSettings;
        private static final String CHART_TITLE = "Move Duration Analysis";
        private static final String Y_AXIS_LABEL = "Average Duration (seconds)";
        private static final int CHART_WIDTH = 800;
        private static final int CHART_HEIGHT = 500;

        private Button backToMenu;

        public GraphView() {
            initializeChart();
        }

        private void initializeChart() {
            try {
                this.backToMenu = new Button("Back To Menu");

                // Create chart with invisible category axis
                CategoryAxis xAxis = new CategoryAxis();
                xAxis.setTickLabelsVisible(false);
                xAxis.setOpacity(0);

                NumberAxis yAxis = new NumberAxis();
                yAxis.setLabel(Y_AXIS_LABEL);
                yAxis.setTickLabelFill(Color.BLACK);

                BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
                barChart.setTitle(CHART_TITLE);
                barChart.setLegendVisible(false);
                barChart.setPrefSize(CHART_WIDTH, CHART_HEIGHT);
                barChart.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");

                Map<String, Double> moveDurations = GameStatisticsDatabase.getMoveDurationData();

                if (moveDurations.isEmpty()) {
                    this.setCenter(new Label("No move duration data available"));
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
                    playerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3e2723;");
                    labelContainer.getChildren().add(playerLabel);

                    data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                        if (newNode != null) {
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
                this.setBottom(buttonBox);

            } catch (Exception e) {
                this.setCenter(new Label("Error loading move duration data"));
                e.printStackTrace();
            }
        }

        public Button getBackToMenu() {
            return backToMenu;
        }
    }
