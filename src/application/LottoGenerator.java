package application;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LottoGenerator {

    // SecureRandom is used instead of java.util.Random or Math.random()
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static List<Integer> generate(int min, int max, int quantity) {
        int available = max - min + 1;
        if (min < 0 || max > 100 || min > max || quantity <= 0 || quantity > available) {
            throw new IllegalArgumentException("Invalid draw settings.");
        }

        // A Set guarantees the numbers are unique within this draw
        Set<Integer> unique = new HashSet<>();
        while (unique.size() < quantity) {
            unique.add(SECURE_RANDOM.nextInt(available) + min);
        }

        List<Integer> sorted = new ArrayList<>(unique);
        Collections.sort(sorted); // ascending order
        return sorted;
    }

    public static String format(List<Integer> numbers) {
        return numbers.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }
}