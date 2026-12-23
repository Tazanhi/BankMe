package bank;

import bank.exceptions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.DirectoryStream;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testklasse zur Überprüfung der Klasse PrivateBank
 * und der persistenten Speicherung von Kontodaten.
 *
 * @see PrivateBank
 * @see Bank
 */
public class PrivateBankTest {

    /**
     * Bank-Objekt für die Tests.
     */
    private PrivateBank bank;

    /**
     * Speicherverzeichnis für die Testdaten.
     */
    private Path testDirectory;

    /**
     * Payment-Objekt für die Tests.
     */
    private Payment payment;

    /**
     * Initialisiert die Testobjekte vor jeder Testmethode.
     *
     * @throws IOException wenn das Speicherverzeichnis
     *                     nicht erstellt oder gelesen werden kann
     */
    @BeforeEach
    public void setUp() throws IOException {

        testDirectory = Files.createTempDirectory("BankTest");

        bank = new PrivateBank(
                "TestBank", 0.05, 0.10,
                testDirectory.toString()
        );

        payment = new Payment(
                "16.11.2026", 1000,
                "Einzahlung", 0.05, 0.10
        );
    }

    /**
     * Löscht die gespeicherten Testdaten und das
     * Testverzeichnis nach jeder Testmethode.
     *
     * @throws IOException wenn die Dateien nicht
     *                     gelöscht werden können
     */
    @AfterEach
    public void tearDown() throws IOException {

        if (testDirectory != null && Files.exists(testDirectory)) {

            try (DirectoryStream<Path> files =
                         Files.newDirectoryStream(testDirectory)) {

                for (Path file : files) {
                    Files.deleteIfExists(file);
                }
            }

            Files.deleteIfExists(testDirectory);
        }
    }

    /**
     * Überprüft die Initialisierung einer PrivateBank.
     */
    @Test
    public void testConstructor() {

        assertEquals("TestBank", bank.getName());
        assertEquals(0.05, bank.getIncomingInterest(), 0.0001);
        assertEquals(0.10, bank.getOutgoingInterest(), 0.0001);

        assertEquals(testDirectory.toString(),
                bank.getDirectoryName());

        assertTrue(Files.isDirectory(testDirectory));
    }

    /**
     * Überprüft den Konstruktor mit dem Standardspeicherverzeichnis.
     *
     * @throws IOException wenn das Verzeichnis
     *                     nicht gelöscht werden kann
     */
    @Test
    public void testDefaultConstructor() throws IOException {

        String name = "TestBank_" + UUID.randomUUID();

        Path directory = Path.of("BankData", name);

        try {

            PrivateBank defaultBank = assertDoesNotThrow(
                    () -> new PrivateBank(name, 0.05, 0.10)
            );

            assertEquals(name, defaultBank.getName());

            assertEquals(0.05,
                    defaultBank.getIncomingInterest(), 0.0001);

            assertEquals(0.10,
                    defaultBank.getOutgoingInterest(), 0.0001);

            assertEquals("BankData/" + name,
                    defaultBank.getDirectoryName());

            assertTrue(Files.isDirectory(directory));

        } finally {

            Files.deleteIfExists(directory);
        }
    }

    /**
     * Überprüft den Kopierkonstruktor.
     */
    @Test
    public void testCopyConstructor() {

        PrivateBank copy = assertDoesNotThrow(
                () -> new PrivateBank(bank)
        );

        assertEquals(bank.getName(), copy.getName());

        assertEquals(bank.getIncomingInterest(),
                copy.getIncomingInterest(), 0.0001);

        assertEquals(bank.getOutgoingInterest(),
                copy.getOutgoingInterest(), 0.0001);

        assertEquals(bank.getDirectoryName(),
                copy.getDirectoryName());

        assertNotSame(bank, copy);
    }

    /**
     * Überprüft die Änderung des Banknamens.
     */
    @Test
    public void testSetName() {

        bank.setName("NeueBank");

        assertEquals("NeueBank", bank.getName());
    }

    /**
     * Überprüft die Änderung des Gebührensatzes
     * für Einzahlungen.
     */
    @Test
    public void testSetIncomingInterest() {

        bank.setIncomingInterest(0.15);

        assertEquals(0.15,
                bank.getIncomingInterest(), 0.0001);
    }

    /**
     * Überprüft die Änderung des Gebührensatzes
     * für Auszahlungen.
     */
    @Test
    public void testSetOutgoingInterest() {

        bank.setOutgoingInterest(0.20);

        assertEquals(0.20,
                bank.getOutgoingInterest(), 0.0001);
    }

