import java.util.Arrays;
import java.util.Scanner;

public class MinUniqueCharsWord {

    public static String[] findWordWithMinUniqueChars(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new String[0];
        }

        String[] words = input.trim().split("\\s+");

        String resultWord = words[0];
        int minUniqueCount = countUniqueChars(words[0]);

        for (int i = 1; i < words.length; i++) {
            int currentUniqueCount = countUniqueChars(words[i]);
            if (currentUniqueCount < minUniqueCount) {
                minUniqueCount = currentUniqueCount;
                resultWord = words[i];
            }
        }

        return new String[]{resultWord};
    }

    private static int countUniqueChars(String word) {
        return (int) word.chars().distinct().count();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("Введіть рядок зі словами: ");
        String text = scanner.nextLine(); 
        
        String[] result = findWordWithMinUniqueChars(text);
        System.out.println("Результат: " + Arrays.toString(result));
        
        scanner.close();
    }
}