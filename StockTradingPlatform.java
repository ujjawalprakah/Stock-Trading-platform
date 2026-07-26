
import java.io.*;
import java.util.*;

public class StockTradingPlatform {

    static class Stock {
        private String symbol;
        private double price;
        public Stock(String symbol, double price) {
            this.symbol = symbol; this.price = price;
        }
        public String getSymbol() { return symbol;}
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
        public String toString() { return symbol + " : $" + price; }
    }

    static class Transaction {
        String type; Stock stock; int quantity;
        public Transaction(String type, Stock stock, int quantity) {
            this.type = type; this.stock = stock; this.quantity = quantity;
        }
        public String toString() {
            return type + " " + quantity + " of " + stock.getSymbol() + " @ $" + stock.getPrice();
        }
    }

    static class Portfolio {
        Map<String,Integer> holdings = new HashMap<>();
        List<Transaction> history = new ArrayList<>();

        void addTransaction(Transaction t) {
            history.add(t);
            int qty = holdings.getOrDefault(t.stock.getSymbol(),0);
            if(t.type.equals("BUY")) holdings.put(t.stock.getSymbol(), qty+t.quantity);
            else holdings.put(t.stock.getSymbol(), qty-t.quantity);
        }

        void showHoldings() {
            System.out.println("Portfolio Holdings:");
            for(String s: holdings.keySet()) System.out.println(s+" : "+holdings.get(s));
        }
        void showHistory() {
            System.out.println("Transaction History:");
            for(Transaction t: history) System.out.println(t);
        }

        // Save portfolio
        void save(String filename,double balance) {
            try(PrintWriter pw=new PrintWriter(new FileWriter(filename))) {
                pw.println(balance);
                for(String s: holdings.keySet()) pw.println(s+","+holdings.get(s));
                System.out.println("💾 Saved portfolio to "+filename);
            } catch(Exception e){ System.out.println("Error saving: "+e); }
        }

        // Load portfolio
        double load(String filename) {
            double balance=10000; // default
            try(BufferedReader br=new BufferedReader(new FileReader(filename))) {
                balance=Double.parseDouble(br.readLine());
                String line;
                while((line=br.readLine())!=null){
                    String[] p=line.split(",");
                    holdings.put(p[0],Integer.parseInt(p[1]));
                }
                System.out.println("📂 Loaded portfolio from "+filename);
            } catch(Exception e){ System.out.println("No saved file, starting fresh."); }
            return balance;
        }
    }

    static class User {
        String name; double balance; Portfolio portfolio=new Portfolio();
        User(String name,double balance){ this.name=name; this.balance=balance; }

        void buy(Stock s,int qty){
            double cost=s.getPrice()*qty;
            if(balance>=cost){ balance-=cost; portfolio.addTransaction(new Transaction("BUY",s,qty)); }
            else System.out.println("❌ Not enough balance!");
        }
        void sell(Stock s,int qty){
            balance+=s.getPrice()*qty; portfolio.addTransaction(new Transaction("SELL",s,qty));
        }
        void show(){ portfolio.showHoldings(); portfolio.showHistory(); System.out.println("Balance: $"+balance); }
        void save(String f){
             portfolio.save(f,balance);
            }
        void load(String f){
             balance=portfolio.load(f); 
            }
    }

    static class Market {
        List<Stock> stocks=new ArrayList<>();
        Market(){ stocks.add(new Stock("AAPL",150)); stocks.add(new Stock("GOOG",2800)); stocks.add(new Stock("TSLA",700)); }
        void show(){ System.out.println("📈 Market Data:"); for(Stock s:stocks) System.out.println(s); }
        Stock get(String sym){ for(Stock s:stocks) if(s.getSymbol().equals(sym)) return s; return null; }
    }

    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);
        Market m=new Market();
        User u=new User("Ujjawal",10000);
        u.load("portfolio.txt");

        while(true){
            System.out.println("\n--- Stock Trading ---\n1.View Market\n2.Buy\n3.Sell\n4.View Portfolio\n5.Save & Exit");
            int ch=sc.nextInt();
            switch(ch){
                case 1: m.show(); break;
                case 2: System.out.print("Symbol: "); String s1=sc.next(); System.out.print("Qty: "); int q1=sc.nextInt();
                        Stock st1=m.get(s1); if(st1!=null) u.buy(st1,q1); else System.out.println("Not found"); break;
                case 3: System.out.print("Symbol: "); String s2=sc.next(); System.out.print("Qty: "); int q2=sc.nextInt();
                        Stock st2=m.get(s2); if(st2!=null) u.sell(st2,q2); else System.out.println("Not found"); break;
                case 4: u.show(); break;
                case 5: u.save("portfolio.txt"); System.exit(0);
            }
        }
    }
}
