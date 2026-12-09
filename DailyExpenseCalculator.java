
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.nio.file.*;
import java.io.IOException;
import java.time.LocalDate;

public class DailyExpenseCalculator extends Application {

    Path file = Paths.get("expenses.txt");
    DatePicker date = new DatePicker(LocalDate.now());
    TextField desc = new TextField();
    TextField amount = new TextField();
    TextArea history = new TextArea();
    Label totalLabel = new Label();
    double total = 0;

    public void start(Stage stage) {
        desc.setPromptText("Expense description");
        amount.setPromptText("Amount (₹)");
        history.setEditable(false);

        loadExpenses();

        Button add = new Button("Add Expense");
        add.setOnAction(e -> addExpense());

        HBox input = new HBox(10, date, desc, amount, add);
        VBox root = new VBox(12,
            new Label("DAILY EXPENSE CALCULATOR"),
            input,
            new Label("Expense History"),
            history,
            totalLabel
        );

        root.setPadding(new Insets(15));
        totalLabel.setText("Total Expenses: ₹" + total);

        stage.setTitle("Daily Expense Calculator");
        stage.setScene(new Scene(root, 700, 450));
        stage.show();
    }

    void addExpense() {
        try {
            double value = Double.parseDouble(amount.getText());

            if (value <= 0 || !Double.isFinite(value))
                throw new NumberFormatException();

            String description = desc.getText().trim();
            if (description.isEmpty())
                description = "General";

            String record = date.getValue() + "|" +
                    description.replace("|", "/") + "|" + value;

            Files.writeString(file, record + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);

            history.appendText(date.getValue() + "   " +
                description + "   ₹" + value + "\n");

            total += value;
            totalLabel.setText(String.format("Total Expenses: ₹%.2f", total));

            desc.clear();
            amount.clear();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR,
                "Enter a valid positive amount!").showAndWait();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                "Unable to save expense!").showAndWait();
        }
    }

    void loadExpenses() {
        try {
            if (Files.exists(file)) {
                for (String line : Files.readAllLines(file)) {
                    String[] p = line.split("\\|", 3);
                    if (p.length == 3) {
                        try {
                            double value = Double.parseDouble(p[2]);
                            history.appendText(p[0] + "   " +
                                p[1] + "   ₹" + value + "\n");
                            total += value;
                        } catch (NumberFormatException e) {
                            // Skip invalid records
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("File reading error!");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
