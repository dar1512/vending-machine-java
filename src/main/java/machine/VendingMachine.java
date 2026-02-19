package machine;

import interfaces.UserActions;
import interfaces.AdminActions;
import model.*;
import exceptions.*;

import java.util.*;

public class VendingMachine implements UserActions, AdminActions {

    // CONFIGURATION (cannot change after creation)
    private final int MAX_STOCK_PER_ITEM = 10;

    // DATA
    private Map<String, Item> items = new HashMap<>();
    private Map<String, Integer> stock = new HashMap<>();

    private List<Coin> machineCoins = new ArrayList<>();
    private List<Coin> userCoins = new ArrayList<>();
    private List<Coin> returnBucket = new ArrayList<>();

    private MachineState state = MachineState.IDLE;
    private String selectedCode = null;


    public MachineState getState() {
        return state;
    }

    // SCREEN DISPLAY
    private void display(String msg) {
        System.out.println("[SCREEN] " + msg);
    }

    // USER BALANCE
    public int userBalance() {
        return userCoins.stream().mapToInt(Coin::getValue).sum();
    }


    // ================= USER ACTIONS =================

    @Override
    public void insertCoin(Coin coin) {
        userCoins.add(coin);
        state = MachineState.HAS_MONEY;
        display("Coin inserted: " + coin + " | Balance: " + userBalance() + "p");
    }


    @Override
    public void selectItem(String code) {
        if (!items.containsKey(code)) {
            throw new IllegalArgumentException("Invalid code");
        }
        selectedCode = code;
        state = MachineState.ITEM_SELECTED;
        display("Selected: " + items.get(code).getName());
    }

    @Override
    public Item purchaseItem() throws InsufficientFundsException, OutOfStockException {

        if (selectedCode == null)
            throw new RuntimeException("No item selected");

        Item item = items.get(selectedCode);

        if (stock.getOrDefault(selectedCode, 0) <= 0)
            throw new OutOfStockException("Out of stock");

        int balance = userBalance();

        if (balance < item.getPrice())
            throw new InsufficientFundsException("Insufficient funds");

        // Deduct stock
        stock.put(selectedCode, stock.get(selectedCode) - 1);

        // Transfer coins to machine
        machineCoins.addAll(userCoins);

        // Calculate change
        int change = balance - item.getPrice();
        userCoins.clear();

        if (change > 0)
            returnChange(change);

        state = MachineState.DISPENSING;
        display("Dispensing " + item.getName());

        selectedCode = null;
        state = MachineState.IDLE;

        return item;
    }

    @Override
    public void requestRefund() {

        int refundAmount = userBalance();

        if (refundAmount == 0) {
            display("No money to refund.");
            return;
        }

        returnBucket.addAll(userCoins);
        userCoins.clear();
        selectedCode = null;
        state = MachineState.IDLE;

        display("Refund issued: " + refundAmount + "p. Please collect your coins.");
    }


    @Override
    public List<Coin> getReturnCoins() {
        List<Coin> coins = new ArrayList<>(returnBucket);
        returnBucket.clear();
        return coins;
    }


    // ================= ADMIN ACTIONS =================

    @Override
    public void stockItem(Item item) {

        String code = item.getCode();

        // If item already exists
        if (items.containsKey(code)) {

            Item existing = items.get(code);

            // Ensure same details (prevent corruption)
            if (!existing.getName().equals(item.getName()) ||
                    existing.getPrice() != item.getPrice()) {

                display("Error: Code already exists with different item details.");
                return;
            }

            // Check capacity
            if (stock.get(code) >= MAX_STOCK_PER_ITEM) {
                display("Stock Full for " + existing.getName());
                return;
            }

            stock.put(code, stock.get(code) + 1);
            display("Added to existing stock: " + existing.getName());
            return;
        }

        // New item
        items.put(code, item);
        stock.put(code, 1);
        display("New item added: " + item.getName());
    }

    public Item getItemByCode(String code) {
        return items.get(code);
    }



    @Override
    public void depositCoins(List<Coin> coins) {
        machineCoins.addAll(coins);
        display("Admin deposited coins");
    }

    @Override
    public List<Coin> withdrawCoins() {
        List<Coin> coins = new ArrayList<>(machineCoins);
        machineCoins.clear();
        display("Admin withdrew all coins");
        return coins;
    }

    // ================= EXTRA SUPPORT =================

    public int getStock(String code) {
        return stock.getOrDefault(code, 0);
    }

    private void returnChange(int amount) {
        display("Returning change: " + amount + "p");

        // SIMPLE LOGIC – just add 1 pound coins if possible
        while (amount >= 100) {
            returnBucket.add(Coin.ONE_POUND);
            amount -= 100;
        }
        while (amount >= 50) {
            returnBucket.add(Coin.FIFTY_PENCE);
            amount -= 50;
        }
        while (amount >= 10) {
            returnBucket.add(Coin.TEN_PENCE);
            amount -= 10;
        }
        while (amount > 0) {
            returnBucket.add(Coin.ONE_PENCE);
            amount -= 1;
        }
    }


    public void displayItems() {
        display("Available Items:");

        for (String code : items.keySet()) {
            Item item = items.get(code);
            int qty = stock.getOrDefault(code, 0);

            if (qty > 0) {
                System.out.println(
                        "Code: " + code +
                                " | Name: " + item.getName() +
                                " | Price: " + item.getPrice() + "p" +
                                " | Stock: " + qty
                );
            }
        }
    }

    public boolean itemExists(String code) {
        return items.containsKey(code);
    }

    public int getCurrentStock(String code) {
        return stock.getOrDefault(code, 0);
    }

    public int getMaxStockPerItem() {
        return MAX_STOCK_PER_ITEM;
    }

}
