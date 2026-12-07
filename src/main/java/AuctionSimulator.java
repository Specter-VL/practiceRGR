import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class AuctionSimulator {

    public record BidRequest(Bidder bidder, BigDecimal amount) {
        public BidRequest {
            if (bidder == null) {
                throw new IllegalArgumentException("Участник не может быть null");
            }
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Сумма ставки должна быть положительной");
            }
        }
    }

    public List<Boolean> runConcurrentBids(
            AuctionService auction,
            Lot lot,
            List<BidRequest> requests) {

        if (auction == null || lot == null || requests == null) {
            throw new IllegalArgumentException("Аргументы не должны быть null");
        }
        if (requests.isEmpty()) {
            return List.of();
        }
        for (BidRequest request : requests) {
            if (request == null) {
                throw new IllegalArgumentException("Запрос ставки не должен быть null");
            }
        }

        int threadCount = requests.size();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(requests.size());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (BidRequest request : requests) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    return auction.placeBid(
                            lot,
                            request.bidder(),
                            request.amount()
                    );
                }));
            }

            ready.await();
            start.countDown();

            List<Boolean> results = new ArrayList<>();

            for (Future<Boolean> future : futures) {
                try {
                    results.add(future.get());
                } catch (ExecutionException e) {
                    throw new IllegalStateException(
                            "Ошибка при выполнении ставки",
                            e.getCause()
                    );
                }
            }

            return results;

        } catch (InterruptedException e) {
            start.countDown();
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Запуск симуляции был прерван", e
            );
        } finally {
            executor.shutdown();

            try {
                if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}