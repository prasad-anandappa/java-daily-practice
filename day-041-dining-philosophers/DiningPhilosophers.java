import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Day 041 — Dining Philosophers (LeetCode 1226, hard concurrency).
 *
 * Five philosophers sit around a table with five forks. Each philosopher
 * needs BOTH adjacent forks to eat; a fork can be held by only one
 * philosopher at a time. The naive "grab left, then grab right" deadlocks:
 * all five can pick up their left fork and wait forever on the right.
 *
 * Approach: a "waiter" semaphore with 4 permits. At most four philosophers
 * may sit down to eat at once, so at least one seated philosopher always
 * finds both forks free — the circular-wait condition of deadlock is broken
 * structurally, not by luck or timeouts. Forks themselves are ReentrantLocks
 * (mutual exclusion). Philosopher 0..4 takes fork i as left, fork (i+1)%5
 * as right.
 *
 * Deadlock-freedom proof sketch: with <= 4 seated philosophers and 5 forks,
 * the seated set cannot cover all forks with left-fork holds alone — some
 * seated philosopher holds at most one fork, and the fork it still needs is
 * either free or held by a philosopher that will release it. So progress is
 * always possible; the semaphore guarantees the premise.
 */
public class DiningPhilosophers {

    private static final int PHILOSOPHERS = 5;

    private final ReentrantLock[] forks = new ReentrantLock[PHILOSOPHERS];
    /** At most 4 philosophers seated at once — breaks circular wait. */
    private final Semaphore waiter = new Semaphore(PHILOSOPHERS - 1, true);

    public DiningPhilosophers() {
        for (int i = 0; i < PHILOSOPHERS; i++) {
            forks[i] = new ReentrantLock();
        }
    }

    /**
     * One dining round for one philosopher. The Runnable arguments are the
     * philosopher's own actions (as in the LeetCode statement); the table
     * supplies only the synchronisation.
     */
    public void wantsToEat(int philosopher,
                           Runnable pickLeftFork,
                           Runnable pickRightFork,
                           Runnable eat,
                           Runnable putLeftFork,
                           Runnable putRightFork) throws InterruptedException {
        int left = philosopher;
        int right = (philosopher + 1) % PHILOSOPHERS;
        waiter.acquire();
        try {
            forks[left].lock();
            try {
                forks[right].lock();
                try {
                    pickLeftFork.run();
                    pickRightFork.run();
                    eat.run();
                    // Put the forks down while still holding the locks: the
                    // ownership record must clear before any other philosopher
                    // can acquire the fork, or the harness would see a
                    // double-held fork that never really happened.
                    putRightFork.run();
                    putLeftFork.run();
                } finally {
                    forks[right].unlock();
                }
            } finally {
                forks[left].unlock();
            }
        } finally {
            waiter.release();
        }
    }

    // ------------------------------------------------------------------
    // Test harness: 5 philosopher threads, each eating MEALS times.
    // The action Runnables enforce the invariants at runtime:
    //  - a fork is never picked up while another philosopher holds it
    //  - a philosopher eats only while holding BOTH of its forks
    //  - a fork is only put down by the philosopher holding it
    // ------------------------------------------------------------------

    private static final AtomicReference<Integer>[] forkOwner = new AtomicReference[PHILOSOPHERS];
    private static final AtomicInteger[] mealsEaten = new AtomicInteger[PHILOSOPHERS];

    static {
        for (int i = 0; i < PHILOSOPHERS; i++) {
            forkOwner[i] = new AtomicReference<>(null);
            mealsEaten[i] = new AtomicInteger(0);
        }
    }

    private static Runnable pick(int philosopher, int fork) {
        return () -> {
            if (!forkOwner[fork].compareAndSet(null, philosopher)) {
                throw new AssertionError("philosopher " + philosopher
                        + " picked fork " + fork + " while held by "
                        + forkOwner[fork].get());
            }
        };
    }

    private static Runnable put(int philosopher, int fork) {
        return () -> {
            if (!forkOwner[fork].compareAndSet(philosopher, null)) {
                throw new AssertionError("philosopher " + philosopher
                        + " put down fork " + fork + " it did not hold (held by "
                        + forkOwner[fork].get() + ")");
            }
        };
    }

    private static Runnable eat(int philosopher) {
        return () -> {
            int left = philosopher;
            int right = (philosopher + 1) % PHILOSOPHERS;
            if (!Integer.valueOf(philosopher).equals(forkOwner[left].get())
                    || !Integer.valueOf(philosopher).equals(forkOwner[right].get())) {
                throw new AssertionError("philosopher " + philosopher
                        + " ate without holding both forks");
            }
            mealsEaten[philosopher].incrementAndGet();
        };
    }

    /** Run one full simulation; throws AssertionError on any invariant breach or deadlock. */
    private static void runSimulation(int meals, long timeoutSeconds) throws Exception {
        for (int i = 0; i < PHILOSOPHERS; i++) {
            forkOwner[i].set(null);
            mealsEaten[i].set(0);
        }
        DiningPhilosophers table = new DiningPhilosophers();
        List<Thread> threads = new ArrayList<>();
        List<Throwable> failures = new ArrayList<>();
        for (int p = 0; p < PHILOSOPHERS; p++) {
            final int philosopher = p;
            Thread t = new Thread(() -> {
                try {
                    for (int m = 0; m < meals; m++) {
                        table.wantsToEat(philosopher,
                                pick(philosopher, philosopher),
                                pick(philosopher, (philosopher + 1) % PHILOSOPHERS),
                                eat(philosopher),
                                put(philosopher, philosopher),
                                put(philosopher, (philosopher + 1) % PHILOSOPHERS));
                    }
                } catch (Throwable e) {
                    synchronized (failures) {
                        failures.add(e);
                    }
                }
            }, "philosopher-" + p);
            threads.add(t);
            t.start();
        }
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);
        for (Thread t : threads) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) {
                throw new AssertionError("DEADLOCK: threads did not finish within "
                        + timeoutSeconds + "s");
            }
            t.join(TimeUnit.NANOSECONDS.toMillis(remaining));
            if (t.isAlive()) {
                throw new AssertionError("DEADLOCK: thread " + t.getName()
                        + " still alive after " + timeoutSeconds + "s");
            }
        }
        if (!failures.isEmpty()) {
            throw new AssertionError("invariant failure: " + failures.get(0), failures.get(0));
        }
        for (int p = 0; p < PHILOSOPHERS; p++) {
            if (mealsEaten[p].get() != meals) {
                throw new AssertionError("philosopher " + p + " ate "
                        + mealsEaten[p].get() + " times, expected " + meals);
            }
            if (forkOwner[p].get() != null) {
                throw new AssertionError("fork " + p + " still held after simulation");
            }
        }
    }

    private static void check(int meals, long timeoutSeconds) throws Exception {
        runSimulation(meals, timeoutSeconds);
        System.out.println("PASS 5 philosophers x " + meals
                + " meals, no deadlock, no double-held fork, every meal with both forks");
    }

    public static void main(String[] args) throws Exception {
        check(20, 30);   // standard run
        check(200, 60);  // stress run — interleavings must stay safe at volume
        check(1, 10);    // single-meal edge case
        System.out.println("All checks passed.");
    }
}
