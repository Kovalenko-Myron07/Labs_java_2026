import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CircularQueue<E> {
    private static class Cell<E> {
        E value;
        Cell<E> link;
    }

    private Cell<E> readPointer;  
    private Cell<E> writePointer; 

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    public CircularQueue(int maxElements) {
        if (maxElements <= 0) {
            throw new IllegalArgumentException("Місткість буфера має бути додатною");
        }

        Cell<E> startCell = new Cell<>();
        Cell<E> cursor = startCell;
        for (int i = 0; i < maxElements; i++) {
            cursor.link = new Cell<>();
            cursor = cursor.link;
        }
        cursor.link = startCell; 

        this.readPointer = startCell;
        this.writePointer = startCell;
    }

    public void pushItem(E element) throws InterruptedException {
        lock.lock();
        try {
            while (writePointer.link == readPointer) {
                notFull.await(); 
            }
            writePointer.value = element;
            writePointer = writePointer.link;
            notEmpty.signal(); 
        } finally {
            lock.unlock();
        }
    }

    public E popItem() throws InterruptedException {
        lock.lock();
        try {
            while (readPointer == writePointer) {
                notEmpty.await();
            }
            E result = readPointer.value;
            readPointer.value = null;
            readPointer = readPointer.link;
            notFull.signal(); 
            return result;
        } finally {
            lock.unlock();
        }
    }
}
