package be.kdg.integration2.mvpglobal.view.endgamesummary;

import be.kdg.integration2.mvpglobal.model.statistics.GameStatisticsDatabase;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Map;

public class MoveDurationGraphView extends VBox {

    public MoveDurationGraphView(Stage stage) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Move Duration Per Player");
        xAxis.setLabel("Player");
        yAxis.setLabel("Duration (sec)");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Move Durations");

        // Fetch data from DB
        Map<String, Double> moveDurations = GameStatisticsDatabase.getMoveDurationData();
        for (Map.Entry<String, Double> entry : moveDurations.entrySet()) {
            XYChart.Data<String, Number> data = new XYChart.Data<>(entry.getKey(), entry.getValue());
            series.getData().add(data);
        }

        barChart.getData().add(series);

        this.getChildren().add(barChart);
        stage.setTitle("Move Duration Graph");
        stage.setScene(new Scene(this, 600, 400));
        stage.show();
    }
}
