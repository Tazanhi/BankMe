package bank;

import bank.exceptions.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Die Klasse PrivateBankAlt stellt eine Bank zur Verwaltung
 * von Konten und Transaktionen dar.
 *
 * Sie implementiert das Interface Bank und ermöglicht
 * das Erstellen von Konten, das Hinzufügen und Entfernen
 * von Transaktionen sowie die Berechnung von Kontoständen.
 *
 * Im Gegensatz zu PrivateBank verwendet diese Klasse
 * instanceof und Type-Casting, um bei Überweisungen
 * zwischen Sender und Empfänger zu unterscheiden.
 *
 * @see Bank
 * @see Transaction
 * @see Payment
 * @see Transfer
 */
public class PrivateBankAlt implements Bank {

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
     * Erstellt eine neue Bank mit einem Namen und
     * den angegebenen Zinssätzen.
     *
     * @param name Name der Bank
     * @param incomingInterest Zinssatz für eingehende Zahlungen
     * @param outgoingInterest Zinssatz für ausgehende Zahlungen
     */
    public PrivateBankAlt(String name,
                          double incomingInterest,
                          double outgoingInterest) {

        this.name = name;
        this.incomingInterest = incomingInterest;
        this.outgoingInterest = outgoingInterest;
    }


    /**
     * Erstellt eine Kopie einer bestehenden Bank.
     *
     * Dabei werden nur der Name und die beiden Zinssätze
     * übernommen. Die Transaktionen werden nicht kopiert.
     *
     * @param other Bank, deren Attribute kopiert werden
     */
    public PrivateBankAlt(PrivateBankAlt other) {
        this(other.name,
                other.incomingInterest,
                other.outgoingInterest);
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
     * Die Darstellung enthält den Namen, die Zinssätze
     * sowie die gespeicherten Konten und Transaktionen.
     *
     * @return Zeichenkette mit den Attributen der Bank
     */
    @Override
    public String toString() {
        return "PrivateBankAlt{" +
                "name='" + name + '\'' +
                ", incomingInterest=" + incomingInterest +
                ", outgoingInterest=" + outgoingInterest +
                ", accountsToTransactions=" + accountsToTransactions +
                '}';
    }


    /**
     * Vergleicht diese Bank mit einem anderen Objekt.
     *
     * Zwei Banken sind gleich, wenn ihre Namen,
     * Zinssätze und gespeicherten Transaktionen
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

        if (!(obj instanceof PrivateBankAlt)) {
            return false;
        }

        PrivateBankAlt other = (PrivateBankAlt) obj;

        return Objects.equals(name, other.name)
                && Double.compare(
                incomingInterest,
                other.incomingInterest) == 0
                && Double.compare(
                outgoingInterest,
                other.outgoingInterest) == 0
                && Objects.equals(
                accountsToTransactions,
                other.accountsToTransactions);
    }


    /**
     * Berechnet den Hashcode dieser Bank.
     *
     * Der Hashcode wird aus dem Namen, den Zinssätzen
     * und den gespeicherten Transaktionen gebildet.
     *
     * @return Hashcode der Bank
     */
    @Override
    public int hashCode() {
        return Objects.hash(
                name,
                incomingInterest,
                outgoingInterest,
                accountsToTransactions
        );
    }


    /**
     * Erstellt ein neues Konto mit einer leeren
     * Transaktionsliste.
     *
     * @param account Name des neuen Kontos
     * @throws AccountAlreadyExistsException
     *         wenn das Konto bereits existiert
     */
    @Override
    public void createAccount(String account)
            throws AccountAlreadyExistsException {

        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException(
                    "Das Konto existiert bereits!"
            );
        }

        accountsToTransactions.put(account, new ArrayList<>());
    }


    /**
     * Erstellt ein neues Konto mit einer Liste
     * von Transaktionen.
     *
     * Zunächst wird das Konto erstellt.
     * Anschließend werden die übergebenen Transaktionen
     * einzeln hinzugefügt.
     *
     * Tritt beim Hinzufügen eine Ausnahme auf,
     * wird das neu erstellte Konto wieder entfernt.
     *
     * @param account Name des neuen Kontos
     * @param transactions Liste der hinzuzufügenden Transaktionen
     * @throws AccountAlreadyExistsException
     *         wenn das Konto bereits existiert
     * @throws TransactionAlreadyExistException
     *         wenn eine Transaktion bereits vorhanden ist
     * @throws TransactionAttributeException
     *         wenn eine Transaktion ungültige Attribute besitzt
     * @throws IllegalStateException
     *         wenn das gerade erstellte Konto nicht gefunden wird
     */
    @Override
    public void createAccount(
            String account,
            List<Transaction> transactions)

            throws AccountAlreadyExistsException,
            TransactionAlreadyExistException,
            TransactionAttributeException {

        createAccount(account);

        try {
            for (Transaction transaction : transactions) {
                addTransaction(account, transaction);
            }

        } catch (AccountDoesNotExistException e) {

            accountsToTransactions.remove(account);

            throw new IllegalStateException(
                    "Das Konto wurde nicht gefunden.", e
            );

        } catch (TransactionAlreadyExistException
                 | TransactionAttributeException e) {

            accountsToTransactions.remove(account);
            throw e;
        }
    }


