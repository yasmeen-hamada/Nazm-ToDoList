package todolist.core;

import java.io.IOException;
import java.util.List;

/**
 * What the rest of the program is allowed to do with the saved list: ask whether
 * it is there, read it, and write it. Nothing in this interface mentions a file,
 * a folder or a file-system exception, so the task list never learns where the
 * tasks are kept and another kind of storage could be added without touching it.
 *
 * <p>{@link FileTaskStore} is the class that implements it today.</p>
 *
 * @author To-Do List team
 */
public interface TaskStore {

    /** True when something has already been saved. */
    boolean exists();

    /**
     * Reads the saved lines.
     *
     * @return one entry per saved line
     * @throws IOException when the file cannot be read
     */
    List<String> readLines() throws IOException;

    /**
     * Replaces the whole saved file with the given text.
     *
     * @param data the complete file content
     * @throws IOException when the file cannot be written
     */
    void write(String data) throws IOException;
}
