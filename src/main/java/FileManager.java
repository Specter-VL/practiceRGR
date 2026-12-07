import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileManager {
    private static final Logger LOGGER =
            Logger.getLogger(FileManager.class.getName());

    public static List<Lot> readLots(String fileName) {
        List<Lot> lots = new ArrayList<>();
        Set<Integer> usedIds = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(fileName), StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    String[] parts = line.split(";", -1);

                    if (parts.length != 2) {
                        throw new IllegalArgumentException("Неверный формат строки");
                    }

                    int id = Integer.parseInt(parts[0].trim());
                    BigDecimal price = new BigDecimal(parts[1].trim());

                    if (!usedIds.add(id)) {
                        throw new IllegalArgumentException("Повторяющийся ID лота");
                    }

                    lots.add(new Lot(id, price));

                } catch (RuntimeException e) {
                    LOGGER.warning("Файл " + fileName
                            + ", строка " + lineNumber + ": " + e.getMessage());
                }
            }

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE,
                    "Ошибка чтения файла лотов: " + fileName, e);
        }

        return lots;
    }

    public static List<Bidder> readBidders(String fileName) {
        List<Bidder> bidders = new ArrayList<>();
        Set<Integer> usedIds = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(fileName), StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    String[] parts = line.split(";", 2);

                    if (parts.length != 2) {
                        throw new IllegalArgumentException("Неверный формат строки");
                    }

                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();

                    if (!usedIds.add(id)) {
                        throw new IllegalArgumentException(
                                "Повторяющийся ID участника");
                    }

                    bidders.add(new Bidder(id, name));

                } catch (RuntimeException e) {
                    LOGGER.warning("Файл " + fileName
                            + ", строка " + lineNumber + ": " + e.getMessage());
                }
            }

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE,
                    "Ошибка чтения файла участников: " + fileName, e);
        }

        return bidders;
    }

    public static void saveResults(AuctionService service, String fileName) {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of(fileName), StandardCharsets.UTF_8)) {

            for (Lot lot : service.getAllLots()) {
                writer.write("Лот №" + lot.getId());
                writer.newLine();

                writer.write("Начальная цена: " + lot.getStartPrice());
                writer.newLine();

                writer.write("Максимальная ставка: " + lot.getCurrentMaxBid());
                writer.newLine();

                Bidder winner = lot.getWinner();

                if (winner == null) {
                    writer.write("Победитель: отсутствует");
                } else {
                    writer.write("Победитель: " + winner.name()
                            + " (ID: " + winner.id() + ")");
                }

                writer.newLine();
                writer.write("История ставок:");
                writer.newLine();

                for (Bid bid : lot.getBidHistory()) {
                    writer.write(
                            bid.getBidder().name()
                                    + " (ID: " + bid.getBidder().id() + ")"
                                    + " — " + bid.getAmount()
                                    + " — " + bid.getTimestamp().format(formatter)
                    );
                    writer.newLine();
                }

                writer.newLine();
            }

            LOGGER.info("Результаты сохранены в файл " + fileName);

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE,
                    "Ошибка сохранения результатов", e);
        }
    }
}