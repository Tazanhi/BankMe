package bank;


/**
 * Beschreibt die Berechnung des Betrags einer Banktransaktion.
 */
public interface CalculateBill {

    /**
     * Berechnet den Betrag unter Berücksichtigung möglicher Gebühren.
     * Der gespeicherte Betrag bleibt unverändert.
     *
     * @return der berechnete Betrag
     */
     double calculate();


}
