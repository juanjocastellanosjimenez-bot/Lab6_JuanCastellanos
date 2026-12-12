package application;

import java.util.Hashtable;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    private static final int MAX_RUNS = 5;
    private static final int LOWEST = 0;
    private static final int HIGHEST = 100;

    // Hashtable (not HashMap): key = run number, value = comma-separated result
    private final Hashtable<Integer, String> runResults = new Hashtable<>();

    private volatile boolean drawInProgress = false;

    private TextField txtMin;
    private TextField txtMax;
    private TextField txtQty;
    private Button btnGenerate;
    private Label lblLatest;
    private TextArea txtHistory;
    private Label lblStatus;

    @Override
    public void start(Stage primaryStage) {
        try {
            txtMin = new TextField();
            txtMin.setPromptText("0 - 100");
            txtMax = new TextField();
            txtMax.setPromptText("0 - 100");
            txtQty = new TextField();
            txtQty.setPromptText("e.g. 6");

            GridPane inputs = new GridPane();
            inputs.setHgap(10);
            inputs.setVgap(10);
            inputs.add(new Label("Minimum Number:"), 0, 0);
            inputs.add(txtMin, 1, 0);
            inputs.add(new Label("Maximum Number:"), 0, 1);
            inputs.add(txtMax, 1, 1);
            inputs.add(new Label("Quantity of Balls:"), 0, 2);
            inputs.add(txtQty, 1, 2);

            btnGenerate = new Button("Generate Lotto Numbers");
            btnGenerate.setOnAction(e -> handleGenerate());

            lblLatest = new Label("No draw yet");
            lblLatest.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
            lblLatest.setWrapText(true);

            txtHistory = new TextArea();
            txtHistory.setEditable(false);
            txtHistory.setPrefRowCount(6);

            lblStatus = new Label("Enter the values and click Generate Lotto Numbers.");
            lblStatus.setWrapText(true);

            VBox root = new VBox(12,
                    new Label("Lotto Number Generator"),
                    inputs,
                    btnGenerate,
                    new Label("Latest Result:"), lblLatest,
                    new Label("Run History:"), txtHistory,
                    new Label("Status Message:"), lblStatus);
            root.setPadding(new Insets(20));
            root.getChildren().get(0).setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            Scene scene = new Scene(root, 520, 600);
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
            primaryStage.setTitle("Lab6 - Lotto Number Generator");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Runs on the JavaFX Application Thread: only validation and starting the worker
    private void handleGenerate() {
        if (drawInProgress) {
            setStatus("A draw is already in progress. Please wait.", true);
            return;
        }

        // Five-run limit
        if (runResults.size() >= MAX_RUNS) {
            setStatus("Limit reached: only " + MAX_RUNS
                    + " runs are allowed per session. Restart the application to start a new session.", true);
            return;
        }

        Integer min = parseNumber(txtMin.getText(), "Minimum Number");
        if (min == null) return;
        Integer max = parseNumber(txtMax.getText(), "Maximum Number");
        if (max == null) return;
        Integer qty = parseNumber(txtQty.getText(), "Quantity of Balls");
        if (qty == null) return;

        if (min < LOWEST || min > HIGHEST || max < LOWEST || max > HIGHEST) {
            setStatus("Minimum and maximum must be between " + LOWEST + " and " + HIGHEST + ".", true);
            return;
        }
        if (min > max) {
            setStatus("Minimum number cannot be greater than the maximum number.", true);
            return;
        }
        if (qty <= 0) {
            setStatus("Quantity of balls must be a positive whole number.", true);
            return;
        }
        int available = max - min + 1;
        if (qty > available) {
            setStatus("Quantity (" + qty + ") is greater than the " + available
                    + " unique values available between " + min + " and " + max + ".", true);
            return;
        }

        int runNumber = runResults.size() + 1;
        drawInProgress = true;
        btnGenerate.setDisable(true);
        setStatus("Run " + runNumber + ": generating numbers and saving in a background thread...", false);

        LottoTask task = new LottoTask(min, max, qty, runNumber, runResults, new LottoTask.Listener() {
            @Override
            public void onSuccess(int number, LottoResult result) {
                lblLatest.setText(result.getGeneratedNumbers());
                refreshHistory();
                setStatus("Run " + number + " saved to lotto_db (run_id = " + result.getRunId()
                        + "). Runs used: " + runResults.size() + "/" + MAX_RUNS + ".", false);
                finishDraw();
            }

            @Override
            public void onFailure(String message) {
                setStatus(message, true);
                finishDraw();
            }
        });

        Thread worker = new Thread(task, "LottoWorker-" + runNumber);
        worker.setDaemon(true);
        worker.start();
    }

    private void finishDraw() {
        drawInProgress = false;
        btnGenerate.setDisable(false);
        if (runResults.size() >= MAX_RUNS) {
            lblStatus.setText(lblStatus.getText()
                    + "\nFive-run limit reached. No more draws in this session.");
        }
    }

    // Reads the Hashtable and shows every completed run
    private void refreshHistory() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= runResults.size(); i++) {
            sb.append("Run ").append(i).append(": ").append(runResults.get(i)).append("\n");
        }
        txtHistory.setText(sb.toString());
    }

    private Integer parseNumber(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            setStatus(fieldName + " cannot be blank.", true);
            return null;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            setStatus(fieldName + " must be a whole number.", true);
            return null;
        }
    }

    private void setStatus(String message, boolean error) {
        lblStatus.setText(message);
        lblStatus.setStyle(error ? "-fx-text-fill: #b00020;" : "-fx-text-fill: black;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}