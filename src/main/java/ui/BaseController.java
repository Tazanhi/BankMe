package ui;

import bank.PrivateBank;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;

import java.util.Optional;

/**
 * Basisklasse für die Controller der Anwendung.
 * Enthält gemeinsame Funktionen für die Ansichten.
 */
public abstract class BaseController {

    protected FxApplication application;

    /**
     * Setzt die zugehörige JavaFX-Anwendung.
     *
     * @param application JavaFX-Anwendung
     */
    public void setApplication(FxApplication application) {

        this.application = application;
    }

    /**
     * Gibt die gemeinsam verwendete Bank zurück.
     *
     * @return Bank-Objekt
     */
    protected PrivateBank getBank() {

        return application.getBank();
    }

    /**
     * Zeigt eine Fehlermeldung an.
     *
     * @param message Fehlermeldung
     */
    protected void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    /**
     * Zeigt einen Bestätigungsdialog mit Ja und Nein an.
     *
     * @param message Bestätigungsfrage
     * @return true, wenn der Benutzer Ja auswählt
     */
    protected boolean showConfirmation(String message) {

        ButtonType yes = new ButtonType(
                "Ja", ButtonBar.ButtonData.YES
        );

        ButtonType no = new ButtonType(
                "Nein", ButtonBar.ButtonData.NO
        );

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                message,
                yes,
                no
        );

        alert.setTitle("Bestätigung");
        alert.setHeaderText(null);

        Optional<ButtonType> result = alert.showAndWait();

        return result.isPresent() && result.get() == yes;
    }
}