    /**
     * Fügt einem bestehenden Konto eine Transaktion hinzu.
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
     * @param account Name des Kontos
     * @param transaction hinzuzufügende Transaktion
     * @throws TransactionAlreadyExistException
     *         wenn die Transaktion bereits existiert
     * @throws AccountDoesNotExistException
     *         wenn das Konto nicht existiert
     * @throws TransactionAttributeException
     *         wenn die Transaktion ungültige Attribute besitzt
     */
    @Override
    public void addTransaction(
            String account,
            Transaction transaction)

            throws TransactionAlreadyExistException,
            AccountDoesNotExistException,
            TransactionAttributeException {

        // Prüfen, ob das Konto existiert
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException(
                    "Das Konto existiert nicht!"
            );
        }

        // Null-Prüfung
        if (transaction == null) {
            throw new TransactionAttributeException(
                    "Die Transaktion darf nicht null sein!"
            );
        }

        // Transfer-Betrag prüfen
        if (transaction instanceof Transfer) {

            Transfer transfer = (Transfer) transaction;

            if (!(transfer.getAmount() > 0)) {
                throw new TransactionAttributeException(
                        "Der Transfer-Betrag muss größer als 0 sein!"
                );
            }
        }

        // Payment-Zinssätze prüfen und übernehmen
        if (transaction instanceof Payment) {

            Payment payment = (Payment) transaction;

            if (!Double.isFinite(incomingInterest)
                    || !Double.isFinite(outgoingInterest)
                    || incomingInterest < 0
                    || incomingInterest > 1
                    || outgoingInterest < 0
                    || outgoingInterest > 1) {

                throw new TransactionAttributeException(
                        "Ungültige Zinssätze!"
                );
            }

            payment.setIncomingInterest(incomingInterest);
            payment.setOutgoingInterest(outgoingInterest);
        }

        // Doppelte Transaktionen verhindern
        if (accountsToTransactions.get(account).contains(transaction)) {

            throw new TransactionAlreadyExistException(
                    "Die Transaktion existiert bereits!"
            );
        }

        // Transaktion speichern
        accountsToTransactions.get(account).add(transaction);
    }


    /**
     * Entfernt eine Transaktion aus einem bestehenden Konto.
     *
     * Zunächst wird überprüft, ob das Konto existiert.
     * Anschließend wird versucht, die Transaktion
     * aus der zugehörigen Liste zu entfernen.
     *
     * @param account Name des Kontos
     * @param transaction zu entfernende Transaktion
     * @throws AccountDoesNotExistException
     *         wenn das Konto nicht existiert
     * @throws TransactionDoesNotExistException
     *         wenn die Transaktion nicht vorhanden ist
     */
    @Override
    public void removeTransaction(
            String account,
            Transaction transaction)

            throws AccountDoesNotExistException,
            TransactionDoesNotExistException {

        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException(
                    "Das Konto existiert nicht!"
            );
        }

        boolean removed =
                accountsToTransactions.get(account).remove(transaction);

        if (!removed) {
            throw new TransactionDoesNotExistException(
                    "Die Transaktion existiert nicht!"
            );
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
     * Alle gespeicherten Transaktionen werden durchlaufen.
     *
     * Bei einem Transfer wird mithilfe von instanceof
     * überprüft, ob es sich um eine Überweisung handelt.
     *
     * Ist das Konto der Sender, wird der Betrag abgezogen.
     * Ist das Konto der Empfänger, wird der Betrag addiert.
     *
     * Bei anderen Transaktionen wird calculate() verwendet.
     *
     * Existiert das Konto nicht, wird 0 zurückgegeben.
     *
     * @param account Name des Kontos
     * @return berechneter Kontostand
     * @see Transfer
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

            if (transaction instanceof Transfer) {

                // Type-Casting
                Transfer transfer = (Transfer) transaction;

                // Ausgehende Überweisung
                if (account.equals(transfer.getSender())) {
                    balance -= transfer.getAmount();
                }

                // Eingehende Überweisung
                else if (account.equals(transfer.getRecipient())) {
                    balance += transfer.getAmount();
                }

            } else {

                // Andere Transaktionen, z. B. Payment
                balance += transaction.calculate();
            }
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

        Comparator<Transaction> comparator =
                Comparator.comparingDouble(Transaction::calculate);

        if (!asc) {
            comparator = comparator.reversed();
        }

        transactions.sort(comparator);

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
     * Löscht ein Konto und die dazugehörigen Transaktionen
     * aus der Map.
     *
     * @param account Name des zu löschenden Kontos
     * @throws AccountDoesNotExistException
     *         wenn das Konto nicht existiert
     */
    @Override
    public void deleteAccount(String account)
            throws AccountDoesNotExistException {

        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException(
                    "Das Konto existiert nicht!"
            );
        }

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