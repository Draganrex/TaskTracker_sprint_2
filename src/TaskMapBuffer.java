import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Objects;

public class TaskMapBuffer implements Serializable {
    HashMap<Integer, SimpleTasks> bufferSimpleTaskTable = new HashMap<>();
    HashMap<Integer, SubTasks> bufferSubTaskTable = new HashMap<>();
    HashMap<Integer, EpicTasks> bufferEpicTaskTable = new HashMap<>();

    public TaskMapBuffer(HashMap<Integer, SimpleTasks> bufferSimpleTaskTable,
                         HashMap<Integer, SubTasks> bufferSubTaskTable,
                         HashMap<Integer, EpicTasks> bufferEpicTaskTable) {
        this.bufferSimpleTaskTable = bufferSimpleTaskTable;
        this.bufferSubTaskTable = bufferSubTaskTable;
        this.bufferEpicTaskTable = bufferEpicTaskTable;
    }

    public void loadTablesFromSave () {
        InMemeoryTaskManager.simpleTaskTable = new HashMap<>(this.bufferSimpleTaskTable);
        InMemeoryTaskManager.subTaskTable = new HashMap<>(this.bufferSubTaskTable);
        InMemeoryTaskManager.epicTaskTable = new HashMap<>(this.bufferEpicTaskTable);

    }

    @Override
    public String toString() {
        return "TaskMapBuffer{" +
                "bufferSimpleTaskTable=" + bufferSimpleTaskTable +
                ", bufferSubTaskTable=" + bufferSubTaskTable +
                ", bufferEpicTaskTable=" + bufferEpicTaskTable +
                '}';
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        TaskMapBuffer that = (TaskMapBuffer) object;
        return Objects.equals(bufferSimpleTaskTable, that.bufferSimpleTaskTable) && Objects.equals(bufferSubTaskTable,
                that.bufferSubTaskTable) && Objects.equals(bufferEpicTaskTable, that.bufferEpicTaskTable);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bufferSimpleTaskTable, bufferSubTaskTable, bufferEpicTaskTable);
    }

    public void saveProgress () {
        if (AccountManager.accountName != null) {
            Path savePath = Paths.get(AccountManager.savesDirPath.toString(), (AccountManager.accountName
                    + ".dat"));
            try (ObjectOutputStream ois = new ObjectOutputStream(new FileOutputStream(savePath.toString()))) {
                ois.writeObject(new TaskMapBuffer(InMemeoryTaskManager.simpleTaskTable,
                        InMemeoryTaskManager.subTaskTable,
                        InMemeoryTaskManager.epicTaskTable));
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
