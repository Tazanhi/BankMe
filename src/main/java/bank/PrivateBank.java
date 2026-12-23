package bank;

import bank.exceptions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Comparator;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.lang.reflect.Type;
import com.google.gson.reflect.TypeToken;
import java.nio.file.DirectoryStream;
/**
 * Die Klasse PrivateBank verwaltet Bankkonten und deren Transaktionen.
 *
 * Jedes Konto wird durch einen Namen identifiziert und besitzt
 * eine Liste von Transaktionen.
 *
 * Die Klasse implementiert das Interface Bank und ermöglicht
 * das Erstellen von Konten, das Hinzufügen und Entfernen
 * von Transaktionen sowie die Berechnung von Kontoständen.
 *
 * @see Bank
 * @see Transaction
 * @see Payment
 * @see Transfer
 */
public class PrivateBank implements Bank {

    /**
     * Name der Bank.
     */
    private String name;

    /**
     * Zinssatz für eingehende Zahlungen.
     */
    private double incomingInterest;

    /**
     * Zinssatz für ausgehende Zahlungen.
     */
    private double outgoingInterest;

    /**
     * Speichert die Konten und die zugehörigen Transaktionen.
     *
     * Der Schlüssel ist der Kontoname.
     * Der Wert ist eine Liste von Transaktionen.
     */
    private Map<String, List<Transaction>> accountsToTransactions
            = new HashMap<>();


    /**
     * Pfad des Verzeichnisses, in dem die Konten
     * und ihre Transaktionen gespeichert werden.
     */
    private String directoryName;


