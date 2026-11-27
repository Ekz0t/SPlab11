import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Scanner;

public class FileSignature {
    private enum Format {
        MP3(0x49, 0x44, 0x33),
        PNG(0x89, 0x50, 0x4E),
        GIF(0x47, 0x49, 0x46),
        JPG(0xFF, 0xD8, 0xFF);

        private final byte[] signature;

        Format(int first, int second, int third) {
            signature = new byte[]{(byte) first, (byte) second, (byte) third};
        }

        boolean matches(byte[] header) {
            return Arrays.equals(header, signature);
        }
    }

    private static String identify(Path file) throws IOException {
        try (InputStream input = Files.newInputStream(file)) {
            byte[] header = input.readNBytes(3);
            for (Format format : Format.values()) {
                if (format.matches(header)) {
                    return format.name();
                }
            }
            return "неизвестен";
        }
    }

    public static void main(String[] args) {
        try (Scanner console = new Scanner(System.in, StandardCharsets.UTF_8)) {
            System.out.print("Путь к файлу: ");
            if (!console.hasNextLine()) return;

            String text = console.nextLine().trim();
            if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
                text = text.substring(1, text.length() - 1);
            }
            if (text.isBlank()) {
                System.out.println("Путь не указан.");
                return;
            }

            System.out.println("Формат: " + identify(Path.of(text)));
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Ошибка чтения: " + ex.getMessage());
        }
    }
}
