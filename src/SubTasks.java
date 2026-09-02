import java.io.Serializable;

public class SubTasks extends SimpleTasks implements Serializable {
    private String taskType = "Sub-task";
    String epicPartOf;
    int epicPartOfID;

    public SubTasks(String taskName, String taskDescription, Integer taskID, Integer epicPartOfID, String epicPartOf) {
        super(taskName, taskDescription, taskID);
        this.epicPartOfID = epicPartOfID;
        this.epicPartOf = epicPartOf;
    }

    @Override
    public String toString() {
        return "Название задачи: '" + taskName + '\'' + ";" + '\n'
                + "Номер задачи: '" + taskID + '\'' + ";" + '\n'
                + "Тип задачи: '" + taskType + '\'' + ";" + '\n'
                + "Задача входит в следующую эпическую задачу: '" + epicPartOf + '\'' + ";" + '\n'
                + "Номер эпической задачи, в которую входит текущая задача: '" + epicPartOfID + '\'' + ";" + '\n'
                + "Описание задачи: '" + taskDescription + '\'' + ";" + '\n'
                + "Статус задачи: '" + taskStatus + '\'' + ";" + '\n';
    }
}