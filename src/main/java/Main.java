import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        AuctionService auction = new AuctionService();

        List<Lot> lots = FileManager.readLots("lots");
        List<Bidder> bidders = FileManager.readBidders("bidders");

        for (Lot lot : lots) {
            auction.addLot(lot);
        }

        Scanner scanner = new Scanner(System.in);
        AuctionSimulator simulator = new AuctionSimulator();

        System.out.println("=== СИМУЛЯТОР АУКЦИОНА ===");
        System.out.println("Загружено лотов: " + lots.size());
        System.out.println("Загружено участников: " + bidders.size());

        boolean running = true;

        while (running) {
            System.out.println("\n=== МЕНЮ ===");
            System.out.println("1. Показать лоты");
            System.out.println("2. Сделать ставку");
            System.out.println("3. История ставок");
            System.out.println("4. Победители");
            System.out.println("5. Сохранить результаты");
            System.out.println("6. Одновременные ставки участников");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        showLots(auction);
                        break;
                    case "2":
                        makeBid(scanner, auction, bidders);
                        break;
                    case "3":
                        showBidHistory(scanner, auction);
                        break;
                    case "4":
                        showWinners(auction);
                        break;
                    case "5":
                        FileManager.saveResults(auction, "auction_results.txt");
                        System.out.println("Результаты сохранены.");
                        break;
                    case "6":
                        runConcurrentAuction(scanner, auction, bidders, simulator);
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Неверный пункт меню.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: необходимо ввести корректное число.");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println("Ошибка выполнения: " + e.getMessage());
            }
        }

        FileManager.saveResults(auction, "auction_results.txt");
        scanner.close();
        System.out.println("Результаты сохранены. До свидания!");
    }

    // Вывод всех лотов
    private static void showLots(AuctionService auction) {
        System.out.println("\n=== СПИСОК ЛОТОВ ===");

        for (Lot lot : auction.getAllLots()) {
            System.out.println(
                    "Лот №" + lot.getId()
                            + " | Начальная цена: " + lot.getStartPrice()
                            + " | Текущая максимальная ставка: " + lot.getCurrentMaxBid()
            );
        }
    }

    // Размещение обычной ставки
    private static void makeBid(
            Scanner scanner,
            AuctionService auction,
            List<Bidder> bidders) {

        System.out.println("\n=== УЧАСТНИКИ ===");

        for (Bidder bidder : bidders) {
            System.out.println(bidder.id() + ". " + bidder.name());
        }

        System.out.print("Введите ID участника: ");
        int bidderId = Integer.parseInt(scanner.nextLine().trim());
        Bidder selectedBidder = findBidderById(bidders, bidderId);

        if (selectedBidder == null) {
            System.out.println("Участник не найден.");
            return;
        }

        System.out.print("Введите ID лота: ");
        int lotId = Integer.parseInt(scanner.nextLine().trim());
        Lot selectedLot = auction.findLotById(lotId);

        if (selectedLot == null) {
            System.out.println("Лот не найден.");
            return;
        }

        System.out.print("Введите сумму ставки: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

        boolean accepted = auction.placeBid(selectedLot, selectedBidder, amount);

        if (accepted) {
            System.out.println("Ставка успешно принята!");
        } else {
            System.out.println(
                    "Ставка отклонена. Она должна быть выше текущей максимальной ставки: "
                            + selectedLot.getCurrentMaxBid()
            );
        }
    }

    // Одновременные ставки нескольких участников
    private static void runConcurrentAuction(
            Scanner scanner,
            AuctionService auction,
            List<Bidder> bidders,
            AuctionSimulator simulator) {

        if (bidders.isEmpty()) {
            System.out.println("Нет доступных участников.");
            return;
        }

        System.out.println("\n=== МНОГОПОТОЧНЫЙ АУКЦИОН ===");
        System.out.print("Введите ID лота: ");

        int lotId = Integer.parseInt(scanner.nextLine().trim());
        Lot selectedLot = auction.findLotById(lotId);

        if (selectedLot == null) {
            System.out.println("Лот не найден.");
            return;
        }

        System.out.println("\nТекущая максимальная ставка: "
                + selectedLot.getCurrentMaxBid());

        System.out.println("\n=== УЧАСТНИКИ ===");

        for (Bidder bidder : bidders) {
            System.out.println(bidder.id() + ". " + bidder.name());
        }

        System.out.println("\nВведите ставки участников.");
        System.out.println("Каждый участник сможет сделать одну ставку.");

        List<AuctionSimulator.BidRequest> requests = new ArrayList<>();

        for (Bidder bidder : bidders) {
            System.out.print(
                    "Ставка участника " + bidder.name()
                            + " (ID " + bidder.id() + "): "
            );

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println("Ставка пропущена.");
                continue;
            }

            BigDecimal amount = new BigDecimal(input);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Ставка должна быть положительной. Пропуск.");
                continue;
            }

            requests.add(new AuctionSimulator.BidRequest(bidder, amount));
        }

        if (requests.isEmpty()) {
            System.out.println("Нет ставок для запуска.");
            return;
        }

        System.out.println("\nЗапускаем участников в отдельных потоках...");

        List<Boolean> results = simulator.runConcurrentBids(
                auction, selectedLot, requests
        );

        int acceptedCount = 0;
        int rejectedCount = 0;

        for (Boolean accepted : results) {
            if (accepted) {
                acceptedCount++;
            } else {
                rejectedCount++;
            }
        }

        System.out.println("\n=== РЕЗУЛЬТАТЫ МНОГОПОТОЧНОГО АУКЦИОНА ===");
        System.out.println("Всего участников: " + requests.size());
        System.out.println("Принято ставок: " + acceptedCount);
        System.out.println("Отклонено ставок: " + rejectedCount);
        System.out.println("Новая максимальная ставка: "
                + selectedLot.getCurrentMaxBid());

        Bidder winner = auction.getWinner(selectedLot);

        if (winner == null) {
            System.out.println("Победитель отсутствует.");
        } else {
            System.out.println(
                    "Текущий победитель: " + winner.name()
                            + " (ID: " + winner.id() + ")"
            );
        }

        System.out.println("\nИстория ставок обновлена.");
    }

    // Поиск участника по ID
    private static Bidder findBidderById(List<Bidder> bidders, int bidderId) {
        for (Bidder bidder : bidders) {
            if (bidder.id() == bidderId) {
                return bidder;
            }
        }

        return null;
    }

    // Вывод истории ставок
    private static void showBidHistory(Scanner scanner, AuctionService auction) {
        System.out.print("Введите ID лота: ");
        int lotId = Integer.parseInt(scanner.nextLine().trim());
        Lot lot = auction.findLotById(lotId);

        if (lot == null) {
            System.out.println("Лот не найден.");
            return;
        }

        List<Bid> history = auction.getBidHistory(lot);

        System.out.println("\n=== ИСТОРИЯ СТАВОК ===");

        if (history.isEmpty()) {
            System.out.println("Ставок пока нет.");
            return;
        }

        for (Bid bid : history) {
            System.out.println(
                    bid.getBidder().name()
                            + " (ID: " + bid.getBidder().id() + ")"
                            + " | Сумма: " + bid.getAmount()
                            + " | Время: " + bid.getTimestamp()
            );
        }
    }

    // Вывод победителей по всем лотам
    private static void showWinners(AuctionService auction) {
        System.out.println("\n=== ПОБЕДИТЕЛИ ===");

        for (Lot lot : auction.getAllLots()) {
            Bidder winner = auction.getWinner(lot);

            if (winner == null) {
                System.out.println(
                        "Лот №" + lot.getId()
                                + " — ставок нет, победитель отсутствует."
                );
            } else {
                System.out.println(
                        "Лот №" + lot.getId()
                                + " — " + winner.name()
                                + " (ID: " + winner.id() + ")"
                                + " | Ставка: " + lot.getCurrentMaxBid()
                );
            }
        }
    }
}