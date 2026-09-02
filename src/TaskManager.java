public interface TaskManager {
    int addSimpleTask(String taskName, String taskDescription);

    int addEpicTask(String taskName, String taskDescription);

    int addSubTask(String taskName, String taskDescription, Integer epicTaskID, String epicTaskOf);

    void getTasksList();

    int clearAllTaskTables();

    void getTaskInfo(int taskNumber);

    void removeTask (int taskNumber);

    void changeTask (int taskNumber);
}
