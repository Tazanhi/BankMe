package bank;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testklasse zur Überprüfung der Klasse Payment.
 *
 * @see Payment
 */
public class PaymentTest {

    /**
     * Payment-Objekt für die Tests.
     */
    private Payment payment;

    /**
     * Initialisiert ein neues Payment-Objekt vor jeder Testmethode.
     */
    @BeforeEach
    public void setUp() {

        payment = new Payment(
                "16.11.2026",
                1000,
                "Einzahlung",
                0.05,
                0.10
        );
    }

    /**
     * Überprüft den Konstruktor mit allen Attributen.
     */
    @Test
    public void testConstructor() {

        assertEquals("16.11.2026", payment.getDate());
        assertEquals(1000.0, payment.getAmount(), 0.0001);
        assertEquals("Einzahlung", payment.getDescription());
        assertEquals(0.05, payment.getIncomingInterest(), 0.0001);
        assertEquals(0.10, payment.getOutgoingInterest(), 0.0001);
    }

    /**
     * Überprüft den Konstruktor mit drei Parametern.
     */
    @Test
    public void testConstructorWithThreeParameters() {

        Payment p = new Payment(
                "16.11.2026",
                500,
                "Einzahlung"
        );

        assertEquals("16.11.2026", p.getDate());
        assertEquals(500.0, p.getAmount(), 0.0001);
        assertEquals("Einzahlung", p.getDescription());
        assertEquals(0.0, p.getIncomingInterest(), 0.0001);
        assertEquals(0.0, p.getOutgoingInterest(), 0.0001);
    }

    /**
     * Überprüft, ob der Kopierkonstruktor alle Attribute
     * korrekt übernimmt.
     */
    @Test
    public void testCopyConstructor() {

        Payment copy = new Payment(payment);

        assertEquals(payment.getDate(), copy.getDate());

        assertEquals(
                payment.getAmount(),
                copy.getAmount(),
                0.0001
        );

        assertEquals(
                payment.getDescription(),
                copy.getDescription()
        );

        assertEquals(
                payment.getIncomingInterest(),
                copy.getIncomingInterest(),
                0.0001
        );

        assertEquals(
                payment.getOutgoingInterest(),
                copy.getOutgoingInterest(),
                0.0001
        );

        assertNotSame(payment, copy);
    }

    /**
     * Überprüft die Berechnung von Einzahlungen und
     * Auszahlungen mit unterschiedlichen Beträgen.
     *
     * @param amount Betrag der Zahlung
     * @param expected erwartetes Berechnungsergebnis
     */
    @ParameterizedTest
    @CsvSource({
            "1000, 950",
            "500, 475",
            "-200, -220",
            "-100, -110",
            "0, 0"
    })
    public void testCalculate(double amount, double expected) {

        payment.setAmount(amount);

        assertEquals(
                expected,
                payment.calculate(),
                0.0001
        );
    }

    /**
     * Überprüft, dass ungültige Gebührensätze für
     * Einzahlungen nicht übernommen werden.
     *
     * @param interest ungültiger Gebührensatz
     */
    @ParameterizedTest
    @ValueSource(doubles = {-0.1, 1.5, 2.0})
    public void testInvalidIncomingInterest(double interest) {

        payment.setIncomingInterest(interest);

        assertEquals(
                0.05,
                payment.getIncomingInterest(),
                0.0001
        );
    }

    /**
     * Überprüft, dass ungültige Gebührensätze für
     * Auszahlungen nicht übernommen werden.
     *
     * @param interest ungültiger Gebührensatz
     */
    @ParameterizedTest
    @ValueSource(doubles = {-0.1, 1.5, 2.0})
    public void testInvalidOutgoingInterest(double interest) {

        payment.setOutgoingInterest(interest);

        assertEquals(
                0.10,
                payment.getOutgoingInterest(),
                0.0001
        );
    }

    /**
     * Überprüft die Gleichheit zweier Payment-Objekte
     * mit identischen Attributen.
     */
    @Test
    public void testEquals() {

        Payment other = new Payment(
                "16.11.2026",
                1000,
                "Einzahlung",
                0.05,
                0.10
        );

        assertEquals(payment, other);
    }

    /**
     * Überprüft, dass Zahlungen mit unterschiedlichen
     * Beträgen nicht gleich sind.
     */
    @Test
    public void testNotEquals() {

        Payment other = new Payment(payment);

        other.setAmount(500.0);

        assertNotEquals(payment, other);
    }

    /**
     * Überprüft den Vergleich zweier Zahlungen mit
     * unterschiedlichen Gebührensätzen für Einzahlungen.
     */
    @Test
    public void testEqualsDifferentIncomingInterest() {

        Payment other = new Payment(payment);

        other.setIncomingInterest(0.15);

        assertNotEquals(payment, other);
    }

    /**
     * Überprüft den Vergleich zweier Zahlungen mit
     * unterschiedlichen Gebührensätzen für Auszahlungen.
     */
    @Test
    public void testEqualsDifferentOutgoingInterest() {

        Payment other = new Payment(payment);

        other.setOutgoingInterest(0.20);

        assertNotEquals(payment, other);
    }

    /**
     * Überprüft den Vergleich mit null.
     */
    @Test
    public void testEqualsNull() {

        assertFalse(payment.equals(null));
    }

    /**
     * Überprüft den Vergleich mit einem anderen Objekttyp.
     */
    @Test
    public void testEqualsDifferentType() {

        assertFalse(payment.equals("Einzahlung"));
    }

    /**
     * Überprüft den Vergleich einer Zahlung mit sich selbst.
     */
    @Test
    public void testEqualsSameObject() {

        assertTrue(payment.equals(payment));
    }

    /**
     * Überprüft die textuelle Darstellung eines Payment-Objekts.
     */
    @Test
    public void testToString() {

        String result = payment.toString();

        assertTrue(result.contains("16.11.2026"));
        assertTrue(result.contains("950.0"));
        assertTrue(result.contains("Einzahlung"));
        assertTrue(result.contains("0.05"));
        assertTrue(result.contains("0.1"));
    }

    /**
     * Überprüft, dass gleiche Payment-Objekte
     * denselben Hashcode besitzen.
     */
    @Test
    public void testHashCode() {

        Payment other = new Payment(payment);

        assertEquals(
                payment.hashCode(),
                other.hashCode()
        );
    }
}