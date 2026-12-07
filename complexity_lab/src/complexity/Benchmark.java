package complexity;

import java.util.Locale;
import java.util.Random;

public class Benchmark {

    static final int[] SIZES_FAST = {
            1_000, 10_000, 100_000, 1_000_000, 10_000_000
    };
    static final int[] SIZES_SLOW = {
            1_000, 10_000, 100_000, 1_000_000, 10_000_000
    };

    static final int WARMUP_RUNS = 5;
    static final int MEASURE_RUNS = 7;

    static volatile Object blackhole;

    interface Measurable {
        Object run();
    }

    static double[] measure(Measurable task, int repeats) {
        for (int i = 0; i < WARMUP_RUNS; i++) blackhole = task.run();

        double[] times = new double[MEASURE_RUNS];
        for (int i = 0; i < MEASURE_RUNS; i++) {
            long start = System.nanoTime();
            for (int r = 0; r < repeats; r++) {
                blackhole = task.run();
            }
            long end = System.nanoTime();
            times[i] = (end - start) / 1_000_000.0 / repeats;
        }
        return times;
    }

    static double avg(double[] a) {
        double s = 0;
        for (double v : a) s += v;
        return s / a.length;
    }

    static String fmt(double[] a) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) {
            sb.append(String.format(Locale.US, "%.6f", a[i]));
            if (i < a.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    static void printHeader(String title) {
        System.out.println();
        System.out.println("==================================================================");
        System.out.println(title);
        System.out.println("==================================================================");
        System.out.printf("%-12s | %-10s | %-45s | %-12s%n",
                "N", "repeats", "Отдельные значения (мс)", "Среднее (мс)");
        System.out.println("------------------------------------------------------------------");
    }

    static void printRow(int n, int repeats, double[] times) {
        System.out.printf("%-12d | %-10d | %-45s | %.6f%n",
                n, repeats, fmt(times), avg(times));
    }

    static int repeatsFor(int n, boolean fastAlgorithm) {
        if (fastAlgorithm) {
            if (n <= 10_000) return 1_000_000;
            if (n <= 100_000) return 200_000;
            if (n <= 1_000_000) return 50_000;
            return 20_000;
        } else {
            if (n <= 1_000) return 10_000;
            if (n <= 10_000) return 1_000;
            if (n <= 100_000) return 100;
            if (n <= 1_000_000) return 20;
            return 3;
        }
    }

    public static void main(String[] args) {
        Random rnd = new Random(42);

        printHeader("Задание 1a. Доступ по индексу — O(1)");
        for (int n : SIZES_FAST) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int[] idx = new int[1];
            int repeats = repeatsFor(n, true);
            double[] times = measure(() -> {
                idx[0] = (idx[0] + 1) % arr.length;
                return Algorithms.accessOne(arr, idx[0]);
            }, repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 1b. N обращений по индексам — O(N)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int[] indices = new int[n];
            for (int i = 0; i < n; i++) indices[i] = rnd.nextInt(n);
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.accessAll(arr, indices), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 2. Бинарный поиск — первый элемент — O(log N)");
        for (int n : SIZES_FAST) {
            int[] arr = Algorithms.generateSorted(n, rnd);
            int target = arr[0];
            int repeats = repeatsFor(n, true);
            double[] times = measure(() -> Algorithms.binarySearch(arr, target), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 2. Бинарный поиск — случайный элемент — O(log N)");
        for (int n : SIZES_FAST) {
            int[] arr = Algorithms.generateSorted(n, rnd);
            int[] pos = {0};
            int repeats = repeatsFor(n, true);
            double[] times = measure(() -> {
                pos[0] = rnd.nextInt(arr.length);
                return Algorithms.binarySearch(arr, arr[pos[0]]);
            }, repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 2. Бинарный поиск — отсутствующий элемент — O(log N)");
        for (int n : SIZES_FAST) {
            int[] arr = Algorithms.generateSorted(n, rnd);
            int target = arr[n - 1] == Integer.MAX_VALUE ? arr[n - 1] - 1 : arr[n - 1] + 1;
            int repeats = repeatsFor(n, true);
            double[] times = measure(() -> Algorithms.binarySearch(arr, target), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 3. Линейный поиск — первый элемент (лучший) — O(1)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int target = arr[0];
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.linearSearch(arr, target), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 3. Линейный поиск — случайный элемент (средний) — O(N)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int[] pos = {0};
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> {
                pos[0] = rnd.nextInt(arr.length);
                return Algorithms.linearSearch(arr, arr[pos[0]]);
            }, repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 3. Линейный поиск — отсутствующий элемент (худший) — O(N)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int target = Integer.MIN_VALUE;
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.linearSearch(arr, target), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 4. Подсчёт элементов > target — все соответствуют — O(N)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int target = Integer.MIN_VALUE;
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.countGreater(arr, target), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 4. Подсчёт элементов > target — случайное количество — O(N)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int target = arr[rnd.nextInt(n)];
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.countGreater(arr, target), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 4. Подсчёт элементов > target — никто не соответствует — O(N)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandom(n, rnd);
            int target = Integer.MAX_VALUE;
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.countGreater(arr, target), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 5. Поиск максимума — возрастающий массив (лучший)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateAscending(n);
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.findMax(arr), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 5. Поиск максимума — случайный массив (средний)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateRandomForMax(n, rnd);
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.findMax(arr), repeats);
            printRow(n, repeats, times);
        }

        printHeader("Задание 5. Поиск максимума — убывающий массив (худший)");
        for (int n : SIZES_SLOW) {
            int[] arr = Algorithms.generateDescending(n);
            int repeats = repeatsFor(n, false);
            double[] times = measure(() -> Algorithms.findMax(arr), repeats);
            printRow(n, repeats, times);
        }
    }
}
