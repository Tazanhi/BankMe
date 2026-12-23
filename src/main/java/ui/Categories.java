package ui;
import bank.Transaction;
import java.util.Locale;
final class Categories {
 static final String[] OPTIONS={"Food & Drinks","Groceries","Shopping","Transport","Entertainment","Housing","Education","Health","Income","Transfers","Other"};
 static String resolve(Transaction t){ if(t.getCategory()!=null&&!t.getCategory().isBlank())return t.getCategory(); return suggest(t.getDescription(),t.calculate(),t instanceof bank.Transfer); }
 static String suggest(String text,double amount,boolean transfer){String s=text==null?"":text.toLowerCase(Locale.ROOT); if(transfer)return "Transfers"; if(amount>0)return "Income"; if(s.matches(".*(netflix|spotify|cinema|entertainment).*"))return "Entertainment"; if(s.matches(".*(restaurant|starbucks|coffee|food|pizza|mensa|bakery).*"))return "Food & Drinks"; if(s.matches(".*(grocer|lidl|aldi|rewe|supermarket).*"))return "Groceries"; if(s.matches(".*(amazon|shopping|zara).*"))return "Shopping"; if(s.matches(".*(uber|transport|bahn|fuel|ticket).*"))return "Transport"; if(s.matches(".*(rent|housing|miete).*"))return "Housing"; if(s.matches(".*(university|semester|book|campus).*"))return "Education"; if(s.matches(".*(pharmacy|health|doctor).*"))return "Health";return "Other"; }
 static String color(String c){return switch(c){case "Food & Drinks"->"#E8A15B";case "Groceries"->"#56B99A";case "Shopping"->"#E38FAE";case "Transport"->"#679FD9";case "Entertainment"->"#A58CDE";case "Housing"->"#C7A47D";case "Education"->"#55B9C1";case "Health"->"#E77E82";case "Income"->"#51AD75";case "Transfers"->"#8192B6";default->"#A5A9B4";};}
 static String icon(String c,String text){return switch(c){case "Food & Drinks"->"🍔";case "Groceries"->"🛒";case "Shopping"->"🛍";case "Transport"->"🚆";case "Entertainment"->"🎬";case "Housing"->"🏠";case "Health"->"💊";case "Education"->"📚";case "Income"->"💰";case "Transfers"->"↔";default->"📦";};}
}
