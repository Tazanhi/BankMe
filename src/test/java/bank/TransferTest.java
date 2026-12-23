package bank;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testklasse zur Überprüfung der Klasse Transfer
 * sowie der Berechnung eingehender und ausgehender Überweisungen.
 *
 * @see Transfer
 * @see IncomingTransfer
 * @see OutgoingTransfer
 */
public class TransferTest {

    /**
     * Transfer-Objekt für die Tests.
     */
    private Transfer transfer;

    /**
     * Initialisiert ein neues Transfer-Objekt vor jedem Test.
     */
    @BeforeEach
    public void setUp() {

        transfer = new Transfer(
                "16.11.2026",
                150.0,
                "Überweisung",
                "Adam",
                "Eva"
        );
    }

    /**
     * Überprüft den Konstruktor mit allen Attributen.
     */
    @Test
    public void testConstructor() {

        assertEquals("16.11.2026", transfer.getDate());
        assertEquals(150.0, transfer.getAmount(), 0.0001);
        assertEquals("Überweisung", transfer.getDescription());
        assertEquals("Adam", transfer.getSender());
        assertEquals("Eva", transfer.getRecipient());
    }

    /**
     * Überprüft den Konstruktor mit drei Parametern.
     */
    @Test
    public void testConstructorWithThreeParameters() {

        Transfer t = new Transfer(
                "16.11.2026",
                150.0,
                "Überweisung"
        );

        assertEquals("16.11.2026", t.getDate());
        assertEquals(150.0, t.getAmount(), 0.0001);
        assertEquals("Überweisung", t.getDescription());

        assertNull(t.getSender());
        assertNull(t.getRecipient());
    }

    /**
     * Überprüft den Kopierkonstruktor.
     */
    @Test
    public void testCopyConstructor() {

        Transfer copy = new Transfer(transfer);

        assertEquals(transfer.getDate(), copy.getDate());

        assertEquals(
                transfer.getAmount(),
                copy.getAmount(),
                0.0001
        );

        assertEquals(
                transfer.getDescription(),
                copy.getDescription()
        );

        assertEquals(transfer.getSender(), copy.getSender());
        assertEquals(transfer.getRecipient(), copy.getRecipient());

        assertNotSame(transfer, copy);
    }

    /**
     * Überprüft die Berechnung einer Überweisung ohne Gebühren.
     */
    @Test
    public void testCalculateTransfer() {

        assertEquals(
                150.0,
                transfer.calculate(),
                0.0001
        );
    }

    /**
     * Überprüft die Berechnung eingehender Überweisungen.
     *
     * @param amount Betrag der Überweisung
     */
    @ParameterizedTest
    @ValueSource(doubles = {150.0, 500.0, 1000.0})
    public void testCalculateIncomingTransfer(double amount) {

        IncomingTransfer incoming = new IncomingTransfer(
                "16.11.2026",
                amount,
                "Überweisung",
                "Adam",
                "Eva"
        );

        assertEquals(
                amount,
                incoming.calculate(),
                0.0001
        );
    }

    /**
     * Überprüft die Berechnung ausgehender Überweisungen.
     *
     * @param amount Betrag der Überweisung
     */
    @ParameterizedTest
    @ValueSource(doubles = {150.0, 500.0, 1000.0})
    public void testCalculateOutgoingTransfer(double amount) {

        OutgoingTransfer outgoing = new OutgoingTransfer(
                "16.11.2026",
                amount,
                "Überweisung",
                "Adam",
                "Eva"
        );

        assertEquals(
                -amount,
                outgoing.calculate(),
                0.0001
        );
    }

    /**
     * Überprüft die Änderung des Überweisungsbetrags.
     */
    @Test
    public void testSetAmount() {

        transfer.setAmount(500.0);

        assertEquals(
                500.0,
                transfer.getAmount(),
                0.0001
        );
    }

    /**
     * Überprüft, dass ungültige Beträge nicht übernommen werden.
     *
     * @param amount ungültiger Überweisungsbetrag
     */
    @ParameterizedTest
    @ValueSource(doubles = {-100.0, -1.0, 0.0})
    public void testSetInvalidAmount(double amount) {

        transfer.setAmount(amount);

        assertEquals(
                150.0,
                transfer.getAmount(),
                0.0001
        );
    }

    /**
     * Überprüft die Änderung des Absenders.
     */
    @Test
    public void testSetSender() {

        transfer.setSender("Paul");

        assertEquals("Paul", transfer.getSender());
    }

    /**
     * Überprüft die Änderung des Empfängers.
     */
    @Test
    public void testSetRecipient() {

        transfer.setRecipient("Maria");

        assertEquals("Maria", transfer.getRecipient());
    }

    /**
     * Überprüft die Gleichheit zweier Überweisungen
     * mit identischen Attributen.
     */
    @Test
    public void testEquals() {

        Transfer other = new Transfer(
                "16.11.2026",
                150.0,
                "Überweisung",
                "Adam",
                "Eva"
        );

        assertEquals(transfer, other);
    }

    /**
     * Überprüft den Vergleich von Überweisungen
     * mit unterschiedlichen Beträgen.
     */
    @Test
    public void testNotEquals() {

        Transfer other = new Transfer(transfer);

        other.setAmount(500.0);

        assertNotEquals(transfer, other);
    }

    /**
     * Überprüft den Vergleich von Überweisungen
     * mit unterschiedlichen Absendern.
     */
    @Test
    public void testEqualsDifferentSender() {

        Transfer other = new Transfer(transfer);

        other.setSender("Paul");

        assertNotEquals(transfer, other);
    }

    /**
     * Überprüft den Vergleich von Überweisungen
     * mit unterschiedlichen Empfängern.
     */
    @Test
    public void testEqualsDifferentRecipient() {

        Transfer other = new Transfer(transfer);

        other.setRecipient("Maria");

        assertNotEquals(transfer, other);
    }

    /**
     * Überprüft den Vergleich von Überweisungen
     * ohne Absender und Empfänger.
     */
    @Test
    public void testEqualsWithoutSenderAndRecipient() {

        Transfer first = new Transfer(
                "16.11.2026",
                150.0,
                "Überweisung"
        );

        Transfer second = new Transfer(
                "16.11.2026",
                150.0,
                "Überweisung"
        );

        assertEquals(first, second);
    }

    /**
     * Überprüft den Vergleich mit null.
     */
    @Test
    public void testEqualsNull() {

        assertFalse(transfer.equals(null));
    }

    /**
     * Überprüft den Vergleich mit einem anderen Objekttyp.
     */
    @Test
    public void testEqualsDifferentType() {

        assertFalse(transfer.equals("Überweisung"));
    }

    /**
     * Überprüft den Vergleich einer Überweisung mit sich selbst.
     */
    @Test
    public void testEqualsSameObject() {

        assertTrue(transfer.equals(transfer));
    }

    /**
     * Überprüft die textuelle Darstellung einer Überweisung.
     */
    @Test
    public void testToString() {

        String result = transfer.toString();

        assertTrue(result.contains("16.11.2026"));
        assertTrue(result.contains("150"));
        assertTrue(result.contains("Überweisung"));
        assertTrue(result.contains("Adam"));
        assertTrue(result.contains("Eva"));
    }

    /**
     * Überprüft, dass gleiche Überweisungen
     * denselben Hashcode besitzen.
     */
    @Test
    public void testHashCode() {

        Transfer other = new Transfer(transfer);

        assertEquals(
                transfer.hashCode(),
                other.hashCode()
        );
    }
}