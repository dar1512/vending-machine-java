import machine.VendingMachine;
import model.*;
import auth.AuthService;

import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        VendingMachine vm = new VendingMachine();
        AuthService auth = new AuthService();

        // Initial Items
        vm.stockItem(Drink.builder().name("Coke").code("0001").price(200).build());
        vm.stockItem(Drink.builder().name("Pepsi").code("0002").price(300).build());
        vm.stockItem(Snack.builder().name("Chocolate").code("0003").price(250).build());
        vm.stockItem(Snack.builder().name("Peanut").code("0004").price(300).build());

        while(true){
            System.out.println("\n=== VENDING MACHINE ===");
            System.out.println("1 USER");
            System.out.println("2 ADMIN");
            System.out.println("3 EXIT");

            int role = getValidatedInt(sc, 1, 3);


            if(role==1) userMenu(vm, sc);
            if(role==2) adminLogin(vm, sc, auth);
            if(role==3) return;
        }
    }

    // USER FLOW
    private static void userMenu(VendingMachine vm, Scanner sc){
        while(true){
            System.out.println("\n--- USER MENU ---");
            System.out.println("1 Insert Coin");
            System.out.println("2 Select Item");
            System.out.println("3 Purchase");
            System.out.println("4 Refund");
            System.out.println("5 Balance");
            System.out.println("6 Back");

            int ch = getValidatedInt(sc, 1, 6);

            try{
                switch(ch){
                    case 1:
                        insertCoinFlow(vm, sc);
                        break;

                    case 2:
                        System.out.println("You can only get one item at a time. If already selected an item comeback after dispensing or refund.");
                        vm.displayItems();
                        System.out.print("Enter Code: ");
                        vm.selectItem(sc.next());
                        break;

                    case 3:
                        vm.purchaseItem();
                        break;

                    case 4:
                        vm.requestRefund();
                        break;

                    case 5:
                        System.out.println("Current balance: "+ vm.userBalance());
                        break;
                    case 6:
                        return;
                }
            }catch(Exception e){
                System.out.println("ERROR: "+e.getMessage());
            }
        }
    }

    // ADMIN LOGIN
    private static void adminLogin(VendingMachine vm, Scanner sc, AuthService auth){
        System.out.print("Username: ");
        String u=sc.next();
        System.out.print("Password: ");
        String p=sc.next();

        if(auth.login(u,p)){
            adminMenu(vm, sc);
        }else{
            System.out.println("Invalid Login");
        }
    }

    // ADMIN FLOW
    private static void adminMenu(VendingMachine vm, Scanner sc){
        while(true){
            System.out.println("\n--- ADMIN PANEL ---");
            System.out.println("1 Add Stock");
            System.out.println("2 Add Coins");
            System.out.println("3 Withdraw Coins");
            System.out.println("4 Back");

            int ch=getValidatedInt(sc, 1, 4);

            switch(ch){
                case 1:
                    addNewItem(vm, sc);
                    break;

                case 2:
                    adminDepositCoins(vm, sc);
                    break;

                case 3:
                    vm.withdrawCoins();
                    break;

                case 4:
                    return;
            }
        }
    }
    private static void addNewItem(VendingMachine vm, Scanner sc) {

        sc.nextLine();

        System.out.print("Enter 4-digit Code: ");
        String code = sc.nextLine();

        if (!code.matches("\\d{4}")) {
            System.out.println("Invalid code. Must be 4 digits.");
            return;
        }

        // ===== CASE 1: ITEM EXISTS =====
        if (vm.itemExists(code)) {

            int currentStock = vm.getCurrentStock(code);
            int maxStock = vm.getMaxStockPerItem();

            System.out.println("Item already exists.");
            System.out.println("Current Stock: " + currentStock);
            System.out.println("Max Allowed: " + maxStock);

            int maxAddable = maxStock - currentStock;

            if (maxAddable <= 0) {
                System.out.println("Stock already full.");
                return;
            }

            System.out.println("Enter quantity to add (Max " + maxAddable + "): ");
            int quantity = getValidatedInt(sc, 1, maxAddable);

            for (int i = 0; i < quantity; i++) {
                vm.stockItem(vm.getItemByCode(code));
            }

            return;
        }

        // ===== CASE 2: NEW ITEM =====

        System.out.println("Select Item Type:");
        System.out.println("1. Drink");
        System.out.println("2. Snack");

        int type = getValidatedInt(sc, 1, 2);
        sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Price (in pence): ");
        int price = getValidatedPrice(sc);

        int maxStock = vm.getMaxStockPerItem();

        System.out.println("Enter quantity (Max " + maxStock + "): ");
        int quantity = getValidatedInt(sc, 1, maxStock);

        Item item;

        if (type == 1) {
            item = Drink.builder().name(name).code(code).price(price).build();

        } else {
            item = Snack.builder().name(name).code(code).price(price).build();
        }

        for (int i = 0; i < quantity; i++) {
            vm.stockItem(item);
        }
    }


    private static void adminDepositCoins(VendingMachine vm, Scanner sc) {

        while (true) {

            System.out.println("Select coin denomination to deposit:");

            for (Coin coin : Coin.values()) {
                System.out.println(coin.getValue() + "p");
            }

            int value = getValidatedInt(sc,1,200);

            Coin selectedCoin = Coin.fromValue(value);

            if (selectedCoin == null) {
                System.out.println("Invalid denomination.");
                continue;
            }

            System.out.print("Enter quantity: ");
            int quantity = getValidatedPositive(sc);

            List<Coin> coinsToAdd = new ArrayList<>();

            for (int i = 0; i < quantity; i++) {
                coinsToAdd.add(selectedCoin);
            }

            vm.depositCoins(coinsToAdd);

            System.out.println("Coins added successfully.");

            System.out.println("Add more coins? (1 = Yes, 2 = No)");
            int again = getValidatedInt(sc, 1, 2);

            if (again == 2)
                break;
        }
    }

    private static void insertCoinFlow(VendingMachine vm, Scanner sc) {

        System.out.println("Insert coin (in pence):");

        for (Coin coin : Coin.values()) {
            System.out.println(coin.getValue() + "p");
        }

        while (true) {

            int value = getValidatedInt(sc, 1, 200);

            Coin selectedCoin = Coin.fromValue(value);

            if (selectedCoin != null) {
                vm.insertCoin(selectedCoin);
                break;
            } else {
                System.out.println("Invalid coin. Machine does not accept this denomination.");
            }
        }
    }


    //validating int values
    private static int getValidatedInt(Scanner sc, int min, int max) {

        while (true) {
            try {
                int input = sc.nextInt();

                if (input >= min && input <= max) {
                    return input;
                } else {
                    System.out.println("Please enter a number between " + min + " and " + max);
                }

            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter numbers only.");
                sc.next();
            }
        }
    }

    //validating price
    private static int getValidatedPrice(Scanner sc) {

        while (true) {
            try {
                int price = sc.nextInt();

                if (price > 0) {
                    return price;
                } else {
                    System.out.println("Price must be greater than 0.");
                }

            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Numbers only.");
                sc.next(); // clear wrong input
            }
        }
    }

    //validating for positive value
    private static int getValidatedPositive(Scanner sc) {

        while (true) {
            try {
                int input = sc.nextInt();

                if (input > 0)
                    return input;

                System.out.println("Quantity must be greater than 0.");

            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Numbers only.");
                sc.next();
            }
        }
    }

}