    /**
     * Überprüft die erfolgreiche Erstellung eines Kontos.
     */
    @Test
    public void testCreateAccount() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertTrue(bank.getTransactions("Adam").isEmpty());

        assertTrue(
                Files.exists(testDirectory.resolve("Adam.json"))
        );
    }

    /**
     * Überprüft die Erstellung eines bereits vorhandenen Kontos.
     */
    @Test
    public void testCreateExistingAccount() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertThrows(
                AccountAlreadyExistsException.class,
                () -> bank.createAccount("Adam")
        );
    }

    /**
     * Überprüft die Erstellung eines Kontos
     * mit einer vorhandenen Transaktionsliste.
     */
    @Test
    public void testCreateAccountWithTransactions() {

        List<Transaction> transactions = List.of(payment);

        assertDoesNotThrow(
                () -> bank.createAccount("Adam", transactions)
        );

        assertEquals(1, bank.getTransactions("Adam").size());

        assertTrue(bank.containsTransaction("Adam", payment));

        assertTrue(
                Files.exists(testDirectory.resolve("Adam.json"))
        );
    }

    /**
     * Überprüft die Erstellung eines Kontos
     * mit doppelten Transaktionen.
     */
    @Test
    public void testCreateAccountWithDuplicateTransactions() {

        List<Transaction> transactions = List.of(
                payment,
                new Payment(payment)
        );

        assertThrows(
                TransactionAlreadyExistException.class,
                () -> bank.createAccount("Adam", transactions)
        );

        assertFalse(
                Files.exists(testDirectory.resolve("Adam.json"))
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );
    }

    /**
     * Überprüft das Verhalten bei einem Speicherfehler
     * während der Kontoerstellung.
     *
     * @throws IOException wenn das Testverzeichnis
     *                     nicht erstellt oder gelöscht werden kann
     */
    @Test
    public void testCreateAccountIOException() throws IOException {

        Path file = testDirectory.resolve("Adam.json");

        Files.createDirectory(file);

        assertThrows(
                IOException.class,
                () -> bank.createAccount("Adam")
        );

        Files.delete(file);

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );
    }

    /**
     * Überprüft das Hinzufügen einer gültigen Transaktion.
     */
    @Test
    public void testAddTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertEquals(1, bank.getTransactions("Adam").size());

        assertTrue(bank.containsTransaction("Adam", payment));
    }

    /**
     * Überprüft die Übernahme der Zinssätze der Bank
     * in ein Payment-Objekt.
     */
    @Test
    public void testAddPaymentWithBankInterest() {

        Payment p = new Payment(
                "16.11.2026", 500,
                "Einzahlung", 0.01, 0.02
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", p)
        );

        assertEquals(0.05, p.getIncomingInterest(), 0.0001);
        assertEquals(0.10, p.getOutgoingInterest(), 0.0001);
    }

    /**
     * Überprüft das Hinzufügen einer Transaktion
     * zu einem nicht vorhandenen Konto.
     */
    @Test
    public void testAddTransactionToUnknownAccount() {

        assertThrows(
                AccountDoesNotExistException.class,
                () -> bank.addTransaction("Unbekannt", payment)
        );
    }

    /**
     * Überprüft das Hinzufügen einer bereits
     * vorhandenen Transaktion.
     */
    @Test
    public void testAddDuplicateTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertThrows(
                TransactionAlreadyExistException.class,
                () -> bank.addTransaction("Adam", payment)
        );

        assertEquals(1, bank.getTransactions("Adam").size());
    }

    /**
     * Überprüft das Hinzufügen einer null-Transaktion.
     */
    @Test
    public void testAddNullTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertThrows(
                TransactionAttributeException.class,
                () -> bank.addTransaction("Adam", null)
        );
    }

    /**
     * Überprüft das Hinzufügen eines Transfers
     * mit einem ungültigen Betrag.
     */
    @Test
    public void testAddInvalidTransfer() {

        Transfer transfer = new IncomingTransfer(
                "16.11.2026", -100,
                "Überweisung", "Eva", "Adam"
        );

        assertEquals(0.0, transfer.getAmount(), 0.0001);

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertThrows(
                TransactionAttributeException.class,
                () -> bank.addTransaction("Adam", transfer)
        );

        assertTrue(bank.getTransactions("Adam").isEmpty());
    }

    /**
     * Überprüft das Hinzufügen einer Zahlung bei
     * ungültigen Gebührensätzen der Bank.
     *
     * @param incoming Gebührensatz für Einzahlungen
     * @param outgoing Gebührensatz für Auszahlungen
     */
    @ParameterizedTest
    @CsvSource({
            "NaN, 0.10",
            "0.05, NaN",
            "Infinity, 0.10",
            "0.05, Infinity",
            "-0.1, 0.10",
            "1.5, 0.10",
            "0.05, -0.1",
            "0.05, 1.5"
    })
    public void testInvalidBankInterest(
            double incoming, double outgoing) {

        bank.setIncomingInterest(incoming);
        bank.setOutgoingInterest(outgoing);

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertThrows(
                TransactionAttributeException.class,
                () -> bank.addTransaction("Adam", payment)
        );

        assertTrue(bank.getTransactions("Adam").isEmpty());
    }

    /**
     * Überprüft, ob eine Transaktion bei einem
     * Speicherfehler wieder entfernt wird.
     *
     * @throws IOException wenn die Testdatei
     *                     nicht geändert werden kann
     */
    @Test
    public void testAddTransactionIOException() throws IOException {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        Path file = testDirectory.resolve("Adam.json");

        Files.delete(file);
        Files.createDirectory(file);

        assertThrows(
                IOException.class,
                () -> bank.addTransaction("Adam", payment)
        );

        assertFalse(bank.containsTransaction("Adam", payment));

        assertTrue(bank.getTransactions("Adam").isEmpty());
    }

    /**
     * Überprüft das Entfernen einer vorhandenen Transaktion.
     */
    @Test
    public void testRemoveTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertDoesNotThrow(
                () -> bank.removeTransaction("Adam", payment)
        );

        assertFalse(bank.containsTransaction("Adam", payment));

        assertTrue(bank.getTransactions("Adam").isEmpty());
    }

    /**
     * Überprüft das Entfernen einer Transaktion
     * aus einem nicht vorhandenen Konto.
     */
    @Test
    public void testRemoveTransactionFromUnknownAccount() {

        assertThrows(
                AccountDoesNotExistException.class,
                () -> bank.removeTransaction("Unbekannt", payment)
        );
    }

    /**
     * Überprüft das Entfernen einer nicht
     * vorhandenen Transaktion.
     */
    @Test
    public void testRemoveUnknownTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertThrows(
                TransactionDoesNotExistException.class,
                () -> bank.removeTransaction("Adam", payment)
        );
    }

    /**
     * Überprüft, ob eine entfernte Transaktion bei
     * einem Speicherfehler wieder eingefügt wird.
     *
     * @throws IOException wenn die Testdatei
     *                     nicht geändert werden kann
     */
    @Test
    public void testRemoveTransactionIOException() throws IOException {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        Path file = testDirectory.resolve("Adam.json");

        Files.delete(file);
        Files.createDirectory(file);

        assertThrows(
                IOException.class,
                () -> bank.removeTransaction("Adam", payment)
        );

        assertTrue(bank.containsTransaction("Adam", payment));

        assertEquals(1, bank.getTransactions("Adam").size());
    }

    /**
     * Überprüft, ob eine vorhandene Transaktion erkannt wird.
     */
    @Test
    public void testContainsTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertTrue(bank.containsTransaction("Adam", payment));
    }

    /**
     * Überprüft die Suche nach einer nicht
     * vorhandenen Transaktion.
     */
    @Test
    public void testContainsUnknownTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertFalse(bank.containsTransaction("Adam", payment));
    }

    /**
     * Überprüft die Suche in einem nicht vorhandenen Konto.
     */
    @Test
    public void testContainsTransactionUnknownAccount() {

        assertFalse(
                bank.containsTransaction("Unbekannt", payment)
        );
    }

    /**
     * Überprüft die Berechnung des Kontostands
     * mit unterschiedlichen Zahlungsbeträgen.
     *
     * @param amount   Betrag der Zahlung
     * @param expected erwarteter Kontostand
     */
    @ParameterizedTest
    @CsvSource({
            "1000, 950",
            "500, 475",
            "-200, -220",
            "-100, -110",
            "0, 0"
    })
    public void testGetAccountBalance(double amount, double expected) {

        payment.setAmount(amount);

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertEquals(expected,
                bank.getAccountBalance("Adam"), 0.0001);
    }

    /**
     * Überprüft den Kontostand eines leeren Kontos.
     */
    @Test
    public void testGetEmptyAccountBalance() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertEquals(0.0,
                bank.getAccountBalance("Adam"), 0.0001);
    }

    /**
     * Überprüft den Kontostand eines nicht vorhandenen Kontos.
     */
    @Test
    public void testGetUnknownAccountBalance() {

        assertEquals(0.0,
                bank.getAccountBalance("Unbekannt"), 0.0001);
    }

    /**
     * Überprüft die Rückgabe der Transaktionen eines Kontos.
     */
    @Test
    public void testGetTransactions() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        List<Transaction> transactions =
                bank.getTransactions("Adam");

        assertEquals(1, transactions.size());

        assertEquals(payment, transactions.get(0));
    }

    /**
     * Überprüft die Rückgabe einer Transaktionsliste
     * für ein nicht vorhandenes Konto.
     */
    @Test
    public void testGetTransactionsUnknownAccount() {

        assertTrue(
                bank.getTransactions("Unbekannt").isEmpty()
        );
    }

    /**
     * Überprüft, dass Änderungen an der zurückgegebenen
     * Liste die interne Transaktionsliste nicht verändern.
     */
    @Test
    public void testGetTransactionsReturnsCopy() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        List<Transaction> transactions =
                bank.getTransactions("Adam");

        transactions.clear();

        assertEquals(1, bank.getTransactions("Adam").size());
    }

    /**
     * Überprüft die aufsteigende Sortierung
     * der Transaktionen.
     */
    @Test
    public void testGetTransactionsSortedAscending() {

        Payment withdrawal = new Payment(
                "16.11.2026", -200, "Auszahlung"
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", withdrawal)
        );

        List<Transaction> sorted =
                bank.getTransactionsSorted("Adam", true);

        assertEquals(2, sorted.size());

        assertEquals(withdrawal, sorted.get(0));
        assertEquals(payment, sorted.get(1));
    }

    /**
     * Überprüft die absteigende Sortierung
     * der Transaktionen.
     */
    @Test
    public void testGetTransactionsSortedDescending() {

        Payment withdrawal = new Payment(
                "16.11.2026", -200, "Auszahlung"
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", withdrawal)
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        List<Transaction> sorted =
                bank.getTransactionsSorted("Adam", false);

        assertEquals(2, sorted.size());

        assertEquals(payment, sorted.get(0));
        assertEquals(withdrawal, sorted.get(1));
    }

    /**
     * Überprüft die Filterung positiver Transaktionen.
     */
    @Test
    public void testGetPositiveTransactions() {

        Payment withdrawal = new Payment(
                "16.11.2026", -200, "Auszahlung"
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", withdrawal)
        );

        List<Transaction> positive =
                bank.getTransactionsByType("Adam", true);

        assertEquals(1, positive.size());

        assertEquals(payment, positive.get(0));
    }

    /**
     * Überprüft die Filterung negativer Transaktionen.
     */
    @Test
    public void testGetNegativeTransactions() {

        Payment withdrawal = new Payment(
                "16.11.2026", -200, "Auszahlung"
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", withdrawal)
        );

        List<Transaction> negative =
                bank.getTransactionsByType("Adam", false);

        assertEquals(1, negative.size());

        assertEquals(withdrawal, negative.get(0));
    }

    /**
     * Überprüft die Gleichheit zweier PrivateBank-Objekte.
     */
    @Test
    public void testEquals() {

        PrivateBank other = assertDoesNotThrow(
                () -> new PrivateBank(bank)
        );

        assertEquals(bank, other);
    }

    /**
     * Überprüft den Vergleich unterschiedlicher Banken.
     */
    @Test
    public void testNotEquals() {

        PrivateBank other = assertDoesNotThrow(
                () -> new PrivateBank(
                        "AndereBank", 0.05, 0.10,
                        testDirectory.toString()
                )
        );

        assertNotEquals(bank, other);
    }

    /**
     * Überprüft den Vergleich von Banken mit
     * unterschiedlichen Gebührensätzen für Einzahlungen.
     */
    @Test
    public void testEqualsDifferentIncomingInterest() {

        PrivateBank other = assertDoesNotThrow(
                () -> new PrivateBank(bank)
        );

        other.setIncomingInterest(0.15);

        assertNotEquals(bank, other);
    }

    /**
     * Überprüft den Vergleich von Banken mit
     * unterschiedlichen Gebührensätzen für Auszahlungen.
     */
    @Test
    public void testEqualsDifferentOutgoingInterest() {

        PrivateBank other = assertDoesNotThrow(
                () -> new PrivateBank(bank)
        );

        other.setOutgoingInterest(0.20);

        assertNotEquals(bank, other);
    }

    /**
     * Überprüft den Vergleich von Banken mit
     * unterschiedlichen Speicherverzeichnissen.
     *
     * @throws IOException wenn das Testverzeichnis
     *                     nicht erstellt oder gelöscht werden kann
     */
    @Test
    public void testEqualsDifferentDirectory() throws IOException {

        Path otherDirectory =
                Files.createTempDirectory("OtherBankTest");

        try {

            PrivateBank other = assertDoesNotThrow(
                    () -> new PrivateBank(
                            "TestBank", 0.05, 0.10,
                            otherDirectory.toString()
                    )
            );

            assertNotEquals(bank, other);

        } finally {

            Files.deleteIfExists(otherDirectory);
        }
    }

    /**
     * Überprüft den Vergleich von Banken mit
     * unterschiedlichen Konten.
     */
    @Test
    public void testEqualsDifferentAccounts() {

        PrivateBank other = assertDoesNotThrow(
                () -> new PrivateBank(bank)
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertNotEquals(bank, other);
    }

    /**
     * Überprüft den Vergleich mit null.
     */
    @Test
    public void testEqualsNull() {

        assertFalse(bank.equals(null));
    }

    /**
     * Überprüft den Vergleich mit einem anderen Objekttyp.
     */
    @Test
    public void testEqualsDifferentType() {

        assertFalse(bank.equals("TestBank"));
    }

    /**
     * Überprüft den Vergleich einer Bank mit sich selbst.
     */
    @Test
    public void testEqualsSameObject() {

        assertTrue(bank.equals(bank));
    }

    /**
     * Überprüft die textuelle Darstellung der Bank.
     */
    @Test
    public void testToString() {

        String result = bank.toString();

        assertTrue(result.contains("TestBank"));
        assertTrue(result.contains("0.05"));
        assertTrue(result.contains("0.1"));
    }

    /**
     * Überprüft, dass gleiche Banken denselben Hashcode besitzen.
     */
    @Test
    public void testHashCode() {

        PrivateBank other = assertDoesNotThrow(
                () -> new PrivateBank(bank)
        );

        assertEquals(bank.hashCode(), other.hashCode());
    }

    /**
     * Überprüft die Serialisierung einer Transaktion
     * in einer JSON-Datei.
     *
     * @throws IOException wenn die Datei nicht gelesen werden kann
     */
    @Test
    public void testSerialization() throws IOException {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        Path file = testDirectory.resolve("Adam.json");

        assertTrue(Files.exists(file));

        String json = Files.readString(file);

        assertTrue(json.contains("\"CLASSNAME\""));
        assertTrue(json.contains("\"INSTANCE\""));
        assertTrue(json.contains("\"Payment\""));
        assertTrue(json.contains("Einzahlung"));
    }

    /**
     * Überprüft die Deserialisierung gespeicherter Konten
     * und unterschiedlicher Transaktionstypen.
     */
    @Test
    public void testDeserialization() {

        IncomingTransfer incoming = new IncomingTransfer(
                "16.11.2026", 150,
                "Eingehende Überweisung", "Eva", "Adam"
        );

        OutgoingTransfer outgoing = new OutgoingTransfer(
                "16.11.2026", 100,
                "Ausgehende Überweisung", "Adam", "Eva"
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", incoming)
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", outgoing)
        );

        PrivateBank loadedBank = assertDoesNotThrow(
                () -> new PrivateBank(
                        "TestBank", 0.05, 0.10,
                        testDirectory.toString()
                )
        );

        List<Transaction> transactions =
                loadedBank.getTransactions("Adam");

        assertEquals(3, transactions.size());

        assertInstanceOf(Payment.class, transactions.get(0));

        assertInstanceOf(IncomingTransfer.class, transactions.get(1));

        assertInstanceOf(OutgoingTransfer.class, transactions.get(2));

        assertEquals(payment, transactions.get(0));
        assertEquals(incoming, transactions.get(1));
        assertEquals(outgoing, transactions.get(2));

        assertEquals(1000.0,
                loadedBank.getAccountBalance("Adam"), 0.0001);
    }

    /**
     * Überprüft, ob eine entfernte Transaktion
     * auch nach erneutem Einlesen nicht mehr vorhanden ist.
     */
    @Test
    public void testPersistenceAfterRemoveTransaction() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertDoesNotThrow(
                () -> bank.removeTransaction("Adam", payment)
        );

        PrivateBank loadedBank = assertDoesNotThrow(
                () -> new PrivateBank(
                        "TestBank", 0.05, 0.10,
                        testDirectory.toString()
                )
        );

        assertTrue(
                loadedBank.getTransactions("Adam").isEmpty()
        );

        assertFalse(
                loadedBank.containsTransaction("Adam", payment)
        );
    }

    // Praktikum 5 - Aufgabe 1

    /**
     * Überprüft das Löschen eines vorhandenen Kontos
     * einschließlich seiner Transaktionen und JSON-Datei.
     */
    @Test
    public void testDeleteAccount() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Eva")
        );

        assertDoesNotThrow(
                () -> bank.addTransaction("Adam", payment)
        );

        assertDoesNotThrow(
                () -> bank.deleteAccount("Adam")
        );

        assertFalse(bank.getAllAccounts().contains("Adam"));

        assertTrue(bank.getAllAccounts().contains("Eva"));

        assertTrue(bank.getTransactions("Adam").isEmpty());

        assertFalse(
                Files.exists(testDirectory.resolve("Adam.json"))
        );

        assertTrue(
                Files.exists(testDirectory.resolve("Eva.json"))
        );
    }

    /**
     * Überprüft das Löschen eines nicht vorhandenen Kontos.
     */
    @Test
    public void testDeleteUnknownAccount() {

        assertThrows(
                AccountDoesNotExistException.class,
                () -> bank.deleteAccount("Unbekannt")
        );
    }

    /**
     * Überprüft, ob ein gelöschtes Konto nach erneutem
     * Einlesen der gespeicherten Daten nicht mehr vorhanden ist.
     */
    @Test
    public void testDeleteAccountPersistence() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Eva")
        );

        assertDoesNotThrow(
                () -> bank.deleteAccount("Adam")
        );

        PrivateBank loadedBank = assertDoesNotThrow(
                () -> new PrivateBank(
                        "TestBank", 0.05, 0.10,
                        testDirectory.toString()
                )
        );

        assertFalse(
                loadedBank.getAllAccounts().contains("Adam")
        );

        assertTrue(
                loadedBank.getAllAccounts().contains("Eva")
        );
    }

    /**
     * Überprüft, ob ein Konto bei einem Fehler während
     * des Löschens der JSON-Datei erhalten bleibt.
     *
     * @throws IOException wenn die Testdateien nicht
     *                     erstellt oder gelöscht werden können
     */
    @Test
    public void testDeleteAccountIOException() throws IOException {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        Path file = testDirectory.resolve("Adam.json");

        Files.delete(file);

        Files.createDirectory(file);

        Path child = file.resolve("test.txt");

        Files.createFile(child);

        try {

            assertThrows(
                    IOException.class,
                    () -> bank.deleteAccount("Adam")
            );

            assertTrue(
                    bank.getAllAccounts().contains("Adam")
            );

        } finally {

            Files.deleteIfExists(child);
            Files.deleteIfExists(file);
        }
    }

    /**
     * Überprüft die Rückgabe einer leeren Kontoliste,
     * wenn keine Konten vorhanden sind.
     */
    @Test
    public void testGetAllAccountsEmpty() {

        assertTrue(bank.getAllAccounts().isEmpty());
    }

    /**
     * Überprüft die Rückgabe aller vorhandenen Kontonamen.
     */
    @Test
    public void testGetAllAccounts() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        assertDoesNotThrow(
                () -> bank.createAccount("Eva")
        );

        List<String> accounts = bank.getAllAccounts();

        assertEquals(2, accounts.size());

        assertTrue(accounts.contains("Adam"));

        assertTrue(accounts.contains("Eva"));
    }

    /**
     * Überprüft, dass Änderungen an der zurückgegebenen
     * Kontoliste die internen Bankdaten nicht verändern.
     */
    @Test
    public void testGetAllAccountsReturnsCopy() {

        assertDoesNotThrow(
                () -> bank.createAccount("Adam")
        );

        List<String> accounts = bank.getAllAccounts();

        accounts.clear();

        assertEquals(1, bank.getAllAccounts().size());

        assertTrue(
                bank.getAllAccounts().contains("Adam")
        );
    }
}