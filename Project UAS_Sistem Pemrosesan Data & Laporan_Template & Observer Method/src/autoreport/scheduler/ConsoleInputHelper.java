package autoreport.scheduler;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public final class ConsoleInputHelper {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private ConsoleInputHelper() {}

    public static boolean askYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("sub") || input.equals("subscribe")) return true;
            if (input.equals("n") || input.equals("unsub") || input.equals("unsubscribe")) return false;
            System.out.println("[Validasi] Ketik 'y' atau 'n'.");
        }
    }

    public static int askPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val > 0) return val;
            } catch (NumberFormatException ignored) {}
            System.out.println("[Validasi] Masukkan angka bulat > 0.");
        }
    }

    public static LocalTime askTime(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalTime.parse(scanner.nextLine().trim(), TIME_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("[Validasi] Gunakan format 24 jam HH:mm (contoh 11:30).");
            }
        }
    }
}