    /**
     * Gson-Objekt zur Serialisierung und Deserialisierung
     * von Transaktionen unter Berücksichtigung ihres konkreten Typs.
     */
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Transaction.class, new TransactionSerializer())
            .setPrettyPrinting()
            .create();

    /**
     * Erzeugt eine PrivateBank mit den angegebenen Zinssätzen.
     *
     * Das Speicherverzeichnis wird erstellt, falls es nicht
     * existiert. Anschließend werden die gespeicherten Konten
     * und ihre Transaktionen eingelesen.
     *
     * @param name Name der Bank
     * @param incomingInterest Zinssatz für Einzahlungen
     * @param outgoingInterest Zinssatz für Auszahlungen
     * @param directoryName Pfad des Speicherverzeichnisses
     * @throws IOException wenn das Verzeichnis nicht erstellt
     *         oder die Dateien nicht gelesen werden können
     */
    public PrivateBank(String name, double incomingInterest,
                       double outgoingInterest, String directoryName)
            throws IOException {

        this.name = name;
        this.incomingInterest = incomingInterest;
        this.outgoingInterest = outgoingInterest;
        this.directoryName = directoryName;

        Path directory = Path.of(directoryName);

        Files.createDirectories(directory);

        readAccounts();
    }

    /**
     * Erstellt eine Kopie einer bestehenden Bank.
     *
     * Der Name, die Zinssätze und das Speicherverzeichnis
     * werden übernommen.
     *
     * @param other Bank, deren Attribute kopiert werden
     * @throws IOException wenn das Verzeichnis nicht erstellt werden kann
     */
    public PrivateBank(PrivateBank other) throws IOException {

        this(other.name,
                other.incomingInterest,
                other.outgoingInterest,
                other.directoryName);
    }


    /**
     * Erstellt eine Bank mit einem Standardspeicherverzeichnis.
     *
     * @param name Name der Bank
     * @param incomingInterest Zinssatz für Einzahlungen
     * @param outgoingInterest Zinssatz für Auszahlungen
     * @throws IOException wenn das Verzeichnis nicht erstellt werden kann
     */
    public PrivateBank(String name, double incomingInterest,
                       double outgoingInterest) throws IOException {

        this(name, incomingInterest, outgoingInterest, "BankData/" + name);
    }


    /**
     * Gibt den Pfad des Speicherverzeichnisses zurück.
     *
     * @return Pfad des Speicherverzeichnisses
     */
    public String getDirectoryName() {
        return directoryName;
    }


    /**
     * Gibt den Namen der Bank zurück.
     *
     * @return Name der Bank
     */
    public String getName() {
        return name;
    }


    /**
     * Setzt den Namen der Bank.
     *
     * @param name neuer Name der Bank
     */
    public void setName(String name) {
        this.name = name;
    }


    /**
     * Gibt den Zinssatz für eingehende Zahlungen zurück.
     *
     * @return Zinssatz für eingehende Zahlungen
     */
    public double getIncomingInterest() {
        return incomingInterest;
    }


    /**
     * Setzt den Zinssatz für eingehende Zahlungen.
     *
     * @param incomingInterest neuer Zinssatz
     */
    public void setIncomingInterest(double incomingInterest) {
        this.incomingInterest = incomingInterest;
    }


    /**
     * Gibt den Zinssatz für ausgehende Zahlungen zurück.
     *
     * @return Zinssatz für ausgehende Zahlungen
     */
    public double getOutgoingInterest() {
        return outgoingInterest;
    }


    /**
     * Setzt den Zinssatz für ausgehende Zahlungen.
     *
     * @param outgoingInterest neuer Zinssatz
     */
    public void setOutgoingInterest(double outgoingInterest) {
        this.outgoingInterest = outgoingInterest;
    }

    /**
     * Gibt eine textuelle Darstellung der Bank zurück.
     *
     * Die Darstellung enthält den Namen, die Zinssätze,
     * das Speicherverzeichnis sowie die Konten und Transaktionen.
     *
     * @return Zeichenkette mit den Attributen der Bank
     */
    @Override
    public String toString() {
        return "PrivateBank{" +
                "name='" + name + '\'' +
                ", incomingInterest=" + incomingInterest +
                ", outgoingInterest=" + outgoingInterest +
                ", directoryName='" + directoryName + '\'' +
                ", accountsToTransactions=" + accountsToTransactions +
                '}';
    }
    /**
     * Vergleicht diese Bank mit einem anderen Objekt.
     *
     * Zwei Banken sind gleich, wenn ihre Namen, Zinssätze,
     * Speicherverzeichnisse, Konten und Transaktionen
     * übereinstimmen.
     *
     * @param obj Objekt, mit dem diese Bank verglichen wird
     * @return true, wenn beide Banken gleich sind,
     *         andernfalls false
     */
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof PrivateBank)) {
            return false;
        }

        PrivateBank other = (PrivateBank) obj;

        return Objects.equals(this.name, other.name)
                && Double.compare(this.incomingInterest,
                other.incomingInterest) == 0
                && Double.compare(this.outgoingInterest,
                other.outgoingInterest) == 0
                && Objects.equals(this.directoryName,
                other.directoryName)
                && Objects.equals(this.accountsToTransactions,
                other.accountsToTransactions);
    }

    /**
     * Berechnet den Hashcode dieser Bank.
     *
     * Der Hashcode wird aus dem Namen, den Zinssätzen,
     * dem Speicherverzeichnis sowie den Konten und
     * Transaktionen gebildet.
     *
     * @return Hashcode der Bank
     */
    @Override
    public int hashCode() {
        return Objects.hash(
                name,
                incomingInterest,
                outgoingInterest,
                directoryName,
                accountsToTransactions
        );
    }

    /**
     * Erstellt ein neues Konto mit einer leeren
     * Transaktionsliste und speichert es in einer JSON-Datei.
     *
     * @param account Name des neuen Kontos
     * @throws AccountAlreadyExistsException
     *         wenn das Konto bereits existiert
     * @throws IOException
     *         wenn das Konto nicht gespeichert werden kann
     */
    @Override
    public void createAccount(String account)
            throws AccountAlreadyExistsException, IOException {

        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException(
                    "Das Konto existiert bereits!"
            );
        }

        accountsToTransactions.put(account, new ArrayList<>());

        try {
            writeAccount(account);
        } catch (IOException e) {
            accountsToTransactions.remove(account);
            throw e;
        }
    }


    /**
     * Erstellt ein neues Konto mit einer Liste von Transaktionen
     * und speichert die Kontodaten in einer JSON-Datei.
     *
     * Tritt beim Hinzufügen einer Transaktion ein Fehler auf,
     * wird das neu erstellte Konto aus der Map entfernt
     * und die zugehörige JSON-Datei gelöscht.
     *
     * @param account Name des neuen Kontos
     * @param transactions Liste der hinzuzufügenden Transaktionen
     * @throws AccountAlreadyExistsException
     *         wenn das Konto bereits existiert
     * @throws TransactionAlreadyExistException
     *         wenn eine Transaktion bereits vorhanden ist
     * @throws TransactionAttributeException
     *         wenn eine Transaktion ungültige Attribute besitzt
     * @throws IOException
     *         wenn die Kontodaten nicht gespeichert werden können
     * @throws IllegalStateException
     *         wenn das gerade erstellte Konto nicht gefunden wird
     */
    @Override
    public void createAccount(
            String account,
            List<Transaction> transactions)

            throws AccountAlreadyExistsException,
            TransactionAlreadyExistException,
            TransactionAttributeException,
            IOException {

        createAccount(account);

        try {

            for (Transaction transaction : transactions) {
                addTransaction(account, transaction);
            }

            writeAccount(account);

        } catch (AccountDoesNotExistException e) {

            accountsToTransactions.remove(account);

            Files.deleteIfExists(
                    Path.of(directoryName, account + ".json")
            );

            throw new IllegalStateException(
                    "Das Konto wurde nicht gefunden.", e
            );

        } catch (TransactionAlreadyExistException
                 | TransactionAttributeException
                 | IOException e) {

            accountsToTransactions.remove(account);

            Files.deleteIfExists(
                    Path.of(directoryName, account + ".json")
            );

            throw e;
        }
    }

    /**
     * Fügt einem bestehenden Konto eine Transaktion hinzu
     * und speichert die aktualisierten Kontodaten in einer JSON-Datei.
     *
     * Vor dem Hinzufügen wird überprüft, ob das Konto
     * existiert und ob die Transaktion gültig ist.
     *
     * Bei einem Transfer muss der Betrag positiv sein.
     * Bei einem Payment werden die Zinssätze der Bank
     * überprüft und auf das Payment übertragen.
     *
     * Bereits vorhandene Transaktionen dürfen
     * nicht erneut hinzugefügt werden.
     *
     * Bei einem Speicherfehler wird die hinzugefügte
     * Transaktion wieder aus der Liste entfernt.
     *
     * @param account Name des Kontos
     * @param transaction hinzuzufügende Transaktion
     * @throws TransactionAlreadyExistException
     *         wenn die Transaktion bereits existiert
     * @throws AccountDoesNotExistException
     *         wenn das Konto nicht existiert
     * @throws TransactionAttributeException
     *         wenn die Transaktion ungültige Attribute besitzt
     * @throws IOException
     *         wenn die Transaktion nicht gespeichert werden kann
     */
    @Override
    public void addTransaction(
            String account,
            Transaction transaction)

            throws TransactionAlreadyExistException,
            AccountDoesNotExistException,
            TransactionAttributeException,
            IOException {

        // Prüfen, ob das Konto existiert
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException(
                    "Das Konto existiert nicht!"
            );
        }

        // Prüfen, ob die Transaktion null ist
        if (transaction == null) {
            throw new TransactionAttributeException(
                    "Die Transaktion darf nicht null sein!"
            );
        }

        // Bei Transfer den Betrag überprüfen
        if (transaction instanceof Transfer) {

            Transfer transfer = (Transfer) transaction;

            if (!(transfer.getAmount() > 0)) {
                throw new TransactionAttributeException(
                        "Der Betrag eines Transfers muss größer als 0 sein!"
                );
            }
        }

        // Bei Payment die Zinssätze überprüfen
        if (transaction instanceof Payment) {

            Payment payment = (Payment) transaction;

            if (!Double.isFinite(incomingInterest)
                    || !Double.isFinite(outgoingInterest)
                    || incomingInterest < 0
                    || incomingInterest > 1
                    || outgoingInterest < 0
                    || outgoingInterest > 1) {

                throw new TransactionAttributeException(
                        "Die Zinssätze müssen zwischen 0 und 1 liegen!"
                );
            }

            // Zinssätze der Bank übernehmen
            payment.setIncomingInterest(this.incomingInterest);
            payment.setOutgoingInterest(this.outgoingInterest);
        }

        // Prüfen, ob die Transaktion bereits existiert
        if (accountsToTransactions.get(account).contains(transaction)) {

            throw new TransactionAlreadyExistException(
                    "Die Transaktion existiert bereits!"
            );
        }

        // Transaktion hinzufügen
        accountsToTransactions.get(account).add(transaction);

        // Aktualisierte Kontodaten speichern
        try {
            writeAccount(account);
        } catch (IOException e) {

            // Änderung bei einem Speicherfehler rückgängig machen
            accountsToTransactions.get(account).remove(transaction);

            throw e;
        }
    }

    /**
     * Entfernt eine Transaktion aus einem bestehenden Konto
     * und speichert die aktualisierten Kontodaten.
     *
     * Bei einem Speicherfehler wird die entfernte
     * Transaktion wieder an ihrer ursprünglichen Position eingefügt.
     *
     * @param account Name des Kontos
     * @param transaction zu entfernende Transaktion
     * @throws AccountDoesNotExistException
     *         wenn das Konto nicht existiert
     * @throws TransactionDoesNotExistException
     *         wenn die Transaktion nicht vorhanden ist
     * @throws IOException
     *         wenn die Kontodaten nicht gespeichert werden können
     */
    @Override
    public void removeTransaction(
            String account,
            Transaction transaction)

            throws AccountDoesNotExistException,
            TransactionDoesNotExistException,
            IOException {

        // Prüfen, ob das Konto existiert
        if (!accountsToTransactions.containsKey(account)) {

            throw new AccountDoesNotExistException(
                    "Das Konto existiert nicht!"
            );
        }

        // Transaktionsliste des Kontos abrufen
        List<Transaction> transactions =
                accountsToTransactions.get(account);

        // Position der Transaktion ermitteln
        int index = transactions.indexOf(transaction);

        if (index == -1) {
            throw new TransactionDoesNotExistException(
                    "Die Transaktion existiert nicht!"
            );
        }

        // Transaktion entfernen
        Transaction removedTransaction = transactions.remove(index);

        // Aktualisierte Kontodaten speichern
        try {
            writeAccount(account);

        } catch (IOException e) {

            // Entfernte Transaktion wieder einfügen
            transactions.add(index, removedTransaction);

            throw e;
        }
    }


    /**
     * Überprüft, ob eine Transaktion in einem Konto vorhanden ist.
     *
     * Existiert das Konto nicht, wird false zurückgegeben.
     *
     * @param account Name des Kontos
     * @param transaction gesuchte Transaktion
     * @return true, wenn die Transaktion vorhanden ist,
     *         andernfalls false
     */
    @Override
    public boolean containsTransaction(
            String account,
            Transaction transaction) {

        if (!accountsToTransactions.containsKey(account)) {
            return false;
        }

        return accountsToTransactions
                .get(account)
                .contains(transaction);
    }


    /**
     * Berechnet den Kontostand eines Kontos.
     *
     * Dazu werden alle gespeicherten Transaktionen
     * durchlaufen und die Ergebnisse der Methode
     * calculate() zum Kontostand addiert.
     *
     * Existiert das Konto nicht, wird 0 zurückgegeben.
     *
     * @param account Name des Kontos
     * @return berechneter Kontostand
     * @see Transaction#calculate()
     */
    @Override
    public double getAccountBalance(String account) {

        if (!accountsToTransactions.containsKey(account)) {
            return 0;
        }

        double balance = 0;

        for (Transaction transaction :
                accountsToTransactions.get(account)) {

            balance += transaction.calculate();
        }

        return balance;
    }


    /**
     * Gibt alle Transaktionen eines Kontos zurück.
     *
     * Die Transaktionen werden in einer neuen Liste
     * zurückgegeben.
     *
     * Existiert das Konto nicht, wird eine leere Liste
     * zurückgegeben.
     *
     * @param account Name des Kontos
     * @return Liste der Transaktionen
     */
    @Override
    public List<Transaction> getTransactions(String account) {

        if (!accountsToTransactions.containsKey(account)) {
            return new ArrayList<>();
        }

        return new ArrayList<>(
                accountsToTransactions.get(account)
        );
    }


    /**
     * Gibt die Transaktionen eines Kontos sortiert zurück.
     *
     * Die Sortierung erfolgt anhand des Ergebnisses
     * der Methode calculate().
     *
     * Bei asc = true wird aufsteigend sortiert.
     * Bei asc = false wird absteigend sortiert.
     *
     * Die ursprüngliche Transaktionsliste bleibt unverändert.
     *
     * @param account Name des Kontos
     * @param asc true für aufsteigende Sortierung,
     *            false für absteigende Sortierung
     * @return sortierte Liste der Transaktionen
     * @see Transaction#calculate()
     */
    @Override
    public List<Transaction> getTransactionsSorted(
            String account,
            boolean asc) {

        List<Transaction> transactions = getTransactions(account);

        transactions.sort(
                Comparator.comparingDouble(Transaction::calculate)
        );

        // Absteigende Sortierung
        if (!asc) {
            transactions.sort(
                    Comparator.comparingDouble(
                            Transaction::calculate
                    ).reversed()
            );
        }

        return transactions;
    }


    /**
     * Gibt die positiven oder negativen Transaktionen
     * eines Kontos zurück.
     *
     * Die Unterscheidung erfolgt anhand des Ergebnisses
     * der Methode calculate().
     *
     * Bei positive = true werden nur Transaktionen
     * mit einem positiven Ergebnis zurückgegeben.
     *
     * Bei positive = false werden nur Transaktionen
     * mit einem negativen Ergebnis zurückgegeben.
     *
     * Transaktionen mit dem Ergebnis 0 werden nicht
     * berücksichtigt.
     *
     * @param account Name des Kontos
     * @param positive true für positive Transaktionen,
     *                 false für negative Transaktionen
     * @return Liste der entsprechenden Transaktionen
     * @see Transaction#calculate()
     */
    @Override
    public List<Transaction> getTransactionsByType(
            String account,
            boolean positive) {

        List<Transaction> result = new ArrayList<>();

        for (Transaction transaction : getTransactions(account)) {

            double amount = transaction.calculate();

            if (positive && amount > 0) {
                result.add(transaction);
            }

            if (!positive && amount < 0) {
                result.add(transaction);
            }
        }

        return result;
    }
    /**
     * Speichert alle Transaktionen eines Kontos in einer JSON-Datei.
     *
     * Der Dateiname entspricht dem Namen des Kontos.
     * Die Datei wird im angegebenen Speicherverzeichnis abgelegt.
     *
     * @param account Name des zu speichernden Kontos
     * @throws IOException wenn die Datei nicht geschrieben werden kann
     */
    private void writeAccount(String account) throws IOException {

        List<Transaction> transactions =
                accountsToTransactions.get(account);

        Type listType = new TypeToken<List<Transaction>>() {}.getType();

        String json = gson.toJson(transactions, listType);

        Path filePath = Path.of(directoryName, account + ".json");

        Files.writeString(filePath, json);
    }

    /**
     * Liest alle gespeicherten Konten und ihre Transaktionen
     * aus den JSON-Dateien des Speicherverzeichnisses ein.
     *
     * Die eingelesenen Konten und Transaktionen werden
     * in der Map accountsToTransactions gespeichert.
     *
     * @throws IOException wenn die Dateien nicht gelesen werden können
     */
    private void readAccounts() throws IOException {

        Path directory = Path.of(directoryName);

        Type listType = new TypeToken<List<Transaction>>() {}.getType();

        try (DirectoryStream<Path> files =
                     Files.newDirectoryStream(directory, "*.json")) {

            for (Path file : files) {

                String fileName = file.getFileName().toString();

                String account = fileName.substring(
                        0, fileName.length() - 5
                );

                String json = Files.readString(file);

                List<Transaction> transactions =
                        gson.fromJson(json, listType);

                accountsToTransactions.put(account, transactions);
            }
        }
    }

    /**
     * Löscht ein Konto und die dazugehörige JSON-Datei.
     *
     * @param account Name des zu löschenden Kontos
     * @throws AccountDoesNotExistException wenn das Konto nicht existiert
     * @throws IOException wenn beim Löschen der Datei ein Fehler auftritt
     */
    @Override
    public void deleteAccount(String account)
            throws AccountDoesNotExistException, IOException {

        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException(
                    "Das Konto existiert nicht!"
            );
        }

        Path filePath = Path.of(directoryName, account + ".json");

        Files.deleteIfExists(filePath);

        accountsToTransactions.remove(account);
    }


    /**
     * Gibt die Namen aller vorhandenen Konten zurück.
     *
     * @return Liste aller Kontonamen
     */
    @Override
    public List<String> getAllAccounts() {
        return new ArrayList<>(accountsToTransactions.keySet());
    }
}