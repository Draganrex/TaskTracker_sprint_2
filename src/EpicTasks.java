import java.io.Serializable;

public class EpicTasks extends SimpleTasks implements Serializable {
    private String taskType = "Epic task";

    public EpicTasks (String taskName, String taskDescription, Integer taskID) {
        super(taskName, taskDescription, taskID);

    }

    @Override
    public String toString() {
        return "Название задачи: '" + taskName + '\'' + ";" + '\n'
                + "Номер задачи: '" + taskID + '\'' + ";" + '\n'
                + "Тип задачи: '" + taskType + '\'' + ";" + '\n'
                + "Описание задачи: '" + taskDescription + '\'' + ";" + '\n'
                + "Статус задачи: '" + taskStatus + '\'' + ";" + '\n';
    }
}