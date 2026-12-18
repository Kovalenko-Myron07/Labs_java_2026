import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

public class StringReflectionTask {

    public static void main(String[] args) throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        String presetText = "Original Java String";
        String presetUpdate = "Mutated via Reflection!";

        System.out.println(">>> Тест 1: Строковий літерал");
        printSnapshot("До модифікації", presetText);

        if (overwriteInternalValue(presetText, presetUpdate)) {
            printSnapshot("Після модифікації", presetText);
            System.out.println("Перевірка пулу рядків: " + "Original Java String");
        }

        System.out.println("\n>>> Тест 2: Введення з клавіатури");
        System.out.print("Введіть базовий рядок: ");
        String userText = console.readLine();

        System.out.print("Введіть новий текст для підміни: ");
        String userUpdate = console.readLine();

        printSnapshot("До модифікації", userText);

        if (overwriteInternalValue(userText, userUpdate)) {
            printSnapshot("Після модифікації", userText);
        }
    }

    private static void printSnapshot(String label, String value) {
        System.out.printf("%s: \"%s\" [identityHash=%d]%n",
                label, value, System.identityHashCode(value));
    }

    private static boolean overwriteInternalValue(String target, String updated) {
        if (target == null || updated == null) {
            return false;
        }
        try {
            Field backingField = String.class.getDeclaredField("value");
            backingField.setAccessible(true);

            Object currentStorage = backingField.get(target);

            if (currentStorage instanceof char[]) {
                backingField.set(target, updated.toCharArray());
                return true;
            }

            if (currentStorage instanceof byte[]) {
                Field encodingField = String.class.getDeclaredField("coder");
                encodingField.setAccessible(true);

                backingField.set(target, backingField.get(updated));
                encodingField.setByte(target, encodingField.getByte(updated));
                return true;
            }
            return false;
        } catch (ReflectiveOperationException ex) {
            System.err.println("Не вдалося змінити поле value: " + ex.getMessage());
            return false;
        }
    }
}
