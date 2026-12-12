package application;

import java.sql.SQLException;
import java.util.Hashtable;
import java.util.List;

import javafx.application.Platform;

public class LottoTask implements Runnable {

    // Callback so the worker can report back to the UI
    public interface Listener {
        void onSuccess(int runNumber, LottoResult result);
        void onFailure(String message);
    }

    private final int min;
    private final int max;
    private final int quantity;
    private final int runNumber;
    private final Hashtable<Integer, String> runResults;
    private final Listener listener;

    public LottoTask(int min, int max, int quantity, int runNumber,
                     Hashtable<Integer, String> runResults, Listener listener) {
        this.min = min;
        this.max = max;
        this.quantity = quantity;
        this.runNumber = runNumber;
        this.runResults = runResults;
        this.listener = listener;
    }

    @Override
    public void run() {
        // This method runs on the background thread, NOT the JavaFX Application Thread
        try {
            Thread.sleep(800); // short pause so the "generating..." status is visible

            // 1. Generate unique sorted numbers with SecureRandom
            List<Integer> numbers = LottoGenerator.generate(min, max, quantity);
            String formatted = LottoGenerator.format(numbers);
            LottoResult result = new LottoResult(min, max, quantity, formatted);

            // 2. Save to database with JDBC
            int runId = new LottoDAO().save(result);
            result.setRunId(runId);

            // 3. Only after a successful save: add to the Hashtable
            runResults.put(runNumber, formatted);

            // 4. Update the UI on the JavaFX Application Thread
            Platform.runLater(() -> listener.onSuccess(runNumber, result));

        } catch (SQLException e) {
            Platform.runLater(() -> listener.onFailure(
                    "Database error: " + e.getMessage() + " (run was NOT counted)"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Platform.runLater(() -> listener.onFailure("The draw was interrupted (run was NOT counted)."));
        } catch (Exception e) {
            Platform.runLater(() -> listener.onFailure(
                    "Unexpected error: " + e.getMessage() + " (run was NOT counted)"));
        }
    }
}