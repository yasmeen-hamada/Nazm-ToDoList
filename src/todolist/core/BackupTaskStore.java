package todolist.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * DECORATOR PATTERN - the decorator.
 *
 * <p>Adds one behaviour to a {@link TaskStore} without changing it and without
 * the rest of the program knowing: before the saved file is replaced, the file
 * as it was is copied next to it as {@code tasks.tsv.bak}. A list that is lost
 * or damaged, by a crash in the middle of a write or by a change the user did
 * not mean, can then be put back by hand.</p>
 *
 * <p>Every other call is passed straight on to the store it wraps, so the task
 * list keeps working with a {@link TaskStore} and never learns that a copy is
 * being made. The decorator is told which file the wrapped store writes, because
 * that is the file the copy is taken from; the wrapped store itself is left
 * untouched and does not know about the copy.</p>
 *
 * <p>{@code ToDoManager} builds it around the real store:
 * {@code new BackupTaskStore(new FileTaskStore(file), file)}.</p>
 *
 * @author To-Do List team
 */
public final class BackupTaskStore implements TaskStore {

    /** The store that really reads and writes. */
    private final TaskStore wrapped;

    /** The file that store writes, and the file that is copied. */
    private final Path file;

    /** The copy kept from before the last write. */
    private final Path backup;

    /**
     * @param wrapped the store to add the copy to
     * @param file    the same file the wrapped store writes
     */
    public BackupTaskStore(TaskStore wrapped, Path file) {
        this.wrapped = wrapped;
        this.file = file;
        this.backup = file.resolveSibling(file.getFileName() + ".bak");
    }

    @Override
    public boolean exists() {
        return wrapped.exists();
    }

    @Override
    public List<String> readLines() throws IOException {
        return wrapped.readLines();
    }

    @Override
    public void write(String data) throws IOException {
        keepCopy();
        wrapped.write(data);
    }

    /**
     * Copies the file as it is now, so the version from before this write is not
     * lost.
     *
     * <p>A copy that fails is reported and the save still goes ahead: not keeping
     * the copy is not a reason to lose the change the user has just made.</p>
     */
    private void keepCopy() {
        try {
            if (Files.exists(file)) {
                Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            System.err.println("Could not keep a copy of the list: " + ex.getMessage());
        }
    }
}
