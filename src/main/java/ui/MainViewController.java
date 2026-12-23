package ui;

import bank.exceptions.AccountAlreadyExistsException;
import bank.exceptions.AccountDoesNotExistException;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;

import java.io.IOException;
import java.util.Optional;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import bank.Transaction;

/**
 * Controller für die Hauptansicht der Bank.
 * Verwaltet die Anzeige, Erstellung, Auswahl
 * und Löschung von Konten.
 */
public class MainViewController extends BaseController {

    @FXML private Label budgetIcon, profileLabel;
    @FXML private Label totalBalance, accountCount, changeLabel, spentLabel, comparison, topCategory, savings, budgetStatus;
    @FXML private AreaChart<String, Number> balanceChart;
    @FXML private PieChart spendingChart;
    @FXML private ListView<DashboardEntry> recentTransactions;
    @FXML private ListView<String> accountListView;
    @FXML private ComboBox<String> balancePeriod, spendingPeriod;
    @FXML private javafx.scene.layout.VBox legend;
    private final ObservableList<String> accounts = FXCollections.observableArrayList();
    private final List<DashboardEntry> entries = new ArrayList<>();
    private boolean hidden;
    private double total;
    private static final String[] COLORS = {"#b8a0f5", "#d8c9fa", "#8270b0", "#a69ac5", "#e8e2f1", "#c4b5e8", "#74638e", "#ddd6e7"};
    private record DashboardEntry(String account, Transaction transaction, LocalDate date) {}
    private String money(double value) { return String.format(Locale.GERMANY, "%,.2f €", value); }
    private String category(DashboardEntry e) { return Categories.resolve(e.transaction()); }
    @FXML private void initialize() {
        accountListView.setItems(accounts);
        accountListView.setCellFactory(v -> new ListCell<>() {
            @Override protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty); setText(null); setGraphic(null);
                if (!empty && name != null) setGraphic(row("▤", name, "Available balance", money(getBank().getAccountBalance(name)), "", false));
            }
        });
        accountListView.setOnMouseClicked(e -> { if(e.getClickCount()==2 && accountListView.getSelectionModel().getSelectedItem()!=null) selectAccount(); });
        recentTransactions.setCellFactory(v -> new ListCell<>() {
            @Override protected void updateItem(DashboardEntry e, boolean empty) {
                super.updateItem(e, empty); setText(null); setGraphic(null);
                if (!empty && e != null) setGraphic(transactionRow(e));
            }
        });
        recentTransactions.setOnMouseClicked(e -> { if(e.getClickCount()==2) details(recentTransactions.getSelectionModel().getSelectedItem()); });
        balancePeriod.getItems().addAll("This Week", "This Month", "Last Month", "This Year"); balancePeriod.setValue("This Month");
        spendingPeriod.getItems().addAll("This Month", "Last Month", "This Year"); spendingPeriod.setValue("This Month");
    }
    private javafx.scene.layout.HBox row(String icon, String title, String subtitle, String amount, String date, boolean positive) {
        Label badge = new Label(icon); badge.getStyleClass().add("account-icon");
        Label name = new Label(title); name.getStyleClass().add("row-title");
        Label sub = new Label(subtitle); sub.getStyleClass().add("muted");
        var left = new javafx.scene.layout.VBox(2,name,sub);
        var gap = new javafx.scene.layout.Region(); javafx.scene.layout.HBox.setHgrow(gap, javafx.scene.layout.Priority.ALWAYS);
        Label value = new Label(amount); value.getStyleClass().add(positive?"positive":"row-title");
        Label day = new Label(date); day.getStyleClass().add("muted");
        var right = new javafx.scene.layout.VBox(2,value,day); right.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        var box = new javafx.scene.layout.HBox(7,badge,left,gap,right); box.setAlignment(javafx.geometry.Pos.CENTER_LEFT); return box;
    }
    private javafx.scene.layout.HBox transactionRow(DashboardEntry e) {
        double amount=e.transaction().calculate(); String cat=category(e);
        var result = row(Categories.icon(cat,e.transaction().getDescription()),e.transaction().getDescription(),cat+" · "+e.account(),(amount>0?"+":"")+money(amount),e.transaction().getDate(),amount>0);
        result.getChildren().get(0).setStyle("-fx-background-color: "+Categories.color(cat)+"33; -fx-font-size: 17px; -fx-font-family: 'Segoe UI Emoji';");
        return result;
    }
    public void refreshAccounts() {
        profileLabel.setText("●  "+java.util.prefs.Preferences.userNodeForPackage(MainViewController.class).get("profile","BankMe User"));
        accounts.setAll(getBank().getAllAccounts().stream().sorted().toList()); accountListView.refresh();
        entries.clear(); total=0;
        for(String name:accounts) { total+=getBank().getAccountBalance(name); for(Transaction t:getBank().getTransactions(name)) {
            LocalDate date=null; try { date=LocalDate.parse(t.getDate(),DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT)); } catch(java.time.DateTimeException ignored) {}
            entries.add(new DashboardEntry(name,t,date));
        }}
        entries.sort(Comparator.comparing(DashboardEntry::date,Comparator.nullsLast(Comparator.reverseOrder())));
        recentTransactions.getItems().setAll(entries.stream().limit(5).toList()); accountCount.setText(accounts.size()+" accounts");
        refreshCharts();
    }
    private LocalDate start(String period,LocalDate now) { return switch(period) {case "This Week" -> now.with(java.time.DayOfWeek.MONDAY); case "Last Month" -> now.minusMonths(1).withDayOfMonth(1); case "This Year" -> now.withDayOfYear(1); default -> now.withDayOfMonth(1);}; }
    private LocalDate end(String period,LocalDate now) { return "Last Month".equals(period)?now.withDayOfMonth(1).minusDays(1):now; }
    private boolean within(DashboardEntry e,LocalDate a,LocalDate b) { return e.date()!=null&&!e.date().isBefore(a)&&!e.date().isAfter(b); }
    private double balanceAt(LocalDate d) { return entries.stream().filter(e->e.date()!=null&&!e.date().isAfter(d)).mapToDouble(e->e.transaction().calculate()).sum(); }
    private double expenses(LocalDate a,LocalDate b) { return entries.stream().filter(e->within(e,a,b)).mapToDouble(e->Math.max(0,-e.transaction().calculate())).sum(); }
    private double net(LocalDate a,LocalDate b) { return entries.stream().filter(e->within(e,a,b)).mapToDouble(e->e.transaction().calculate()).sum(); }
    private String comparison(double current,double previous) { return previous==0?"No comparable baseline":String.format(Locale.ENGLISH,"%+.1f%% vs previous period",100*(current-previous)/Math.abs(previous)); }
    @FXML private void toggleBalance() { hidden=!hidden; refreshCharts(); }
    @FXML private void refreshCharts() {
        if(application==null || balancePeriod.getValue()==null || spendingPeriod.getValue()==null) return;
        LocalDate now=LocalDate.now(), a=start(balancePeriod.getValue(),now), b=end(balancePeriod.getValue(),now);
        totalBalance.setText(hidden?"••••••":money(total));
        changeLabel.setText(hidden?"Balance hidden":comparison(balanceAt(b),balanceAt(a.minusDays(1))));
        var series=new XYChart.Series<String,Number>();
        TreeSet<LocalDate> dates=new TreeSet<>(); dates.add(a); dates.add(b); for(var e:entries) if(within(e,a,b)) dates.add(e.date());
        for(var d:dates) { var point=new XYChart.Data<String,Number>(d.format(DateTimeFormatter.ofPattern("dd MMM",Locale.ENGLISH)),balanceAt(d)); series.getData().add(point); point.nodeProperty().addListener((obs,old,node)->{if(node!=null) Tooltip.install(node,new Tooltip(d+" · "+money(point.getYValue().doubleValue())));}); }
        balanceChart.getData().clear(); if(!hidden) balanceChart.getData().add(series); balanceChart.setVisible(!hidden);
        a=start(spendingPeriod.getValue(),now); b=end(spendingPeriod.getValue(),now);
        Map<String,Double> groups=new TreeMap<>(); for(var e:entries) if(within(e,a,b)&&e.transaction().calculate()<0) groups.merge(category(e),-e.transaction().calculate(),Double::sum);
        double spent=groups.values().stream().mapToDouble(Double::doubleValue).sum(); spentLabel.setText(money(spent)); legend.getChildren().clear(); spendingChart.getData().clear();
        int i=0; for(var g:groups.entrySet()) { String color=Categories.color(g.getKey()); var slice=new PieChart.Data(g.getKey(),g.getValue()); spendingChart.getData().add(slice); slice.nodeProperty().addListener((o,old,node)->{if(node!=null) {node.setStyle("-fx-pie-color: "+color); node.setOnMouseClicked(ev->showEntries(g.getKey()));}}); if(slice.getNode()!=null) {slice.getNode().setStyle("-fx-pie-color: "+color); slice.getNode().setOnMouseClicked(ev->showEntries(g.getKey()));} Button line=new Button(String.format(Locale.ENGLISH,"%s  %s  %.0f%%",g.getKey(),money(g.getValue()),100*g.getValue()/spent)); line.setStyle("-fx-text-fill: #24242b; -fx-background-color: transparent; -fx-border-color: transparent transparent transparent "+color); line.setMaxWidth(Double.MAX_VALUE); line.setOnAction(ev->showEntries(g.getKey())); legend.getChildren().add(line); }
        LocalDate prevA=a.minusMonths("This Year".equals(spendingPeriod.getValue())?12:1), prevB=a.minusDays(1);
        if (!"Last Month".equals(spendingPeriod.getValue())) prevB=prevA.plusDays(java.time.temporal.ChronoUnit.DAYS.between(a,b)).isBefore(prevB)?prevA.plusDays(java.time.temporal.ChronoUnit.DAYS.between(a,b)):prevB;
        double previous=expenses(prevA,prevB); double delta=previous==0?0:100*(spent-previous)/previous;
        String period="This Year".equals(spendingPeriod.getValue())?"last year":"the previous month";
        comparison.setText(previous==0?"No comparable spending data yet.":Math.abs(delta)<0.05?"Your spending remains unchanged compared to "+period+".\nKeep monitoring your expenses.":String.format(Locale.ENGLISH,"You're spending %.1f%% %s than %s.\n%s",Math.abs(delta),delta<0?"less":"more",period,delta<0?"Great job keeping your expenses in check!":"Consider reviewing your spending habits."));
        comparison.setStyle("-fx-background-color: "+(previous==0||Math.abs(delta)<0.05?"#e5efff":delta<0?"#e0f5e9":"#fff0dc")+"; -fx-padding: 8; -fx-background-radius: 8;");
        topCategory.setText(groups.entrySet().stream().max(Map.Entry.comparingByValue()).map(g->g.getKey()+"\n"+money(g.getValue())+String.format(Locale.ENGLISH," (%.0f%%)",100*g.getValue()/spent)).orElse("No expenses"));
        LocalDate month=now.withDayOfMonth(1); double monthly=net(month,now); savings.setText(money(monthly)+"\n"+comparison(monthly,net(month.minusMonths(1),month.minusDays(1))));
        double budget=java.util.prefs.Preferences.userNodeForPackage(MainViewController.class).getDouble("monthlyBudget",950); double actual=expenses(month,now); boolean over=actual>budget, near=!over&&actual>=budget*.9;
        budgetIcon.setText(over?"!":near?"⚠":"✓"); budgetIcon.setStyle("-fx-background-color: "+(over?"#ffdce0":near?"#ffebc9":"#d9f5e5")+"; -fx-text-fill: "+(over?"#a51d35":near?"#925400":"#187345"));
        budgetStatus.setText((over?"Over budget":near?"Near budget limit":"On track")+"\n"+money(actual)+" / "+money(budget)+"\n"+(over?String.format(Locale.ENGLISH,"Exceeded by %s (%.1f%%). Review your expenses.",money(actual-budget),100*(actual-budget)/budget):near?"You're approaching your monthly budget limit.":"Great job staying within your budget!"));
    }
    @FXML private void editBudget() { TextInputDialog d=new TextInputDialog(); d.setTitle("Monthly budget"); d.setHeaderText("Set your monthly spending limit (€)"); d.showAndWait().ifPresent(s->{try {double v=Double.parseDouble(s.replace(',','.')); if(!Double.isFinite(v)||v<=0) throw new NumberFormatException(); java.util.prefs.Preferences.userNodeForPackage(MainViewController.class).putDouble("monthlyBudget",v); refreshCharts();}catch(NumberFormatException e){showError("Enter a positive amount.");}}); }
    private void details(DashboardEntry e) { if(e==null)return; Alert d=new Alert(Alert.AlertType.INFORMATION); d.setTitle("Transaction details"); d.setHeaderText(e.transaction().getDescription()); d.setContentText(e.account()+"\n"+category(e)+"\n"+money(e.transaction().calculate())+"\n"+e.transaction().getDate()); d.showAndWait(); }
    private void showEntries(String cat) { Dialog<ButtonType> d=new Dialog<>(); d.setTitle(cat==null?"Transactions":cat); d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE); ListView<DashboardEntry> list=new ListView<>(); list.setPrefSize(490,400); list.getItems().setAll(entries.stream().filter(e->cat==null||category(e).equals(cat)&&e.transaction().calculate()<0&&within(e,start(spendingPeriod.getValue(),LocalDate.now()),end(spendingPeriod.getValue(),LocalDate.now()))).toList()); list.setCellFactory(v->new ListCell<>(){protected void updateItem(DashboardEntry e,boolean empty){super.updateItem(e,empty);setText(null);setGraphic(empty||e==null?null:transactionRow(e));}}); list.setOnMouseClicked(ev->{if(ev.getClickCount()==2)details(list.getSelectionModel().getSelectedItem());}); d.getDialogPane().setContent(list); d.showAndWait(); }
    @FXML private void focusTransactions(){showEntries(null);}
    @FXML private void focusAccounts(){ ChoiceDialog<String> d=new ChoiceDialog<>(accounts.isEmpty()?null:accounts.get(0),accounts); d.setTitle("Accounts"); d.setHeaderText("Choose an account to open"); d.showAndWait().ifPresent(n->{accountListView.getSelectionModel().select(n);selectAccount();}); }
    private void openFeature(String name){try{application.showFeature(name);}catch(IOException e){showError(e.getMessage());}}
    @FXML private void showInsights(){openFeature("Insights");}
    @FXML private void openCards(){openFeature("Cards");}
    @FXML private void openInvestments(){openFeature("Investments");}
    @FXML private void openBills(){openFeature("Bills");}
    @FXML private void openSettings(){openFeature("Settings");}
    @FXML private void openSupport(){openFeature("Support");}
    @FXML private void newTransaction(){openTransaction("Payment");}
    @FXML private void sendMoney(){openTransaction("Transfer");}
    @FXML private void addMoney(){openTransaction("Deposit");}
    private void openTransaction(String mode){ if(accounts.isEmpty()){showError("Create an account first.");return;} ChoiceDialog<String> d=new ChoiceDialog<>(accounts.get(0),accounts);d.setTitle("Choose account");d.showAndWait().ifPresent(n->{try{application.showAccountView(n,mode);}catch(IOException e){showError(e.getMessage());}}); }

    /**
     * Erstellt ein neues Konto über einen Eingabedialog.
     */
    @FXML
    private void createAccount() {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("New account");
        dialog.setHeaderText("Create a bank account");
        dialog.setContentText("Account name:");
//recupere le texte saisi par lutilisateur
        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {

            String account = result.get().trim();

            if (account.isEmpty()) {

                showError("Der Kontoname darf nicht leer sein.");
                return;
            }

            if (!account.matches("[\\p{L}\\p{N} _-]+")) {

                showError("Der Kontoname enthält ungültige Zeichen.");
                return;
            }

            try {

                getBank().createAccount(account);

                refreshAccounts();

            } catch (AccountAlreadyExistsException | IOException e) {

                showError(e.getMessage());
            }
        }
    }

    /**
     * Öffnet die Ansicht des ausgewählten Kontos.
     */
    @FXML
    private void selectAccount() {

        String account = accountListView
                .getSelectionModel()
                .getSelectedItem();

        if (account == null) {

            showError("Bitte wählen Sie ein Konto aus.");
            return;
        }

        try {

            application.showAccountView(account);

        } catch (IOException e) {

            showError(e.getMessage());
        }
    }

    /**
     * Löscht das ausgewählte Konto nach einer Bestätigung.
     */
    @FXML
    private void deleteAccount() {

        String account = accountListView
                .getSelectionModel()
                .getSelectedItem();

        if (account == null) {

            showError("Bitte wählen Sie ein Konto aus.");
            return;
        }

        boolean confirmed = showConfirmation(
                "Möchten Sie das Konto " + account
                        + " wirklich löschen?"
        );

        if (confirmed) {

            try {

                getBank().deleteAccount(account);

                refreshAccounts();

            } catch (AccountDoesNotExistException | IOException e) {

                showError(e.getMessage());
            }
        }
    }
}