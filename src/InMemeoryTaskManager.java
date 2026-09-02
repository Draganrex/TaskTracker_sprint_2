import java.util.HashMap;
import java.util.Objects;

public class InMemeoryTaskManager implements TaskManager {
    private static int startTaskNumber = 1; // task num for 1st task, will incr by each new task
    static HashMap<Integer, SimpleTasks> simpleTaskTable = new HashMap<>();
    static HashMap<Integer, SubTasks> subTaskTable = new HashMap<>();
    static HashMap<Integer, EpicTasks> epicTaskTable = new HashMap<>();

    @Override
    public int addSimpleTask (String taskName, String taskDescription) {
        int taskID = startTaskNumber;
        SimpleTasks newSimpleTask = new SimpleTasks(taskName, taskDescription, taskID);
        simpleTaskTable.put(taskID, newSimpleTask);
        System.out.println("Создана новая простая задача, ID-номер: " + newSimpleTask.taskID + ", название: "
                + newSimpleTask.taskName + ".");
        int newTaskNumber = taskID + 1;
        setStartTaskNumber(newTaskNumber);
        return startTaskNumber;
    }

    @Override
    public int addEpicTask (String taskName, String taskDescription) {
        int taskID = startTaskNumber;
        EpicTasks newEpicTask = new EpicTasks(taskName, taskDescription, taskID);
        epicTaskTable.put(taskID, newEpicTask);
        System.out.println("Создана новая эпическая задача, ID-номер: " + newEpicTask.taskID + ", название: "
                + newEpicTask.taskName + ".");
        int newTaskNumber = taskID + 1;
        setStartTaskNumber(newTaskNumber);
        return startTaskNumber;
    }

    @Override
    public int addSubTask(String taskName, String taskDescription, Integer epicTaskID, String epicTaskOf) {
        int taskID = startTaskNumber;
        SubTasks newSubTask = new SubTasks(taskName, taskDescription, taskID, epicTaskID, epicTaskOf);
        subTaskTable.put(taskID, newSubTask);
        System.out.println("Создана новая подзадача, ID-номер: " + newSubTask.taskID + ", название: "
                + newSubTask.taskName + ", входит в эпическую задачу с ID-номером: " + newSubTask.epicPartOfID
                + ", под названием: " + newSubTask.epicPartOf + ".");
        EpicTasks epicTasks = epicTaskTable.get(subTaskTable.get(taskID).epicPartOfID);
        changeEpicTaskStatus(epicTasks);
        int newTaskNumber = taskID + 1;
        setStartTaskNumber(newTaskNumber);
        return startTaskNumber;
    }

    @Override
    public void getTasksList () {
        System.out.println("1. Простые задачи.");
        if (simpleTaskTable.isEmpty()) {
            System.out.println("В настоящий момент отсутствуют простые задачи." + '\n');
        } else {
            System.out.println("Список: ");
            int iterSimple = 1;
            for (SimpleTasks simpleTasks : simpleTaskTable.values()) {
                System.out.println(iterSimple + ") " + simpleTasks);
                System.out.println();
                iterSimple++;
            }
        }
        System.out.println("2. Эпические задачи и перечень входящих в них подзадач.");
        if (epicTaskTable.isEmpty()) {
            System.out.println("В настоящий момент отсутствуют эпические задачи и входящие в них подзадачи." + '\n');
        } else {
            System.out.println("Список: ");
            int iterEpic = 1;
            for (EpicTasks epicTasks : epicTaskTable.values()) {
                System.out.println(iterEpic + ") " + epicTasks);
                int countOfSubTasks = checkSubTasksList(epicTasks);
                printSubTaskList(countOfSubTasks, epicTasks);
                iterEpic++;
            }
        }
    }

    @Override
    public int clearAllTaskTables () {
        simpleTaskTable.clear();
        subTaskTable.clear();
        epicTaskTable.clear();
        int newStartTaskNumber = 1;
        setStartTaskNumber(newStartTaskNumber);
        System.out.println("Все задачи удалены.");
        return startTaskNumber;
    }

    @Override
    public void getTaskInfo (int taskNumber) {
        if (simpleTaskTable.containsKey(taskNumber)) {
            System.out.println(simpleTaskTable.get(taskNumber));
        } else if (subTaskTable.containsKey(taskNumber)) {
            System.out.println(subTaskTable.get(taskNumber));
            EpicTasks epicTasks = epicTaskTable.get(subTaskTable.get(taskNumber).epicPartOfID);
            changeEpicTaskStatus(epicTasks);
        } else {
            System.out.println(epicTaskTable.get(taskNumber));
            int countOfSubTasks = checkSubTasksList(epicTaskTable.get(taskNumber));
            printSubTaskList(countOfSubTasks, epicTaskTable.get(taskNumber));
        }
    }

