package hospital.app;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.StdOut;

public class Main {
    public static void main(String[] args) {
        MinPQ<Integer> pq = new MinPQ<>();
        pq.insert(5);
        pq.insert(1);
        pq.insert(3);
        StdOut.println("algs4 calisiyor! En kucuk: " + pq.delMin());
    }
}