package store;

import model.Prescription;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * The counter's waiting list: prescriptions are served strictly in the order
 * they were handed in.
 *
 * Name: Aikaterini Balanika
 * ID: 277271
 * Personalization Row Number: 1
 */
public class WaitingList {

    // the prescriptions waiting, oldest at the front
    private final Queue<Prescription> queue = new ArrayDeque<>();

    // create an empty waiting list
    public WaitingList(){

    }

    /**
     * Adds a prescription to the back of the line.
     *
     * @param prescription the prescription handed in; must not be null
     * @throws IllegalArgumentException if prescription is null
     */
    public void join(Prescription prescription) {
        if (prescription == null) {
            throw new IllegalArgumentException("There is no prescription to add.");
        }
        queue.offer(prescription);
    }

    /**
     * Removes and returns the prescription at the front.
     * poll() returns null when the queue is empty, instead of throwing.
     *
     * @return the next prescription, or null if nobody is waiting
     */
    public Prescription serveNext() {
        return queue.poll();
    }

    /**
     * Looks at the prescription at the front without removing it.
     *
     * @return the next prescription, or null if nobody is waiting
     */
    public Prescription peekNext() {
        return queue.peek();
    }

    /**
     * Returns whether nobody is waiting.
     *
     * @return true if the queue is empty
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    /**
     * Returns how many prescriptions are waiting.
     *
     * @return the number waiting
     */
    public int size() {
        return queue.size();
    }

     /**
     * Empties the waiting list, like when a different file is opened.
     */
    public void clear() {
        queue.clear();
    }

    /**
     * Returns a copy of the waiting prescriptions, front first, so the window can
     * show them. It is a copy, so changing it cannot change the real queue.
     *
     * @return a new list in arrival order
     */
    public List<Prescription> getAll() {
        return new ArrayList<>(queue);
    }
}
