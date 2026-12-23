package ui;

import bank.*;
import bank.exceptions.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller für die Ansicht eines ausgewählten Kontos.
 * Verwaltet den Kontostand und die Transaktionen.
 */
public class AccountViewController extends BaseController {
    // Label zur Anzeige des ausgewählten Kontonamens
    @FXML
    private Label accountNameLabel;


    // Label zur Anzeige des ausgewählten Kontostand
    @FXML
    private Label balanceLabel;

    @FXML
    private TableView<Transaction> transactionListView;
    @FXML private TableColumn<Transaction, String> dateColumn, descriptionColumn, typeColumn, amountColumn;

    // ComboBox zur Auswahl der Sortier- und Filteroptionen.
    @FXML
    private ComboBox<String> filterComboBox;

    private String account;

    private final ObservableList<Transaction> transactions =
            FXCollections.observableArrayList();

    /**
     * Initialisiert die Transaktionsliste und die Filter.
     */
    @FXML
    private void initialize() {

        // Verbindet die ListView mit der ObservableList.
        transactionListView.setItems(transactions);
        dateColumn.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(c.getValue().getDate()));
        descriptionColumn.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(c.getValue().getDescription()));
        typeColumn.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(c.getValue().getClass().getSimpleName()));
        amountColumn.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyStringWrapper(String.format(java.util.Locale.GERMANY, "%+.2f €", c.getValue().calculate())));
        amountColumn.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty); setText(empty ? null : value);
                setStyle(empty || value == null ? "" : value.startsWith("-") ? "-fx-text-fill: #b91c1c;" : "-fx-text-fill: #427600;");
            }
        });

        filterComboBox.getItems().addAll(
                "All transactions",
                "Amount ascending",
                "Amount descending",
                "Income",
                "Expenses"
        );

        filterComboBox.setValue("All transactions");
    }

    /**
     * Setzt das ausgewählte Konto.
     *
     * @param account Name des Kontos
     */
    public void setAccount(String account) {

        this.account = account;

        accountNameLabel.setText("Account / " + account);

        refreshTransactions();
    }

    /**
     * Aktualisiert die Transaktionsliste und den Kontostand.
     */
    @FXML
    private void refreshTransactions() {

        if (account == null || application == null) {
            return;
        }

        // Liest die aktuell ausgewählte Filteroption aus.
        String filter = filterComboBox.getValue();

        List<Transaction> result;

        switch (filter) {

            case "Amount ascending":
                result = getBank().getTransactionsSorted(account, true);
                break;

            case "Amount descending":
                result = getBank().getTransactionsSorted(account, false);
                break;

            case "Income":
                result = getBank().getTransactionsByType(account, true);
                break;

            case "Expenses":
                result = getBank().getTransactionsByType(account, false);
                break;

            default:
                result = getBank().getTransactions(account);
        }

        // Aktualisiert die ObservableList mit den gefilterten Transaktionen.
        transactions.setAll(result);

        double balance = getBank().getAccountBalance(account);

        // Zeigt den aktuellen Kontostand mit zwei Nachkommastellen an.
        balanceLabel.setText(String.format(java.util.Locale.GERMANY, "%,.2f €", balance));
    }

    /**
     * Wechselt zurück zur Hauptansicht.
     */
    @FXML
    private void goBack() {

        try {

            application.showMainView();

        } catch (IOException e) {

            showError(e.getMessage());
        }
    }

    /**
     * Löscht die ausgewählte Transaktion nach einer Bestätigung.
     */
    @FXML
    private void deleteTransaction() {

        // Ermittelt die ausgewählte Transaktion.
        Transaction transaction = transactionListView
                .getSelectionModel()
                .getSelectedItem();

        if (transaction == null) {

            showError("Bitte wählen Sie eine Transaktion aus.");
            return;
        }

        boolean confirmed = showConfirmation(
                "Möchten Sie diese Transaktion wirklich löschen?"
        );

        if (confirmed) {

            try {

                getBank().removeTransaction(account, transaction);

                refreshTransactions();

            } catch (AccountDoesNotExistException |
                     TransactionDoesNotExistException |
                     IOException e) {

                showError(e.getMessage());
            }
        }
    }

    /**
     * Öffnet einen Dialog zur Erstellung einer Transaktion.
     */
    @FXML
    void createTransaction() { createTransactionForMode("Payment"); }

    void createTransactionForMode(String mode) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("New transaction");
        dialog.setHeaderText("Enter transaction details");

        ButtonType createButton = new ButtonType(
                "Create", ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelButton = new ButtonType(
                "Cancel", ButtonBar.ButtonData.CANCEL_CLOSE
        );

        //ajouter les boutons au dialogue
        dialog.getDialogPane().getButtonTypes().addAll(
                createButton,
                cancelButton
        );

        //// Erstellt eine ComboBox zur Auswahl zwischen Payment und Transfer.
        ComboBox<String> typeComboBox = new ComboBox<>();

        typeComboBox.getItems().addAll("Payment", "Transfer");

        typeComboBox.setValue("Payment");
//Ein DatePicker ist ein JavaFX-Steuerelement zur Auswahl eines Datums.
        DatePicker datePicker = new DatePicker(LocalDate.now());

        TextField amountField = new TextField();

        TextField descriptionField = new TextField();

        TextField senderField = new TextField();

        TextField recipientField = new TextField();
// Deaktiviert die Felder für Sender und Empfänger bei Payment.
        senderField.setDisable(true);
        recipientField.setDisable(true);

        /*
         * Aktiviert die Felder für Sender und Empfänger,
         * wenn Transfer ausgewählt wird.
         */
        typeComboBox.setOnAction(event -> {

            boolean transfer =
                    "Transfer".equals(typeComboBox.getValue());
// Aktiviert die Felder für Sender und Empfänger,
// wenn der Benutzer Transfer auswählt.
            senderField.setDisable(!transfer);
            recipientField.setDisable(!transfer);
        });

        if ("Transfer".equals(mode)) { typeComboBox.setValue("Transfer"); senderField.setDisable(false); recipientField.setDisable(false); senderField.setText(account); }
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().add("Automatic"); categoryBox.getItems().addAll(Categories.OPTIONS); categoryBox.setValue("Automatic");
        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Type:"), 0, 0);
        grid.add(typeComboBox, 1, 0);

        grid.add(new Label("Date:"), 0, 1);
        grid.add(datePicker, 1, 1);

        grid.add(new Label("Amount:"), 0, 2);
        grid.add(amountField, 1, 2);

        grid.add(new Label("Description:"), 0, 3);
        grid.add(descriptionField, 1, 3);

        grid.add(new Label("Sender:"), 0, 4);
        grid.add(senderField, 1, 4);

        grid.add(new Label("Recipient:"), 0, 5);
        grid.add(recipientField, 1, 5);

        grid.add(new Label("Category:"),0,6); grid.add(categoryBox,1,6);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/ui/styles/dashboard.css").toExternalForm());

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isEmpty() || result.get() != createButton) {
            return;
        }

        try {

            if (datePicker.getValue() == null) {

                showError("Bitte geben Sie ein Datum ein.");
                return;
            }

            String date = datePicker.getValue().format(
                    DateTimeFormatter.ofPattern("dd.MM.yyyy")
            );

            double amount = Double.parseDouble(
                    amountField.getText().trim().replace(',', '.')
            );

            if (!Double.isFinite(amount)) {

                showError("Bitte geben Sie einen gültigen Betrag ein.");
                return;
            }

            String description = descriptionField.getText().trim();

            if (description.isEmpty()) {

                showError("Die Beschreibung darf nicht leer sein.");
                return;
            }

            Transaction transaction;

            if ("Payment".equals(typeComboBox.getValue())) {

                transaction = new Payment(
                        date,
                        amount,
                        description
                );

            } else {

                String sender = senderField.getText().trim();

                String recipient = recipientField.getText().trim();

                if (sender.isEmpty() || recipient.isEmpty()) {

                    showError("Sender und Empfänger müssen angegeben werden.");
                    return;
                }

                if (amount <= 0) {

                    showError("Der Überweisungsbetrag muss größer als 0 sein.");
                    return;
                }

                if (sender.equals(recipient)) {

                    showError("Sender und Empfänger dürfen nicht gleich sein.");
                    return;
                }

                /*
                 * Bestimmt automatisch die Richtung
                 * der Überweisung.
                 */
                if (account.equals(sender)) {

                    transaction = new OutgoingTransfer(
                            date,
                            amount,
                            description,
                            sender,
                            recipient
                    );

                } else if (account.equals(recipient)) {

                    transaction = new IncomingTransfer(
                            date,
                            amount,
                            description,
                            sender,
                            recipient
                    );

                } else {

                    showError(
                            "Das aktuelle Konto muss Sender oder Empfänger sein."
                    );

                    return;
                }
            }

            if ("Deposit".equals(mode) && (!(transaction instanceof Payment) || amount <= 0)) { showError("Enter a positive deposit."); return; }
            transaction.setCategory("Automatic".equals(categoryBox.getValue()) ? Categories.suggest(description,amount,transaction instanceof Transfer) : categoryBox.getValue());
            getBank().addTransaction(account, transaction);

            refreshTransactions();

        } catch (NumberFormatException e) {

            showError("Bitte geben Sie einen gültigen Betrag ein.");

        } catch (AccountDoesNotExistException |
                 TransactionAlreadyExistException |
                 TransactionAttributeException |
                 IOException e) {

            showError(e.getMessage());
        }
    }
}