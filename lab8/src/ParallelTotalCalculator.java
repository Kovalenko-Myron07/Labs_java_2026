import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.ThreadLocalRandom;

public class ParallelTotalCalculator {

    private static final int ELEMENTS_COUNT = 1_000_000;
    private static final int BATCH_LIMIT = 50;

    public static void main(String[] args) {
        int[] numbers = new int[ELEMENTS_COUNT];
        long sequentialTotal = 0;

        for (int idx = 0; idx < ELEMENTS_COUNT; idx++) {
            int randomValue = ThreadLocalRandom.current().nextInt(1, 100);
            numbers[idx] = randomValue;
            sequentialTotal += randomValue;
        }

        try (ForkJoinPool executorPool = new ForkJoinPool()) {
            SegmentAdder mainJob = new SegmentAdder(numbers, 0, numbers.length);
            long parallelTotal = executorPool.invoke(mainJob);

            System.out.println("Паралельний підрахунок:  " + parallelTotal);
            System.out.println("Послідовний підрахунок:  " + sequentialTotal);
            System.out.println("Перевірка успішна:       " + (parallelTotal == sequentialTotal));
        }
    }

    static class SegmentAdder extends RecursiveTask<Long> {
        private final int[] data;
        private final int fromIndex;
        private final int toIndex;

        public SegmentAdder(int[] data, int fromIndex, int toIndex) {
            this.data = data;
            this.fromIndex = fromIndex;
            this.toIndex = toIndex;
        }

        @Override
        protected Long compute() {
            int span = toIndex - fromIndex;

            if (span <= BATCH_LIMIT) {
                return calculateDirectly();
            }

            int middleIndex = (fromIndex + toIndex) >>> 1;
            SegmentAdder firstHalf = new SegmentAdder(data, fromIndex, middleIndex);
            SegmentAdder secondHalf = new SegmentAdder(data, middleIndex, toIndex);

            invokeAll(firstHalf, secondHalf);

            return firstHalf.join() + secondHalf.join();
        }

        private long calculateDirectly() {
            long partialSum = 0;
            for (int i = fromIndex; i < toIndex; i++) {
                partialSum += data[i];
            }
            return partialSum;
        }
    }
}