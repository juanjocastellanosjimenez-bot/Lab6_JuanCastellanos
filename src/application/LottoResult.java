package application;

public class LottoResult {

    private int runId;
    private final int minimumNumber;
    private final int maximumNumber;
    private final int quantity;
    private final String generatedNumbers;

    public LottoResult(int minimumNumber, int maximumNumber, int quantity, String generatedNumbers) {
        this.minimumNumber = minimumNumber;
        this.maximumNumber = maximumNumber;
        this.quantity = quantity;
        this.generatedNumbers = generatedNumbers;
    }

    public int getRunId() { return runId; }
    public void setRunId(int runId) { this.runId = runId; }
    public int getMinimumNumber() { return minimumNumber; }
    public int getMaximumNumber() { return maximumNumber; }
    public int getQuantity() { return quantity; }
    public String getGeneratedNumbers() { return generatedNumbers; }
}