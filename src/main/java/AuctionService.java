import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AuctionService {
    private final List<Lot> allLots;

    public AuctionService() {
        this.allLots = new ArrayList<>();
    }

    public void addLot(Lot lot) {
        if (lot == null) {
            throw new IllegalArgumentException("Лот не может быть null");
        }
        if (findLotById(lot.getId()) != null) {
            throw new IllegalArgumentException("Лот с таким ID уже существует");
        }

        allLots.add(lot);
    }

    public boolean placeBid(Lot lot, Bidder bidder, BigDecimal amount) {
        if (lot == null || bidder == null || amount == null) {
            return false;
        }
        if (!allLots.contains(lot) || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        Bid bid = bidder.makeBid(lot, amount);
        return lot.placeBid(bid);
    }

    public Bidder getWinner(Lot lot) {
        if (lot == null || !allLots.contains(lot)) {
            return null;
        }

        return lot.getWinner();
    }

    public List<Bid> getBidHistory(Lot lot) {
        if (lot == null || !allLots.contains(lot)) {
            return new ArrayList<>();
        }

        return lot.getBidHistory();
    }

    public List<Lot> getAllLots() {
        return new ArrayList<>(allLots);
    }

    public Lot findLotById(int id) {
        for (Lot lot : allLots) {
            if (lot.getId() == id) {
                return lot;
            }
        }

        return null;
    }
}