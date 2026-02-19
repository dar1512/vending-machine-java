package interfaces;

import model.Coin;
import model.Item;
import java.util.List;

public interface AdminActions {
    void stockItem(Item item);
    void depositCoins(List<Coin> coins);
    List<Coin> withdrawCoins();
}
