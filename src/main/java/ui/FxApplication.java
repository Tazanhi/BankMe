package ui;

import bank.PrivateBank;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Startklasse der JavaFX-Anwendung.
 * Verwaltet die Bank und den Wechsel zwischen den Ansichten.
 */
public class FxApplication extends Application {

    private Stage stage;
    private PrivateBank bank;

    /**
     * Startet die Anwendung und zeigt die Hauptansicht an.
     *
     * @param primaryStage Hauptfenster der Anwendung
     * @throws IOException wenn die Bank oder die Ansicht
     *                     nicht geladen werden kann
     */
    @Override
    public void start(Stage primaryStage) throws IOException {

        this.stage = primaryStage;

        bank = new PrivateBank("BankMe", 0.05, 0.10);

        stage.setTitle("BankMe");
        stage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/ui/bankme-logo.png")));
        var bounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        stage.setMinWidth(Math.min(900, bounds.getWidth()));
        stage.setMinHeight(Math.min(540, bounds.getHeight()));

        showMainView();

        stage.setWidth(Math.min(1180, bounds.getWidth()));
        stage.setHeight(Math.min(690, bounds.getHeight()));
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Zeigt die Hauptansicht mit allen Konten an.
     *
     * @throws IOException wenn die FXML-Datei nicht geladen werden kann
     */
    public void showMainView() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/MainView.fxml")
        );

        Parent root = loader.load();

        MainViewController controller = loader.getController();
// Übergibt die Anwendungsreferenz an den Controller, damit er auf die Bank zugreifen und die Ansicht wechseln kann.
        controller.setApplication(this);

        controller.refreshAccounts();

        setView(root);
    }

    /**
     * Zeigt die Ansicht eines ausgewählten Kontos an.
     *
     * @param account Name des ausgewählten Kontos
     * @throws IOException wenn die FXML-Datei nicht geladen werden kann
     */
    public void showAccountView(String account) throws IOException {
        showAccountView(account, false);
    }

    public void showAccountView(String account, boolean openDialog) throws IOException {

        showAccountView(account, openDialog ? "Payment" : null);
    }

    public void showAccountView(String account, String mode) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/AccountView.fxml")
        );

        Parent root = loader.load();

        AccountViewController controller = loader.getController();

        controller.setApplication(this);
// Übergibt das ausgewählte Konto an den Controller, um den Kontostand und die Transaktionen anzuzeigen.
        controller.setAccount(account);

        setView(root);
        if (mode != null) javafx.application.Platform.runLater(() -> controller.createTransactionForMode(mode));
    }

    /**
     * Gibt das Bank-Objekt zurück.
     *
     * @return die verwendete Bank
     */
    public void showFeature(String name) throws IOException {
        FXMLLoader loader=new FXMLLoader(getClass().getResource("/ui/"+name+"View.fxml"));
        Parent root=loader.load(); FeatureController c=loader.getController(); c.setApplication(this); c.configure(name); setView(root);
    }
    public void setDark(boolean dark){java.util.prefs.Preferences.userNodeForPackage(MainViewController.class).putBoolean("dark",dark); if(stage.getScene()!=null) applyTheme(stage.getScene().getRoot());}
    private void applyTheme(Parent root){root.getStyleClass().remove("dark"); if(java.util.prefs.Preferences.userNodeForPackage(MainViewController.class).getBoolean("dark",false))root.getStyleClass().add("dark");}
    private void setView(Parent root) {
        applyTheme(root);
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1100, 620);
            scene.getStylesheets().add(getClass().getResource("/ui/styles/dashboard.css").toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
    }

    public PrivateBank getBank() {

        return bank;
    }

    /**
     * Startet die JavaFX-Anwendung.
     *
     * @param args Kommandozeilenargumente
     */
    public static void main(String[] args) {

        launch(args);
    }
}