import java.io.Serializable;

public class SimpleTasks implements Serializable {
    String taskName;
    private String taskType = "Simple";
    String taskDescription;
    int taskID;
    String taskStatus;

    public SimpleTasks(String taskName, String taskDescription, Integer taskID) {
        this.taskName = taskName;
        this.taskDescription = taskDescription;
        this.taskID = taskID;
        this.taskStatus = "NEW";
    }

    public void setTaskStatus(String taskStatus) {
        this.taskStatus = taskStatus;
    }

    public String getTaskStatus() {
        return taskStatus;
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

