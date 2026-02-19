package interfaces;

import model.Coin;
import model.Item;
import java.util.List;

public interface UserActions {
    void insertCoin(Coin coin);
    void selectItem(String code);
    Item purchaseItem() throws Exception;
    void requestRefund();
    List<Coin> getReturnCoins();
}
