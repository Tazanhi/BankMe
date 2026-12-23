import bank.*;
import bank.exceptions.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws IOException  {


        // 1. PrivateBank-Objekte erstellen


        PrivateBank bank1 = new PrivateBank(
                "Meine Bank", 0.05, 0.10
        );
        System.out.println("===== DESERIALISIERUNG =====");

        System.out.println(bank1.getTransactions("Adam"));

        System.out.println(bank1.getTransactions("Eva"));

        System.out.println("Kontostand Adam: "
                + bank1.getAccountBalance("Adam"));

        System.out.println("Kontostand Eva: "
                + bank1.getAccountBalance("Eva"));


        PrivateBank bank2 = new PrivateBank(
                "Meine Bank", 0.05, 0.10
        );

        PrivateBankAlt bankAlt = new PrivateBankAlt(
                "Alternative Bank", 0.05, 0.10
        );

        System.out.println("===== BANKEN =====");

        System.out.println(bank1);
        System.out.println(bankAlt);


        // 2. Konten erstellen

        try {

            bank1.createAccount("Adam");
            bank1.createAccount("Eva");

            System.out.println("\nKonten wurden erstellt.");

        } catch (AccountAlreadyExistsException e) {

            System.out.println("Fehler: " + e.getMessage());
        }



        // 3. Transaktionen erstellen


        Payment p1 = new Payment(
                "16.11.2026",
                1000,
                "Einzahlung",
                0.02,
                0.03
        );

        Payment p2 = new Payment(
                "16.11.2026",
                -200,
                "Auszahlung",
                0.02,
                0.03
        );

        OutgoingTransfer t1 = new OutgoingTransfer(
                "16.11.2026",
                150,
                "Überweisung an Eva",
                "Adam",
                "Eva"
        );

        IncomingTransfer t2 = new IncomingTransfer(
                "16.11.2026",
                150,
                "Überweisung von Adam",
                "Adam",
                "Eva"
        );


        // =========================================
        // 4. Transaktionen hinzufügen
        // =========================================

        try {

            bank1.addTransaction("Adam", p1);
            bank1.addTransaction("Adam", p2);
            bank1.addTransaction("Adam", t1);

            bank1.addTransaction("Eva", t2);

            System.out.println(
                    "\nTransaktionen wurden hinzugefügt."
            );

        } catch (TransactionAlreadyExistException
                 | AccountDoesNotExistException
                 | TransactionAttributeException e) {

            System.out.println("Fehler: " + e.getMessage());
        }


        // =========================================
        // 5. Kontostände berechnen
        // =========================================

        System.out.println("\n===== KONTOSTÄNDE =====");

        System.out.println(
                "Kontostand Adam: "
                        + bank1.getAccountBalance("Adam")
        );

        System.out.println(
                "Kontostand Eva: "
                        + bank1.getAccountBalance("Eva")
        );


        // =========================================
        // 6. Transaktionen anzeigen
        // =========================================

        System.out.println("\n===== TRANSAKTIONEN =====");

        System.out.println(
                "Transaktionen Adam: "
                        + bank1.getTransactions("Adam")
        );

        System.out.println(
                "Transaktionen Eva: "
                        + bank1.getTransactions("Eva")
        );



        // 7. Transaktionen sortieren

        System.out.println("\n===== SORTIERUNG =====");

        System.out.println(
                "Aufsteigend: "
                        + bank1.getTransactionsSorted("Adam", true)
        );

        System.out.println(
                "Absteigend: "
                        + bank1.getTransactionsSorted("Adam", false)
        );


        // =========================================
        // 8. Positive und negative Transaktionen
        // =========================================

        System.out.println("\n===== TRANSAKTIONSTYPEN =====");

        System.out.println(
                "Positive Transaktionen: "
                        + bank1.getTransactionsByType("Adam", true)
        );

        System.out.println(
                "Negative Transaktionen: "
                        + bank1.getTransactionsByType("Adam", false)
        );



        // 9. Prüfen, ob Transaktionen existieren


        System.out.println("\n===== CONTAINS =====");

        System.out.println(
                "Enthält Adam p1? "
                        + bank1.containsTransaction("Adam", p1)
        );

        System.out.println(
                "Enthält Eva p1? "
                        + bank1.containsTransaction("Eva", p1)
        );



        // 10. Transaktion entfernen


        try {

            bank1.removeTransaction("Adam", p2);

            System.out.println(
                    "\nTransaktion p2 wurde entfernt."
            );

        } catch (AccountDoesNotExistException
                 | TransactionDoesNotExistException e) {

            System.out.println("Fehler: " + e.getMessage());
        }



        // 11. equals() testen


        System.out.println("\n===== EQUALS =====");

        System.out.println(
                "bank1.equals(bank2): "
                        + bank1.equals(bank2)
        );

        // Copy-Konstruktor testen
        PrivateBank bank3 = new PrivateBank(bank1);

        System.out.println(
                "bank1.equals(bank3): "
                        + bank1.equals(bank3)
        );


        // 12. Exception: Konto existiert bereits


        System.out.println("\n===== EXCEPTION-TESTS =====");

        try {

            bank1.createAccount("Adam");

        } catch (AccountAlreadyExistsException e) {

            System.out.println(
                    "Erwartete Exception: " + e.getMessage()
            );
        }


        // 13. Exception: Konto existiert nicht


        try {

            bank1.addTransaction("Unbekannt", p1);

        } catch (TransactionAlreadyExistException
                 | AccountDoesNotExistException
                 | TransactionAttributeException e) {

            System.out.println(
                    "Erwartete Exception: " + e.getMessage()
            );
        }



        // 14. Exception: Transaktion existiert bereits

        try {

            bank1.addTransaction("Adam", p1);

        } catch (TransactionAlreadyExistException
                 | AccountDoesNotExistException
                 | TransactionAttributeException e) {

            System.out.println(
                    "Erwartete Exception: " + e.getMessage()
            );
        }


        // =========================================
        // 15. Exception: Transaktion existiert nicht
        // =========================================

        try {

            bank1.removeTransaction("Adam", p2);

        } catch (AccountDoesNotExistException
                 | TransactionDoesNotExistException e) {

            System.out.println(
                    "Erwartete Exception: " + e.getMessage()
            );
        }



        // 16. PrivateBankAlt testen


        System.out.println("\n===== PRIVATEBANKALT =====");

        try {

            bankAlt.createAccount("Adam");
            bankAlt.createAccount("Eva");

            Transfer transfer = new Transfer(
                    "16.11.2026",
                    150,
                    "Überweisung",
                    "Adam",
                    "Eva"
            );

            bankAlt.addTransaction("Adam", transfer);
            bankAlt.addTransaction("Eva", transfer);

            System.out.println(
                    "Kontostand Adam: "
                            + bankAlt.getAccountBalance("Adam")
            );

            System.out.println(
                    "Kontostand Eva: "
                            + bankAlt.getAccountBalance("Eva")
            );

        } catch (AccountAlreadyExistsException
                 | TransactionAlreadyExistException
                 | AccountDoesNotExistException
                 | TransactionAttributeException e) {

            System.out.println("Fehler: " + e.getMessage());
        }

    }
}