    @Override
    public void removeTask (int taskNumber) {
        if (simpleTaskTable.containsKey(taskNumber)) {
            System.out.println("Простая задача с ID-номером: " + simpleTaskTable.get(taskNumber).taskID
                    + ", под названием: " + simpleTaskTable.get(taskNumber).taskName + " удалена.");
            simpleTaskTable.remove(taskNumber);
        } else if (subTaskTable.containsKey(taskNumber)) {
            System.out.println("Подзадача с ID-номером: " + subTaskTable.get(taskNumber).taskID
                    + ", под названием: " + subTaskTable.get(taskNumber).taskName
                    + ", входящая в состав эпической задачи с ID-номером: "
                    + subTaskTable.get(taskNumber).epicPartOfID + ", под названием: "
                    + subTaskTable.get(taskNumber).epicPartOf + " удалена.");
            EpicTasks epicTasks = epicTaskTable.get(subTaskTable.get(taskNumber).epicPartOfID);
            subTaskTable.remove(taskNumber);
            changeEpicTaskStatus(epicTasks);
        } else {
            System.out.println("Эпическая задача с ID-номером: " + epicTaskTable.get(taskNumber).taskID
                    + ", под названием: " + epicTaskTable.get(taskNumber).taskName
                    + " удалена со всеми содержащимися подзадачами.");

            for (int i = 1; i < startTaskNumber; i++) {
                if (subTaskTable.containsKey(i)) {
                    if (subTaskTable.get(i).epicPartOfID == taskNumber) {
                        subTaskTable.remove(i);
                    }
                }
            }
            epicTaskTable.remove(taskNumber);
        }
    }

    @Override
    public void changeTask (int taskNumber) {
        String taskName;
        String taskDescription;
        String taskStatus;
        String epicPartOf;
        int epicPartOfID;

        if (simpleTaskTable.containsKey(taskNumber)) {
            taskName = simpleTaskTable.get(taskNumber).taskName;
            taskDescription = simpleTaskTable.get(taskNumber).taskDescription;
            taskStatus = simpleTaskTable.get(taskNumber).getTaskStatus(); //getter

            System.out.println(simpleTaskTable.get(taskNumber));

            taskName = Main.changeTaskName(taskName);
            taskDescription = Main.changeTaskDescription(taskDescription);
            SimpleTasks simpleTasks = new SimpleTasks(taskName, taskDescription, taskNumber);
            taskStatus = Main.changeTaskStatus(taskStatus);
            simpleTasks.setTaskStatus(taskStatus);
            simpleTaskTable.put(taskNumber, simpleTasks);

        } else if (subTaskTable.containsKey(taskNumber)) {
            taskName = subTaskTable.get(taskNumber).taskName;
            taskDescription = subTaskTable.get(taskNumber).taskDescription;
            taskStatus = subTaskTable.get(taskNumber).getTaskStatus(); //getter
            epicPartOfID = subTaskTable.get(taskNumber).epicPartOfID;
            epicPartOf = subTaskTable.get(taskNumber).epicPartOf;

            System.out.println(subTaskTable.get(taskNumber));

            taskName = Main.changeTaskName(taskName);
            taskDescription = Main.changeTaskDescription(taskDescription);
            SubTasks subTasks = new SubTasks(taskName, taskDescription, taskNumber, epicPartOfID, epicPartOf);
            taskStatus = Main.changeTaskStatus(taskStatus);
            subTasks.setTaskStatus(taskStatus);
            subTaskTable.put(taskNumber, subTasks);
            EpicTasks epicTasks = epicTaskTable.get(subTasks.epicPartOfID);
            changeEpicTaskStatus(epicTasks);

        } else {
            taskName = epicTaskTable.get(taskNumber).taskName;
            taskDescription = epicTaskTable.get(taskNumber).taskDescription;

            System.out.println(epicTaskTable.get(taskNumber));
            taskName = Main.changeTaskName(taskName);
            taskDescription = Main.changeTaskDescription(taskDescription);
            EpicTasks epicTasks = new EpicTasks(taskName, taskDescription, taskNumber);
            epicTaskTable.put(taskNumber, epicTasks);
            changeSubTasksList(epicTasks, taskNumber);
        }
    }

