import java.math.BigDecimal;

public record Bidder(int id, String name) {
    public Bidder {
        if (id <= 0) {
            throw new IllegalArgumentException("ID участника должен быть положительным");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя участника не может быть пустым");
        }
    }

    public Bid makeBid(Lot lot, BigDecimal amount) {
        return new Bid(lot, this, amount);
    }
}