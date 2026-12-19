package hospital.ds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * OWN IMPLEMENTATION (not from algs4).
 * Array-based binary min-heap priority queue ordered by a Comparator.
 * The "smallest" element according to the comparator is always at the root.
 *
 * Complexity:
 *   insert, delMin : O(log N)
 *   peek, size     : O(1)
 *   space          : O(N)
 */
public class BinaryHeapPQ<T> {

    private T[] heap;          // heap[1..n], index 0 is unused
    private int n;             // number of elements
    private final Comparator<T> comparator;

    @SuppressWarnings("unchecked")
    public BinaryHeapPQ(Comparator<T> comparator) {
        if (comparator == null)
            throw new IllegalArgumentException("Comparator cannot be null.");
        this.comparator = comparator;
        this.heap = (T[]) new Object[2];
        this.n = 0;
    }

    public boolean isEmpty() { return n == 0; }

    public int size() { return n; }

    /** Returns the highest-priority element without removing it. */
    public T peek() {
        if (isEmpty()) throw new NoSuchElementException("Priority queue is empty.");
        return heap[1];
    }

    /** Adds an element: put it at the end, then swim it up. O(log N) */
    public void insert(T item) {
        if (item == null) throw new IllegalArgumentException("Cannot insert null.");
        if (n == heap.length - 1) resize(2 * heap.length);
        heap[++n] = item;
        swim(n);
    }

    /** Removes and returns the highest-priority element. O(log N) */
    public T delMin() {
        if (isEmpty()) throw new NoSuchElementException("Priority queue is empty.");
        T min = heap[1];
        swap(1, n);
        heap[n--] = null;          // avoid loitering
        sink(1);
        if (n > 0 && n == (heap.length - 1) / 4) resize(heap.length / 2);
        return min;
    }

    /** Returns all elements in priority order without changing this queue. O(N log N) */
    public List<T> toSortedList() {
        BinaryHeapPQ<T> copy = new BinaryHeapPQ<>(comparator);
        for (int i = 1; i <= n; i++) copy.insert(heap[i]);
        List<T> result = new ArrayList<>(n);
        while (!copy.isEmpty()) result.add(copy.delMin());
        return result;
    }

    // ---------- heap helper methods ----------

    /** Moves element k up while it is smaller than its parent. */
    private void swim(int k) {
        while (k > 1 && greater(k / 2, k)) {
            swap(k / 2, k);
            k = k / 2;
        }
    }

    /** Moves element k down while it is larger than its smaller child. */
    private void sink(int k) {
        while (2 * k <= n) {
            int j = 2 * k;                         // left child
            if (j < n && greater(j, j + 1)) j++;   // pick the smaller child
            if (!greater(k, j)) break;
            swap(k, j);
            k = j;
        }
    }

    private boolean greater(int i, int j) {
        return comparator.compare(heap[i], heap[j]) > 0;
    }

    private void swap(int i, int j) {
        T tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    @SuppressWarnings("unchecked")
    private void resize(int capacity) {
        T[] temp = (T[]) new Object[capacity];
        for (int i = 1; i <= n; i++) temp[i] = heap[i];
        heap = temp;
    }
}