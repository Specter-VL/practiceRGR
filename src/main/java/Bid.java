import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Bid {
    private final Lot lot;
    private final Bidder bidder;
    private final BigDecimal amount;
    private final LocalDateTime timestamp;

    public Bid(Lot lot, Bidder bidder, BigDecimal amount) {
        if (lot == null) {
            throw new IllegalArgumentException("Лот не может быть null");
        }
        if (bidder == null) {
            throw new IllegalArgumentException("Участник не может быть null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма ставки должна быть положительной");
        }

        this.lot = lot;
        this.bidder = bidder;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    public Lot getLot() {
        return lot;
    }

    public Bidder getBidder() {
        return bidder;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}