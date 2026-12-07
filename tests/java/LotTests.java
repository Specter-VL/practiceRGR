import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class LotTests {

    // Проверяем создание лота
    @Test
    public void shouldCreateLot() {
        Lot lot = new Lot(1, new BigDecimal("1000"));

        assertEquals(1, lot.getId());
        assertEquals(0, lot.getStartPrice().compareTo(new BigDecimal("1000")));
        assertEquals(0, lot.getCurrentMaxBid().compareTo(new BigDecimal("1000")));
    }

    // Проверяем, что ID лота должен быть положительным
    @Test
    public void shouldRejectInvalidLotId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Lot(0, new BigDecimal("1000")));
    }

    // Проверяем, что начальная цена должна быть положительной
    @Test
    public void shouldRejectInvalidStartPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> new Lot(1, BigDecimal.ZERO));

        assertThrows(IllegalArgumentException.class,
                () -> new Lot(1, new BigDecimal("-100")));
    }

    // Проверяем создание участника
    @Test
    public void shouldCreateBidder() {
        Bidder bidder = new Bidder(1, "Анна");

        assertEquals(1, bidder.id());
        assertEquals("Анна", bidder.name());
    }

    // Проверяем, что ID участника должен быть положительным
    @Test
    public void shouldRejectInvalidBidderId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bidder(0, "Анна"));
    }

    // Проверяем, что имя участника не может быть пустым
    @Test
    public void shouldRejectEmptyBidderName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bidder(1, ""));

        assertThrows(IllegalArgumentException.class,
                () -> new Bidder(1, "   "));

        assertThrows(IllegalArgumentException.class,
                () -> new Bidder(1, null));
    }

    // Проверяем создание ставки участником
    @Test
    public void shouldCreateBid() {
        Lot lot = new Lot(1, new BigDecimal("1000"));
        Bidder bidder = new Bidder(1, "Анна");

        Bid bid = bidder.makeBid(lot, new BigDecimal("1500"));

        assertNotNull(bid);
        assertEquals(lot, bid.getLot());
        assertEquals(bidder, bid.getBidder());
        assertEquals(0, bid.getAmount().compareTo(new BigDecimal("1500")));
    }

    // Проверяем успешное размещение ставки
    @Test
    public void shouldAcceptHigherBid() {
        Lot lot = new Lot(1, new BigDecimal("1000"));
        Bidder bidder = new Bidder(1, "Анна");

        Bid bid = bidder.makeBid(lot, new BigDecimal("1500"));

        assertTrue(lot.placeBid(bid));

        assertEquals(0, lot.getCurrentMaxBid().compareTo(new BigDecimal("1500")));
        assertEquals(bidder, lot.getWinner());
        assertEquals(1, lot.getBidHistory().size());
    }

    // Проверяем отклонение ставки, которая меньше текущей
    @Test
    public void shouldRejectLowerBid() {
        Lot lot = new Lot(1, new BigDecimal("1000"));
        Bidder bidder = new Bidder(1, "Анна");

        Bid bid = bidder.makeBid(lot, new BigDecimal("900"));

        assertFalse(lot.placeBid(bid));
        assertEquals(0, lot.getCurrentMaxBid().compareTo(new BigDecimal("1000")));
    }

    // Проверяем отклонение ставки, равной текущей цене
    @Test
    public void shouldRejectEqualBid() {
        Lot lot = new Lot(1, new BigDecimal("1000"));
        Bidder bidder = new Bidder(1, "Анна");

        Bid bid = bidder.makeBid(lot, new BigDecimal("1000"));

        assertFalse(lot.placeBid(bid));
    }

    // Проверяем отклонение null вместо ставки
    @Test
    public void shouldRejectNullBid() {
        Lot lot = new Lot(1, new BigDecimal("1000"));

        assertFalse(lot.placeBid(null));
    }

    // Проверяем, что победителя нет, если ставок не было
    @Test
    public void shouldHaveNoWinnerWithoutBids() {
        Lot lot = new Lot(1, new BigDecimal("1000"));

        assertNull(lot.getWinner());
    }

    // Проверяем, что победителем становится автор последней принятой ставки
    @Test
    public void shouldReturnLastBidderAsWinner() {
        Lot lot = new Lot(1, new BigDecimal("1000"));

        Bidder first = new Bidder(1, "Анна");
        Bidder second = new Bidder(2, "Борис");

        assertTrue(lot.placeBid(
                first.makeBid(lot, new BigDecimal("1500"))));

        assertTrue(lot.placeBid(
                second.makeBid(lot, new BigDecimal("2000"))));

        assertEquals(second, lot.getWinner());
        assertEquals(0, lot.getCurrentMaxBid().compareTo(new BigDecimal("2000")));
    }

    // Проверяем, что история ставок возвращается как отдельный список
    @Test
    public void shouldReturnCopyOfBidHistory() {
        Lot lot = new Lot(1, new BigDecimal("1000"));
        Bidder bidder = new Bidder(1, "Анна");

        lot.placeBid(bidder.makeBid(lot, new BigDecimal("1500")));

        var history = lot.getBidHistory();
        history.clear();

        assertEquals(1, lot.getBidHistory().size());
    }
}