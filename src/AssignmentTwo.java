import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * PROG2004 Object Oriented Programming - Assessment 2.
 * Theme park attraction and visitor management system.
 * <p>
 * The program starts in an interactive menu. Each menu option demonstrates
 * one part of the assignment against a shared seeded park, so state carries
 * over between choices. Option 9 runs all eight parts as one scripted
 * simulation.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class AssignmentTwo {

    /** Shared console input scanner. */
    private final Scanner scanner = new Scanner(System.in);

    /** The working park used across the menu session. */
    private ThemePark park;

    /** File backup / restore manager. */
    private final ParkFileManager fileManager = new ParkFileManager();

    // --- Seeded staff members -------------------------------------------
    private Staff alice;
    private Staff bob;
    private Staff carol;

    // --- Seeded attractions ----------------------------------------------
    private Ride thunderCoaster;
    private Show magicTheatre;
    private Ride carousel;
    private Show nightRevue;
    private Toilet mainToilet;

    // --- Seeded visitors -------------------------------------------------
    private List<Visitor> visitors;

    /**
     * Program entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        AssignmentTwo app = new AssignmentTwo();
        app.start();
    }

    /** Starts the menu session after seeding the demo park. */
    private void start() {
        seedPark();
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            Integer choice = readInt("Enter your choice: ");
            if (choice == null) {
                running = false;
                break;
            }
            System.out.println();
            switch (choice) {
                case 1:
                    part1People();
                    break;
                case 2:
                    part2Attractions();
                    break;
                case 3:
                    part3WaitingLine();
                    break;
                case 4:
                    part4History();
                    break;
                case 5:
                    part5Operating();
                    break;
                case 6:
                    part6ParkManagement();
                    break;
                case 7:
                    part7BackupRestore();
                    break;
                case 8:
                    part8Concurrency();
                    break;
                case 9:
                    runFullDemonstration();
                    break;
                case 0:
                    running = false;
                    System.out.println("Thank you for visiting. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from the menu.");
            }
            if (running) {
                System.out.println();
                pauseToContinue();
            }
        }
        scanner.close();
    }

    /** Builds the seed staff, visitors, attractions and park state. */
    private void seedPark() {
        // Suppress setup messages so the startup screen shows only the banner and menu.
        Attraction.silent = true;
        park = new ThemePark("Sunshine Theme Park");

        alice = new Staff("101", "Alice Chen", 34, "Senior Operator", 8);
        bob = new Staff("102", "Bob Wang", 28, "Operator", 3);
        carol = new Staff("103", "Carol Li", 41, "Inspector", 12);

        thunderCoaster = new Ride("1001", "Thunder Coaster", 4);
        magicTheatre = new Show("1002", "Magic Theatre", 6);
        carousel = new Ride("1003", "Carousel", 3);
        nightRevue = new Show("1004", "Night Revue", 5);
        mainToilet = new Toilet("Main Plaza");

        thunderCoaster.assignOperator(alice);
        magicTheatre.assignOperator(bob);
        nightRevue.assignOperator(alice);

        visitors = new ArrayList<>();
        visitors.add(new Visitor("201", "Charlie", 12, "Child", 150));
        visitors.add(new Visitor("202", "Diana", 30, "Adult", 165));
        visitors.add(new Visitor("203", "Ethan", 8, "Child", 128));
        visitors.add(new Visitor("204", "Fiona", 45, "Senior", 160));
        visitors.add(new Visitor("205", "George", 22, "Adult", 178));
        visitors.add(new Visitor("206", "Hannah", 35, "Adult", 162));

        // Some visitors are already waiting; some have already been served.
        thunderCoaster.addToLine(visitors.get(0)); // Charlie
        thunderCoaster.addToLine(visitors.get(2)); // Ethan
        thunderCoaster.addToLine(visitors.get(4)); // George
        thunderCoaster.recordServed(visitors.get(1)); // Diana served earlier
        park.admitVisitor(visitors.get(1));

        magicTheatre.addToLine(visitors.get(3)); // Fiona
        magicTheatre.recordServed(visitors.get(5)); // Hannah
        magicTheatre.recordServed(visitors.get(1)); // Diana (repeat visit)
        park.admitVisitor(visitors.get(5));
        park.admitVisitor(visitors.get(1));

        park.registerAttraction(thunderCoaster);
        park.registerAttraction(magicTheatre);
        park.registerAttraction(carousel);
        park.registerAttraction(nightRevue);

        Attraction.silent = false;
    }

    // ======================================================================
    // Part 1 - Modelling the park's people
    // ======================================================================
    private void part1People() {
        System.out.println("===== Part 1: Park people =====");

        System.out.println("\nStaff members:");
        System.out.println("  " + alice);
        System.out.println("  " + bob);
        System.out.println("  " + carol);

        System.out.println("\nVisitors (original order):");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        // Natural ordering: visitors sorted by age.
        List<Visitor> byAge = new ArrayList<>(visitors);
        Collections.sort(byAge);
        System.out.println("\nVisitors ordered by AGE (youngest first):");
        for (Visitor visitor : byAge) {
            System.out.println("  " + visitor);
        }

        // Secondary ordering: name then age.
        List<Visitor> byNameAge = new ArrayList<>(visitors);
        byNameAge.sort(Visitor.NAME_AGE_COMPARATOR);
        System.out.println("\nVisitors ordered by NAME then AGE:");
        for (Visitor visitor : byNameAge) {
            System.out.println("  " + visitor);
        }

        // Equality demonstration: same ID means the same person.
        Visitor duplicate = new Visitor("202", "Diana", 30, "Adult", 165);
        System.out.println("\nEquality check: Diana (202) equals the reconstructed visitor? "
                + visitors.get(1).equals(duplicate));
    }

    // ======================================================================
    // Part 2 - Modelling the park's attractions and inspection
    // ======================================================================
    private void part2Attractions() {
        System.out.println("===== Part 2: Attractions and inspection =====");

        System.out.println("\nCurrent attractions:");
        System.out.println("  " + thunderCoaster);
        System.out.println("  " + magicTheatre);
        System.out.println("  " + carousel);
        System.out.println("  " + nightRevue);
        System.out.println("  " + mainToilet);

        System.out.println("\n-- Assigning / removing an operator --");
        carousel.assignOperator(bob);
        carousel.removeOperator();

        System.out.println("\n-- Inspecting a ride and a toilet --");
        // Carol inspects the coaster; it is closed during the inspection.
        carol.performInspection(thunderCoaster, "Passed - all safety checks OK");
        System.out.println("Coaster closed during inspection? " + thunderCoaster.isClosed());
        System.out.println("Coaster report: " + thunderCoaster.getInspectionReport());

        // The toilet is an unrelated type but honours the same contract.
        carol.performInspection(mainToilet, "Passed - facilities clean and safe");
        System.out.println("Toilet closed during inspection? " + mainToilet.isClosed());
        System.out.println("Toilet report: " + mainToilet.getInspectionReport());
    }

    // ======================================================================
    // Part 3 - The waiting line
    // ======================================================================
    private void part3WaitingLine() {
        System.out.println("===== Part 3: Waiting line (Carousel) =====");

        Visitor jack = new Visitor("301", "Jack", 19, "Adult", 180);
        Visitor kate = new Visitor("302", "Kate", 27, "Adult", 164);
        Visitor leo = new Visitor("303", "Leo", 14, "Child", 155);

        carousel.addToLine(jack);
        carousel.addToLine(kate);
        carousel.addToLine(leo);
        carousel.displayWaitingLine();

        System.out.println("\n-- Serve the next visitor --");
        carousel.serveNext();
        carousel.displayWaitingLine();

        System.out.println("\n-- Serve the remaining visitors --");
        carousel.serveNext();
        carousel.serveNext();
        carousel.serveNext(); // empty line feedback

        // Interactive extra: let the user add a visitor by hand.
        System.out.println();
        String answer = readLine("Add your own visitor to the carousel line? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            String name = readLine("Visitor name: ");
            Integer age = readInt("Visitor age: ");
            if (age != null && !name.isBlank()) {
                Visitor custom = new Visitor("304", name, age);
                carousel.addToLine(custom);
                carousel.displayWaitingLine();
            } else {
                System.out.println("Visitor details incomplete; not added.");
            }
        }
    }

    // ======================================================================
    // Part 4 - The visit history
    // ======================================================================
    private void part4History() {
        System.out.println("===== Part 4: Visit history (Magic Theatre) =====");

        // Add a couple more served visitors to make the ordering meaningful.
        magicTheatre.recordServed(visitors.get(3)); // Fiona
        magicTheatre.recordServed(visitors.get(4)); // George

        System.out.println("\n-- History lookup --");
        System.out.println("Has Diana (202) been served? " + magicTheatre.hasServed(visitors.get(1)));
        Visitor unknown = new Visitor("399", "Nobody", 33, "Adult", 170);
        System.out.println("Has Nobody (399) been served? " + magicTheatre.hasServed(unknown));
        System.out.println("Total served: " + magicTheatre.servedCount());

        System.out.println();
        magicTheatre.displayHistory();
        System.out.println();
        magicTheatre.displayHistoryByAge();
        System.out.println();
        magicTheatre.displayHistoryByNameThenAge();
    }

    // ======================================================================
    // Part 5 - Operating an attraction
    // ======================================================================
    private void part5Operating() {
        System.out.println("===== Part 5: Operating attractions =====");

        System.out.println("\n-- Before running the Thunder Coaster --");
        thunderCoaster.displayWaitingLine();
        thunderCoaster.displayHistory();
        System.out.println("Cycles run: " + thunderCoaster.getCyclesRun());

        System.out.println("\n-- Run one coaster cycle --");
        thunderCoaster.runCycle();

        System.out.println("\n-- After the cycle --");
        thunderCoaster.displayWaitingLine();
        thunderCoaster.displayHistory();
        System.out.println("Cycles run: " + thunderCoaster.getCyclesRun());

        System.out.println("\n-- Refusal cases --");
        // 1. Ride with no operator.
        carousel.runCycle();
        // 2. Ride given an operator but an empty queue.
        carousel.assignOperator(bob);
        carousel.runCycle();
        // 3. Ride closed for inspection.
        thunderCoaster.closeForInspection();
        thunderCoaster.runCycle();
        thunderCoaster.reopen();

        System.out.println("\n-- Show running to an empty house --");
        nightRevue.displayWaitingLine();
        nightRevue.runCycle();
        System.out.println("Night Revue cycles run: " + nightRevue.getCyclesRun());
    }

    // ======================================================================
    // Part 6 - Managing the park
    // ======================================================================
    private void part6ParkManagement() {
        System.out.println("===== Part 6: Managing the park =====");

        System.out.println("\nRegistered attractions:");
        for (Attraction attraction : park.listAttractions()) {
            System.out.println("  " + attraction);
        }

        // Interactive lookup by ID.
        System.out.println();
        String lookupId = readLine("Enter an attraction ID to look up: ");
        if (lookupId.isBlank()) {
            System.out.println("No ID entered; skipping lookup.");
        } else {
            Attraction found = park.findById(lookupId);
            if (found != null) {
                System.out.println("Detail: " + found);
            }
        }

        System.out.println("\n-- Seats served per attraction --");
        for (Attraction attraction : park.listAttractions()) {
            System.out.printf("  %s [%s]: %d seats served%n",
                    attraction.getName(), attraction.getAttractionId(), park.seatsAt(attraction));
        }

        park.syncAdmittedVisitors();
        System.out.println("\nDistinct visitors admitted across the park: "
                + park.distinctVisitorCount());
    }

    // ======================================================================
    // Part 7 - Backing up and restoring the park
    // ======================================================================
    private void part7BackupRestore() {
        System.out.println("===== Part 7: Backup and restore =====");

        String backupPath = "backup/park_backup.txt";
        String corruptedPath = "backup/corrupted.txt";
        String missingPath = "backup/no_such_file.txt";

        System.out.println("\n-- Saving the current park --");
        fileManager.savePark(park, backupPath);

        System.out.println("\n-- Loading the backup into a fresh park --");
        ThemePark restored = fileManager.restorePark(backupPath);
        if (restored != null) {
            compareParks(park, restored);
        }

        System.out.println("\n-- Case 1: missing file --");
        fileManager.restorePark(missingPath);

        System.out.println("\n-- Case 2: corrupted file --");
        writeCorruptedFile(corruptedPath);
        ThemePark recovered = fileManager.restorePark(corruptedPath);
        if (recovered != null) {
            System.out.println("Recovered attractions from corrupted file: "
                    + recovered.listAttractions().size());
        }
    }

    /**
     * Compares the original and restored parks attraction by attraction.
     *
     * @param original original park
     * @param restored restored park
     */
    private void compareParks(ThemePark original, ThemePark restored) {
        original.syncAdmittedVisitors();
        restored.syncAdmittedVisitors();

        System.out.println("\n-- Backup comparison --");
        System.out.printf("Original attractions: %d | Restored attractions: %d%n",
                original.listAttractions().size(), restored.listAttractions().size());

        for (Attraction originalAttraction : original.listAttractions()) {
            Attraction restoredAttraction = restored.findById(originalAttraction.getAttractionId());
            if (restoredAttraction == null) {
                System.out.println("  MISSING in restored park: " + originalAttraction.getName());
                continue;
            }
            String originalOperator = describeOperator(originalAttraction);
            String restoredOperator = describeOperator(restoredAttraction);
            System.out.printf("  %s [%s]%n", originalAttraction.getName(),
                    originalAttraction.getAttractionId());
            System.out.printf("    Operator: %s -> %s | Waiting: %d -> %d | Served: %d -> %d | Cycles: %d -> %d%n",
                    originalOperator, restoredOperator,
                    originalAttraction.getWaitingLine().size(), restoredAttraction.getWaitingLine().size(),
                    originalAttraction.servedCount(), restoredAttraction.servedCount(),
                    originalAttraction.getCyclesRun(), restoredAttraction.getCyclesRun());

            // Confirm the actual visitors, not just the counts, survive the round trip.
            String originalWaiting = describeVisitors(new ArrayList<>(originalAttraction.getWaitingLine()));
            String restoredWaiting = describeVisitors(new ArrayList<>(restoredAttraction.getWaitingLine()));
            String originalHistory = describeVisitors(originalAttraction.getHistory());
            String restoredHistory = describeVisitors(restoredAttraction.getHistory());
            System.out.printf("    Waiting line: %s -> %s%n", originalWaiting, restoredWaiting);
            System.out.printf("    History:      %s -> %s%n", originalHistory, restoredHistory);
            System.out.printf("    Details match: %s%n",
                    originalWaiting.equals(restoredWaiting) && originalHistory.equals(restoredHistory));
        }
        System.out.println("Distinct visitors original: " + original.distinctVisitorCount()
                + " | restored: " + restored.distinctVisitorCount());
    }

    /**
     * Describes an attraction's operator, including years of service.
     *
     * @param attraction attraction to describe
     * @return operator summary, or "none" if no operator is assigned
     */
    private String describeOperator(Attraction attraction) {
        Staff operator = attraction.getOperator();
        if (operator == null) {
            return "none";
        }
        return String.format("%s (%s, %d yrs)", operator.getName(), operator.getRole(),
                operator.getYearsOfService());
    }

    /**
     * Builds a comma-separated list of visitors as "Name#ID" for comparison.
     *
     * @param visitors visitors to describe, in their current order
     * @return readable list, or "(none)" when empty
     */
    private String describeVisitors(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            return "(none)";
        }
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.getName()).append('#').append(visitor.getId());
        }
        return text.toString();
    }

    /**
     * Writes a deliberately malformed backup file for the error-handling demo.
     *
     * @param filePath corrupted file path
     */
    private void writeCorruptedFile(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("this line is not a valid record\n");
            writer.write("ATTR,BOGUS,1001,Broken Ride,abc,2,,,\n");
            writer.write("WAIT,1001,notanumber,Bad,xyz,Adult,170\n");
            writer.write("ATTR,Ride,1009,Salvaged Coaster,3,1,101,Alice Chen,34,Senior Operator\n");
        } catch (IOException e) {
            System.out.println("[Restore] Could not create corrupted test file: " + e.getMessage());
        }
    }

    // ======================================================================
    // Part 8 - Running the park concurrently
    // ======================================================================
    private void part8Concurrency() {
        System.out.println("===== Part 8: Concurrent operation =====");

        // Make sure every registered attraction has visitors to serve.
        carousel.assignOperator(bob);
        carousel.addToLine(visitors.get(2));  // Ethan
        carousel.addToLine(visitors.get(5));  // Hannah
        nightRevue.addToLine(visitors.get(0)); // Charlie
        nightRevue.addToLine(visitors.get(3)); // Fiona

        park.resetTotalServed();

        // Run all attractions at the same time through a worker thread pool.
        park.runParkConcurrently(3);

        park.syncAdmittedVisitors();
        System.out.println("\n-- Final park-wide tally --");
        for (Attraction attraction : park.listAttractions()) {
            System.out.printf("  %s [%s]: %d served, %d cycles%n",
                    attraction.getName(), attraction.getAttractionId(),
                    attraction.servedCount(), attraction.getCyclesRun());
        }
        System.out.println("Park-wide total visitors served: " + park.getTotalServed());
        System.out.println("Distinct visitors admitted: " + park.distinctVisitorCount());
    }

    /** Runs Parts 1 to 8 one after another as a scripted simulation. */
    private void runFullDemonstration() {
        System.out.println("########## Full scripted demonstration (Parts 1-8) ##########");
        part1People();
        System.out.println();
        part2Attractions();
        System.out.println();
        part3WaitingLine();
        System.out.println();
        part4History();
        System.out.println();
        part5Operating();
        System.out.println();
        part6ParkManagement();
        System.out.println();
        part7BackupRestore();
        System.out.println();
        part8Concurrency();
    }

    // ----------------------------------------------------------------------
    // Console input helpers
    // ----------------------------------------------------------------------

    /** Prints the program banner. */
    private void printBanner() {
        System.out.println("====================================================");
        System.out.println(" PROG2004 Assessment 2 - Theme Park Management System");
        System.out.println(" Student: Hao han | ID: 25258680");
        System.out.println("====================================================");
    }

    /** Prints the main menu. */
    private void printMenu() {
        System.out.println("---- Main Menu ----");
        System.out.println(" 1. Part 1 - Park people (staff & visitors, order by age)");
        System.out.println(" 2. Part 2 - Attractions and safety inspection");
        System.out.println(" 3. Part 3 - Waiting line");
        System.out.println(" 4. Part 4 - Visit history");
        System.out.println(" 5. Part 5 - Operating an attraction");
        System.out.println(" 6. Part 6 - Managing the park");
        System.out.println(" 7. Part 7 - Backup and restore");
        System.out.println(" 8. Part 8 - Concurrent operation");
        System.out.println(" 9. Run full scripted demonstration (Parts 1-8)");
        System.out.println(" 0. Exit");
    }

    /**
     * Reads an integer, re-prompting if the input is not a number.
     *
     * @param prompt message shown to the user
     * @return parsed integer, or null if the input stream ended
     */
    private Integer readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /**
     * Reads a plain text line.
     *
     * @param prompt message shown to the user
     * @return trimmed input line, or an empty string if the stream ended
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    /** Waits for the user to press Enter before returning to the menu. */
    private void pauseToContinue() {
        System.out.print("Press Enter to return to the menu...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }
}
