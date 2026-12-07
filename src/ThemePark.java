import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Manages the whole park: all attractions, the distinct visitors admitted
 * across the day, and a park-wide tally of seats served.
 * <p>
 * A {@link HashMap} lets the park look an attraction up directly by its ID in
 * one step; a concurrent set (backed by {@link ConcurrentHashMap}) makes sure a
 * visitor who returns several times is counted only once among the admitted
 * visitors, even while worker threads add to it. The shared park-wide tally
 * uses an {@link AtomicLong} so concurrent attractions cannot corrupt the
 * total.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class ThemePark {

    /** Park display name. */
    private final String parkName;

    /** Attractions indexed by their unique ID for fast lookup. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** Every distinct visitor admitted today (no duplicates, safe under concurrency). */
    private final Set<Visitor> admittedVisitors = ConcurrentHashMap.newKeySet();

    /** Park-wide count of visitors served, safe for concurrent updates. */
    private final AtomicLong totalServed = new AtomicLong(0);

    /**
     * Constructs a park with the default name.
     */
    public ThemePark() {
        this("Sunshine Theme Park");
    }

    /**
     * Constructs a named park.
     *
     * @param parkName park display name
     */
    public ThemePark(String parkName) {
        this.parkName = parkName;
    }

    /** @return the park name */
    public String getParkName() {
        return parkName;
    }

    /**
     * Registers an attraction with the park.
     *
     * @param attraction attraction to register
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            if (!Attraction.silent) {
                System.out.println("[Park] Cannot register: attraction is null.");
            }
            return;
        }
        if (attractions.containsKey(attraction.getAttractionId())) {
            if (!Attraction.silent) {
                System.out.printf("[Park] Attraction %s is already registered; keeping the existing one.%n",
                        attraction.getAttractionId());
            }
            return;
        }
        attractions.put(attraction.getAttractionId(), attraction);
        if (!Attraction.silent) {
            System.out.printf("[Park] Registered %s [%s] (%s).%n",
                    attraction.getName(), attraction.getAttractionId(), attraction.getType());
        }
    }

    /**
     * Looks up an attraction directly by its ID.
     *
     * @param attractionId numeric attraction ID
     * @return the matching attraction, or null if none matches
     */
    public Attraction findById(String attractionId) {
        Attraction attraction = attractions.get(attractionId);
        if (attraction == null) {
            System.out.printf("[Park] No attraction found with ID '%s'.%n", attractionId);
        } else {
            System.out.printf("[Park] Lookup by ID '%s' -> %s (%s).%n",
                    attractionId, attraction.getName(), attraction.getType());
        }
        return attraction;
    }

    /**
     * Records a visitor as admitted park-wide (used when restoring history).
     *
     * @param visitor admitted visitor
     */
    public void admitVisitor(Visitor visitor) {
        if (visitor != null) {
            admittedVisitors.add(visitor);
        }
    }

    /**
     * Rebuilds the admitted-visitor set from every attraction's history, so
     * the distinct count matches everyone who has actually been served.
     */
    public void syncAdmittedVisitors() {
        for (Attraction attraction : attractions.values()) {
            admittedVisitors.addAll(attraction.getHistory());
        }
    }

    /**
     * Runs one cycle through the park wrapper: serves the attraction, records
     * the admitted visitors and adds to the park-wide tally.
     *
     * @param attraction attraction to run
     * @return visitors served in this cycle
     */
    public List<Visitor> runCycle(Attraction attraction) {
        List<Visitor> served = attraction.runCycle();
        admittedVisitors.addAll(served);
        totalServed.addAndGet(served.size());
        return served;
    }

    /**
     * Reports how many seats one attraction has served so far. A visitor who
     * returns to the same attraction counts again here.
     *
     * @param attraction attraction to report on
     * @return number of recorded visits
     */
    public int seatsAt(Attraction attraction) {
        return attraction == null ? 0 : attraction.servedCount();
    }

    /** @return number of distinct visitors admitted across the whole park */
    public int distinctVisitorCount() {
        return admittedVisitors.size();
    }

    /** @return live view of the registered attractions */
    public List<Attraction> listAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /** @return the park-wide total of visitors served */
    public long getTotalServed() {
        return totalServed.get();
    }

    /** Resets the park-wide tally (used before the concurrent demonstration). */
    public void resetTotalServed() {
        totalServed.set(0);
    }

    /**
     * Runs every attraction for a number of cycles concurrently using a pool
     * of worker threads, then waits until all tasks have finished.
     *
     * @param cyclesPerAttraction how many cycles each attraction should run
     */
    public void runParkConcurrently(int cyclesPerAttraction) {
        if (attractions.isEmpty()) {
            System.out.println("[Park] No attractions registered; nothing to run.");
            return;
        }
        int poolSize = Math.max(1, attractions.size());
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        List<Future<?>> futures = new ArrayList<>();

        System.out.printf("[Park] Starting %d attractions concurrently with a pool of %d threads.%n",
                attractions.size(), poolSize);

        for (Attraction attraction : attractions.values()) {
            futures.add(pool.submit(() -> {
                for (int cycle = 1; cycle <= cyclesPerAttraction; cycle++) {
                    runCycle(attraction);
                    // Small pause so threads genuinely interleave; the park
                    // tally stays correct thanks to the AtomicLong.
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }));
        }

        pool.shutdown();
        try {
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("[Park] Some tasks did not finish within the timeout.");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Park] Concurrent run was interrupted.");
        }

        // Surface any exceptions that occurred inside worker tasks.
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (ExecutionException e) {
                System.out.println("[Park] Worker task failed: " + e.getCause().getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("[Park] All concurrent attractions have finished.");
    }
}
