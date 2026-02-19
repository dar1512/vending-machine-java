package machine;

import model.*;
import exceptions.*;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class VendingMachineTest {

    private VendingMachine vm;

    @BeforeEach
    void setUp() {
        vm = new VendingMachine();
        vm.stockItem(Drink.builder().name("Coke").code("0001").price(200).build());
    }

    // -------------------------
    // COIN TESTS
    // -------------------------

    @Test
    void insertCoinShouldIncreaseBalance() {
        vm.insertCoin(Coin.ONE_POUND);
        assertEquals(100, vm.userBalance());
    }

    @Test
    void multipleCoinsShouldAccumulate() {
        vm.insertCoin(Coin.ONE_POUND);
        vm.insertCoin(Coin.FIFTY_PENCE);
        assertEquals(150, vm.userBalance());
    }

    // -------------------------
    // SELECTION TESTS
    // -------------------------

    @Test
    void selectingInvalidCodeShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            vm.selectItem("9999");
        });
    }

    // -------------------------
    // PURCHASE TESTS
    // -------------------------

    @Test
    void purchaseShouldSucceedWithExactAmount() throws Exception {
        vm.insertCoin(Coin.TWO_POUND);
        vm.selectItem("0001");

        Item item = vm.purchaseItem();

        assertEquals("Coke", item.getName());
        assertEquals(0, vm.getStock("0001"));
        assertEquals(0, vm.userBalance());
    }

    @Test
    void purchaseShouldThrowInsufficientFunds() {
        vm.insertCoin(Coin.ONE_POUND);
        vm.selectItem("0001");

        assertThrows(InsufficientFundsException.class, () -> {
            vm.purchaseItem();
        });
    }

    @Test
    void purchaseShouldThrowOutOfStock() throws Exception {
        // remove stock first
        vm.insertCoin(Coin.TWO_POUND);
        vm.selectItem("0001");
        vm.purchaseItem(); // stock becomes 0

        vm.insertCoin(Coin.TWO_POUND);
        vm.selectItem("0001");

        assertThrows(OutOfStockException.class, () -> {
            vm.purchaseItem();
        });
    }

    // -------------------------
    // REFUND TESTS
    // -------------------------

    @Test
    void refundShouldReturnCoinsAndResetBalance() {
        vm.insertCoin(Coin.ONE_POUND);
        vm.requestRefund();

        assertEquals(0, vm.userBalance());
        assertFalse(vm.getReturnCoins().isEmpty());
    }

}
