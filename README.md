<img src="src/main/resources/ui/bankme-logo.png" alt="BankMe logo" width="72">

# BankMe

BankMe is a desktop banking simulator built with Java and JavaFX. The dashboard brings your accounts together so you can check your total balance, review individual transactions, and see how much of your monthly budget goes to each spending category.

You can also manage a virtual debit card, track recurring bills, and explore how changes in a fund’s unit price affect a simulated portfolio.

BankMe runs locally with fictional data. It does not connect to a bank or move real money.

## Run BankMe

Install **JDK 17 or later** and **Apache Maven**. Clone or download the repository, then open a terminal in the directory containing [pom.xml](pom.xml). Check which JDK Maven is using and launch the application.

```bash
mvn -version
mvn javafx:run
```

Maven needs an internet connection to download any dependencies that are not already cached, including JavaFX 22.

If you use IntelliJ IDEA, open the directory as a Maven project, select the project JDK, and run **Maven → Plugins → javafx → javafx:run**.

## Try your first deposit

The sample accounts **Everyday**, **Personal**, and **Savings** contain transactions dated October through December 2026. If the current month’s chart is empty, add a transaction dated today.

1. Under **Quick Actions**, select **New account** and create an account named `Travel`.
2. Select **Add money**, choose `Travel`, and enter `100` as the amount. Use today’s date and enter `First deposit` as the description. Confirm the deposit.
3. Double-click `Travel` to open the account. The balance should be **€95**.

**Why €95?** BankMe’s banking model deducts 5% from incoming payments. For a €100 deposit, [Payment.calculate()](src/main/java/bank/Payment.java) returns `100 × (1 − 0.05) = 95`. The model also adds 10% to the cost of outgoing payments.

## Explore the app

| View | What you can do |
| --- | --- |
| **Dashboard** | Track your balance over time, hide the total and its chart, review recent transactions, and filter spending by period. |
| **Accounts** | Create or delete accounts, filter transactions, and record payments or transfers. |
| **Insights** | Compare income and expenses across two months and see how spending breaks down by category. |
| **Cards** | Block or unblock a virtual card and change its spending limit. |
| **Bills** | Add recurring bills and track their status. Marking a bill as paid does not debit an account. |
| **Investments** | Simulate buying and selling fund units and see how a price change affects the portfolio. |

To change the default monthly budget of **€950**, select **Edit budget** in the dashboard’s **Insights** panel. To inspect a transaction, double-click its row under **Recent Transactions**.

## How the code works

To trace a deposit from the JavaFX form to a JSON file, start with these classes.

| File | Responsibility |
| --- | --- |
| [FxApplication.java](src/main/java/ui/FxApplication.java) | Initializes the bank and loads JavaFX views. |
| [MainViewController.java](src/main/java/ui/MainViewController.java) | Handles quick actions and updates dashboard totals and charts. |
| [AccountViewController.java](src/main/java/ui/AccountViewController.java) | Validates form input and creates the transaction. |
| [PrivateBank.java](src/main/java/bank/PrivateBank.java) | Manages accounts, applies payment rates, calculates balances, and saves transactions. |
| [TransactionSerializer.java](src/main/java/bank/TransactionSerializer.java) | Uses Gson to convert transaction objects to and from JSON while preserving their types. |

The [FXML files](src/main/resources/ui/) define the screen layouts. [dashboard.css](src/main/resources/ui/styles/dashboard.css) controls their appearance. [Categories.java](src/main/java/ui/Categories.java) defines category names, colors, and icons. When a transaction has no category, it suggests one based on the transaction details.

## Local data and simulation limits

BankMe saves transactions in a separate JSON file for each account under [BankData/BankMe](BankData/BankMe/). Changes persist after you close the app. Back up this folder before experimenting if you want to restore the original sample data later. BankMe stores the budget, theme, and some simulation settings separately using Java Preferences.

A transfer creates an entry only in the selected account. BankMe does not automatically create a matching entry in a second account. Charts include recorded transfers and payments adjusted by the model’s rates. The balance chart excludes transactions with invalid dates.

The interface is primarily in English. Some validation messages are in German.

## Run the tests

From the repository root, run the Maven build and test suite.

```bash
mvn clean verify
```

The [JUnit 5 tests](src/test/java/bank/) cover payments, transfers, and account management. To check the JavaFX interface manually, follow [Try your first deposit](#try-your-first-deposit).

## Author

**Tazanhi Kana Dongmo**  
Computer Science student at FH Aachen
