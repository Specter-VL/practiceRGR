import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Lot {
    private final int id;
    private final BigDecimal startPrice;
    private BigDecimal currentMaxBid;
    private final List<Bid> bids;

    public Lot(int id, BigDecimal startPrice) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID лота должен быть положительным");
        }
        if (startPrice == null || startPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Начальная цена должна быть положительной");
        }

        this.id = id;
        this.startPrice = startPrice;
        this.currentMaxBid = startPrice;
        this.bids = new ArrayList<>();
    }

    public synchronized boolean placeBid(Bid bid) {
        if (bid == null || bid.getLot() != this) {
            return false;
        }
        if (bid.getAmount().compareTo(currentMaxBid) <= 0) {
            return false;
        }

        bids.add(bid);
        currentMaxBid = bid.getAmount();
        return true;
    }

    public int getId() {
        return id;
    }

    public BigDecimal getStartPrice() {
        return startPrice;
    }

    public synchronized BigDecimal getCurrentMaxBid() {
        return currentMaxBid;
    }

    public synchronized List<Bid> getBidHistory() {
        return new ArrayList<>(bids);
    }

    public synchronized Bidder getWinner() {
        if (bids.isEmpty()) {
            return null;
        }
        return bids.get(bids.size() - 1).getBidder();
    }
}