import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class CipherI18nApp {

    private static final Logger APP_LOG = Logger.getLogger(CipherI18nApp.class.getName());
    private static final String BUNDLE_PATH = "resources.location.messages";
    private static final String LOG_FILE = "execution.log";
    private static final int DEFAULT_MASK = 42;

    private static Locale activeLocale = Locale.forLanguageTag("uk");
    private static ResourceBundle texts;

    public static void main(String[] args) {
        configureLogging();
        reloadMessages(activeLocale);

        APP_LOG.config("Ініціалізація параметрів завершена (CONFIG — не потрапить ані в консоль, ані у файл).");
        APP_LOG.info("Старт консольного додатку (INFO — запишеться лише у файл).");

        try (Scanner reader = new Scanner(System.in, StandardCharsets.UTF_8)) {
            runMenuLoop(reader);
        }
    }

    private static void configureLogging() {
        try {
            APP_LOG.setUseParentHandlers(false);
            APP_LOG.setLevel(Level.CONFIG);

            ConsoleHandler stderrHandler = new ConsoleHandler();
            stderrHandler.setLevel(Level.SEVERE);
            stderrHandler.setFormatter(new SimpleFormatter());
            APP_LOG.addHandler(stderrHandler);

            FileHandler diskHandler = new FileHandler(LOG_FILE, true);
            diskHandler.setLevel(Level.INFO);
            diskHandler.setEncoding(StandardCharsets.UTF_8.name());
            diskHandler.setFormatter(new SimpleFormatter());
            APP_LOG.addHandler(diskHandler);
        } catch (IOException ex) {
            System.err.println("Помилка налаштування файлового логу: " + ex.getMessage());
        }
    }

    private static void reloadMessages(Locale locale) {
        texts = ResourceBundle.getBundle(BUNDLE_PATH, locale);
        APP_LOG.info("Активовано локаль: " + locale.getLanguage());
    }

    private static void runMenuLoop(Scanner reader) {
        String command;
        do {
            displayMenu();
            command = reader.nextLine().trim();

            switch (command) {
                case "1" -> executeXorTransform(reader, "encode");
                case "2" -> executeXorTransform(reader, "decode");
                case "3" -> switchLanguage(reader);
                case "0" -> {
                    APP_LOG.info("Штатне завершення сеансу користувачем.");
                    System.out.println(texts.getString("ui.bye"));
                }
                default -> {
                   
                    APP_LOG.warning("Некоректна команда меню: " + command);
                    System.out.println(texts.getString("ui.err.action"));
                }
            }
        } while (!"0".equals(command));
    }

    private static void displayMenu() {
        System.out.println(texts.getString("ui.header"));
        System.out.println(texts.getString("ui.opt.encode"));
        System.out.println(texts.getString("ui.opt.decode"));
        System.out.println(texts.getString("ui.opt.lang"));
        System.out.println(texts.getString("ui.opt.quit"));
        System.out.print(texts.getString("ui.ask.action"));
    }

    private static void switchLanguage(Scanner reader) {
        System.out.print(texts.getString("ui.lang.prompt"));
        String pick = reader.nextLine().trim();

        if ("1".equals(pick)) {
            activeLocale = Locale.forLanguageTag("uk");
        } else if ("2".equals(pick)) {
            activeLocale = Locale.ENGLISH;
        } else {
            APP_LOG.warning("Невірний вибір мови: " + pick);
            System.out.println(texts.getString("ui.err.action"));
            return;
        }

        reloadMessages(activeLocale);
        System.out.println(texts.getString("ui.lang.updated"));
    }

    private static void executeXorTransform(Scanner reader, String mode) {
        System.out.print(texts.getString("io.src"));
        String srcPath = reader.nextLine().trim();

        System.out.print(texts.getString("io.dst"));
        String dstPath = reader.nextLine().trim();

        int mask = readMaskKey(reader);
        APP_LOG.info("Запуск операції '" + mode + "' для файлу: " + srcPath);

        long processedBytes = 0;
        try (InputStream in = new BufferedInputStream(new FileInputStream(srcPath));
             OutputStream out = new BufferedOutputStream(new FileOutputStream(dstPath))) {

            int currentByte;
            while ((currentByte = in.read()) != -1) {
                out.write(currentByte ^ mask);
                processedBytes++;
            }

            System.out.println(MessageFormat.format(texts.getString("io.done"), processedBytes, dstPath));
            APP_LOG.info("Успішно оброблено " + processedBytes + " байт -> " + dstPath);

        } catch (IOException ex) {
            APP_LOG.log(Level.SEVERE, "Помилка обробки файлу: " + srcPath, ex);
            System.out.println(MessageFormat.format(texts.getString("io.fail"), ex.getMessage()));
        }
    }

    private static int readMaskKey(Scanner reader) {
        System.out.print(texts.getString("io.mask"));
        String raw = reader.nextLine().trim();
        try {
            int value = Integer.parseInt(raw);
            if (value >= 1 && value <= 255) {
                return value;
            }
        } catch (NumberFormatException ignored) {
        }
        APP_LOG.warning("Некоректний ключ '" + raw + "', підставлено " + DEFAULT_MASK);
        System.out.println(MessageFormat.format(texts.getString("io.badkey"), DEFAULT_MASK));
        return DEFAULT_MASK;
    }
}
