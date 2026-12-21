package todolist.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The one class that touches the disk: it creates the folder the first time
 * something is saved, reads the file line by line and replaces its contents.
 *
 * <p>{@code ToDoManager} used to do this by hand. Moving it here keeps the task
 * list free of file handling and gives the program a single place to change if
 * the list is ever kept somewhere else.</p>
 *
 * <p>The store also remembers the text it last saw. Every change in the program
 * ends in a save, and many of those saves write the text that is already in the
 * file; recognising that and skipping the write keeps the file untouched when
 * nothing really changed. Reads are never answered from that memory, because the
 * Refresh button has to see a file that was changed outside the program.</p>
 *
 * @author To-Do List team
 */
public final class FileTaskStore implements TaskStore {

    private final Path file;

    /** The text this store last read or wrote, or null before the first access. */
    private String lastKnownText;

    /**
     * @param file the text file that holds the saved list
     */
    public FileTaskStore(Path file) {
        this.file = file;
    }

    @Override
    public boolean exists() {
        return Files.exists(file);
    }

    @Override
    public List<String> readLines() throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        lastKnownText = joinLines(lines);
        return lines;
    }

    @Override
    public void write(String data) throws IOException {
        if (data != null && data.equals(lastKnownText)) {
            // The file already holds exactly this text, so writing it again would
            // only cost time.
            return;
        }
        Files.createDirectories(file.getParent());
        Files.write(file, data.getBytes(StandardCharsets.UTF_8));
        lastKnownText = data;
    }

    /** Rebuilds the file content from the lines that were read. */
    private static String joinLines(List<String> lines) {
        if (lines.isEmpty()) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append('\n');
        }
        return text.toString();
    }
}
