import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Backs up the park to a plain text file and restores it at restart.
 * <p>
 * One record per line, comma-separated:
 * <ul>
 *   <li>ATTR - an attraction, its operator (with years of service), visitors
 *       per cycle and cycle count</li>
 *   <li>WAIT - a visitor still waiting in an attraction's line</li>
 *   <li>HIST - a visitor already served by an attraction</li>
 * </ul>
 * Missing files, unreadable files and malformed lines are reported clearly
 * instead of crashing the program. File resources are released with
 * try-with-resources whether the operation succeeds or fails.
 *
 * @author Hao han
 * @studentId 25258680
 */
public class ParkFileManager {

    /** Field separator used in the backup file. */
    private static final String DELIMITER = ",";

    private static final String ATTR = "ATTR";
    private static final String WAIT = "WAIT";
    private static final String HIST = "HIST";

    /**
     * Writes the park's attractions, operators, waiting lines and history to
     * a file.
     *
     * @param park     park to back up
     * @param filePath destination file path
     * @return true if the backup succeeded
     */
    public boolean savePark(ThemePark park, String filePath) {
        if (park == null) {
            System.out.println("[Backup] Cannot save: park is null.");
            return false;
        }
        File backupFile = new File(filePath);
        File parent = backupFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(backupFile))) {
            writer.write("# Park backup - AssignmentTwo, Hao han (25258680)");
            writer.newLine();

            for (Attraction attraction : park.listAttractions()) {
                Staff operator = attraction.getOperator();
                writer.write(String.join(DELIMITER,
                        ATTR,
                        attraction.getType(),
                        attraction.getAttractionId(),
                        attraction.getName(),
                        String.valueOf(attraction.getMaxPerCycle()),
                        String.valueOf(attraction.getCyclesRun()),
                        operator == null ? "" : operator.getId(),
                        operator == null ? "" : operator.getName(),
                        operator == null ? "" : String.valueOf(operator.getAge()),
                        operator == null ? "" : operator.getRole(),
                        operator == null ? "" : String.valueOf(operator.getYearsOfService())));
                writer.newLine();

                for (Visitor visitor : attraction.getWaitingLine()) {
                    writeVisitorLine(writer, WAIT, attraction.getAttractionId(), visitor);
                }
                for (Visitor visitor : attraction.getHistory()) {
                    writeVisitorLine(writer, HIST, attraction.getAttractionId(), visitor);
                }
            }
            System.out.println("[Backup] Park saved successfully to: " + filePath);
            return true;
        } catch (IOException e) {
            System.out.println("[Backup] Failed to save park: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads a park from a backup file, rebuilding attractions, operators,
     * waiting lines and history.
     *
     * @param filePath backup file path
     * @return the restored park, or null if the file is missing or unreadable
     */
    public ThemePark restorePark(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("[Restore] Backup file not found: " + filePath);
            return null;
        }

        ThemePark park = new ThemePark("Restored Park");
        Map<String, Attraction> byId = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                try {
                    String[] parts = line.split(DELIMITER, -1);
                    switch (parts[0]) {
                        case ATTR:
                            parseAttraction(parts, park, byId);
                            break;
                        case WAIT:
                            enqueueVisitor(parts, byId);
                            break;
                        case HIST:
                            recordVisitor(parts, byId, park);
                            break;
                        default:
                            System.out.printf("[Restore] Line %d: unknown record type '%s' - skipped.%n",
                                    lineNumber, parts[0]);
                    }
                } catch (RuntimeException ex) {
                    System.out.printf("[Restore] Skipping malformed line %d: %s%n", lineNumber, ex.getMessage());
                }
            }
            System.out.println("[Restore] Park loaded successfully from: " + filePath);
        } catch (FileNotFoundException e) {
            System.out.println("[Restore] Backup file cannot be opened: " + e.getMessage());
            return null;
        } catch (IOException e) {
            System.out.println("[Restore] Error reading backup file: " + e.getMessage());
            return null;
        }
        return park;
    }

    /**
     * Writes one visitor record line.
     *
     * @param writer     destination writer
     * @param marker     WAIT or HIST
     * @param attractionId owning attraction
     * @param visitor    visitor to record
     * @throws IOException if writing fails
     */
    private void writeVisitorLine(BufferedWriter writer, String marker, String attractionId, Visitor visitor)
            throws IOException {
        writer.write(String.join(DELIMITER,
                marker,
                attractionId,
                visitor.getId(),
                visitor.getName(),
                String.valueOf(visitor.getAge()),
                visitor.getTicketType(),
                String.valueOf(visitor.getHeightCm())));
        writer.newLine();
    }

    /**
     * Rebuilds an attraction (and its operator) from an ATTR record.
     *
     * @param parts split record fields
     * @param park  park being restored into
     * @param byId  attraction lookup being built
     */
    private void parseAttraction(String[] parts, ThemePark park, Map<String, Attraction> byId) {
        requireLength(parts, 10);
        String type = parts[1];
        String id = parts[2];
        String name = parts[3];
        int maxPerCycle = parseInt(parts[4], "visitors per cycle");
        int cyclesRun = parseInt(parts[5], "cycles run");
        String operatorId = parts[6];
        String operatorName = parts[7];
        int operatorAge = parseInt(parts[8], "operator age");
        String operatorRole = parts[9];
        // Years of service is an optional 11th field, so older files still load.
        int operatorYears = parts.length > 10 ? parseInt(parts[10], "operator years") : 0;

        Attraction attraction;
        if ("Ride".equals(type)) {
            attraction = new Ride(id, name, maxPerCycle);
        } else if ("Show".equals(type)) {
            attraction = new Show(id, name, maxPerCycle);
        } else {
            throw new IllegalArgumentException("unknown attraction type '" + type + "'");
        }
        attraction.restoreCyclesRun(cyclesRun);

        if (!operatorId.isBlank()) {
            Staff operator = new Staff(operatorId, operatorName, operatorAge, operatorRole, operatorYears);
            attraction.assignOperator(operator);
        }

        park.registerAttraction(attraction);
        byId.put(id, attraction);
    }

    /**
     * Rebuilds a waiting visitor and adds it to the right attraction's line.
     *
     * @param parts split record fields
     * @param byId  restored attractions lookup
     */
    private void enqueueVisitor(String[] parts, Map<String, Attraction> byId) {
        requireLength(parts, 7);
        Attraction attraction = byId.get(parts[1]);
        if (attraction == null) {
            throw new IllegalArgumentException("waiting line belongs to unknown attraction '" + parts[1] + "'");
        }
        attraction.addToLine(parseVisitor(parts));
    }

    /**
     * Rebuilds a served visitor and records it in the attraction's history
     * and the park's admitted set.
     *
     * @param parts split record fields
     * @param byId  restored attractions lookup
     * @param park  park being restored into
     */
    private void recordVisitor(String[] parts, Map<String, Attraction> byId, ThemePark park) {
        requireLength(parts, 7);
        Attraction attraction = byId.get(parts[1]);
        if (attraction == null) {
            throw new IllegalArgumentException("history belongs to unknown attraction '" + parts[1] + "'");
        }
        Visitor visitor = parseVisitor(parts);
        attraction.recordServed(visitor);
        park.admitVisitor(visitor);
    }

    /**
     * Rebuilds a visitor from a WAIT/HIST record.
     *
     * @param parts split record fields
     * @return reconstructed visitor
     */
    private Visitor parseVisitor(String[] parts) {
        String id = parts[2];
        String name = parts[3];
        int age = parseInt(parts[4], "visitor age");
        String ticketType = parts[5];
        int heightCm = parseInt(parts[6], "visitor height");
        return new Visitor(id, name, age, ticketType, heightCm);
    }

    /**
     * Checks that a record has at least the expected number of fields.
     *
     * @param parts  record fields
     * @param needed minimum field count
     */
    private void requireLength(String[] parts, int needed) {
        if (parts.length < needed) {
            throw new IllegalArgumentException("expected " + needed + " fields, found " + parts.length);
        }
    }

    /**
     * Parses an integer field with a clear error message.
     *
     * @param value    text to parse
     * @param fieldName field label for the error message
     * @return parsed integer
     */
    private int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " is not a number: '" + value + "'");
        }
    }
}