    private void changeEpicTaskStatus (EpicTasks epicTasks) {
        int count = checkSubTasksList(epicTasks) * 2;
        int coinToChangeStatus = 0;
        String taskStatus = epicTasks.getTaskStatus(); //getter
        for (SubTasks subTasks : subTaskTable.values()) {
            if (subTasks.epicPartOfID == epicTasks.taskID) {
                if (Objects.equals(subTasks.getTaskStatus(), "IN_PROGRESS")) { //getter
                    coinToChangeStatus += 1;
                } else if (Objects.equals(subTasks.getTaskStatus(), "DONE")) { //getter
                    coinToChangeStatus += 2;
                }
            }
        }
        if (coinToChangeStatus == 0) {
            taskStatus = "NEW";
        } else if (coinToChangeStatus == count) {
            taskStatus = "DONE";
        } else taskStatus = "IN_PROGRESS";
        if (!taskStatus.equals(epicTasks.getTaskStatus())) { //getter
            System.out.println("Внимание! Обнаружено, что статус одной или нескольких подзадач, входящих в состав" +
                    " эпической задачи '" + epicTasks.taskID + "' поменялся, а а именно: ");
            if (coinToChangeStatus == 0) {
                System.out.println("В состав задачи более не входят подзадачи либо они все имеют статус 'NEW'.");
            } else if (coinToChangeStatus == count) {
                System.out.println("В состав задачи входят только подзадачи, имеющие статус 'DONE'.");
            } else System.out.println("В состав задачи входит одна или несколько подзадач со статусом 'IN_PROGRESS' " +
                    "или 'DONE' (при этом, не все задачи имеют статус 'DONE').");
            System.out.println("""
                    Желаете обновить статус задачи?
                    \
                    1. - да;
                    \
                    2. - нет;
                    """);
            int menuPoint = Main.checkResetTaskMenuPoint();
            switch (menuPoint) {
                case 1:
                    epicTasks.setTaskStatus(taskStatus);
                    epicTaskTable.put(epicTasks.taskID, epicTasks);
                    System.out.println("Данные записаны." + "\n" + "Текущий статус эпической задачи под названием: '"
                            + epicTasks.taskName + "', с ID-номером: '" + epicTasks.taskID + "':" + "\n"
                            + "'" + epicTasks.getTaskStatus() + "';"); //getter
                    break;
                case 2:
                    System.out.println("Статус эпической задачи под названием: '" + epicTasks.taskName
                            + "', с ID-номером: '" + epicTasks.taskID + "', оставлен без изменений: " + "\n"
                            + "'" + epicTasks.getTaskStatus() + "';"); //getter
                    break;
            }
        }
    }

    private void changeSubTasksList (EpicTasks epicTasks, int taskNumber) {
        for (int i = 1; i < startTaskNumber; i++) {
            if (subTaskTable.containsKey(i)) {
                if (subTaskTable.get(i).epicPartOfID == taskNumber) {
                    SubTasks subTasks = subTaskTable.get(i);
                    String taskStatus = subTaskTable.get(i).getTaskStatus(); //getter
                    SubTasks changedSubTask = new SubTasks(subTasks.taskName, subTasks.taskDescription,
                            subTasks.taskID, subTasks.epicPartOfID, epicTasks.taskName);
                    changedSubTask.setTaskStatus(taskStatus);
                    subTaskTable.put(i, changedSubTask);
                }
            }
        }
    }

    private int checkSubTasksList(EpicTasks epicTasks) {
        int countOfSubTasks = 0;
        for (SubTasks subTasks : subTaskTable.values()) {
            if (Objects.equals(subTasks.epicPartOfID, epicTasks.taskID)) {
                countOfSubTasks++;
            }
        }
        return countOfSubTasks;
    }

    private void printSubTaskList (int countOfSubTasks, EpicTasks epicTasks) {
        if (countOfSubTasks == 0) {
            System.out.println("В настоящий момент эпическая задача не содержит подзадач." + '\n');
        } else {
            System.out.println("В эпическую задачу входит следующее количество подзадач: "
                    + countOfSubTasks + ".");
            System.out.println("Список подзадач:");
            int iterSub = 1;
            for (SubTasks subTasks : subTaskTable.values()) {
                if (Objects.equals(subTasks.epicPartOfID, epicTasks.taskID)) {
                    System.out.println(iterSub + ": ID-номер задачи: " + subTasks.taskID + ", название задачи: "
                            + subTasks.taskName + ".");
                }
                iterSub++;
            }
            System.out.println();
        }
    }

    private static void setStartTaskNumber (int startTaskNumber) {
        InMemeoryTaskManager.startTaskNumber = startTaskNumber;
    }
}
