import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main (String[] args) throws IOException {
        InMemeoryTaskManager manager = new InMemeoryTaskManager();

        try {
            AccountManager.printAccountMenu();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        AccountManager.accountMenu();

        printMenu();
        int menuPoint = checkIfDigit();

        while (menuPoint != 0) {
            switch (menuPoint) {
                case 1:
                    manager.getTasksList();
                    break;
                case 2:
                    manager.clearAllTaskTables();
                    break;
                case 3, 5, 6:
                    makeOperationToTask(menuPoint, manager);
                    break;
                case 4:
                    String taskName = "";
                    String taskDescription = "";

                    System.out.println("""
                            Выберите тип задачи:
                            \
                            1 - простая (не содержит в себе подзадач);
                            \
                            2 - эпическая задача (включает в себя несколько подзадач);
                            \
                            3 - подзадача (входит в состав эпической задачи);""");
                    int taskType = checkIfDigit();

                    while (taskType < 1 || taskType > 3) {
                        System.out.println("Ошибка: некорректный вариант. Повторите попытку ввода.");
                        taskType = checkIfDigit();
                    }

                    switch (taskType) {
                        case 1:
                            taskName = writeTaskName();
                            taskDescription = writeTaskDescription();
                            manager.addSimpleTask(taskName, taskDescription);
                            break;
                        case 2:
                            taskName = writeTaskName();
                            taskDescription = writeTaskDescription();
                            manager.addEpicTask(taskName, taskDescription);
                            break;
                        case 3:
                            if (manager.epicTaskTable.isEmpty()) {
                                System.out.println("В настоящий момент не создано ни одной эпической задачи." + '\n'
                                        + "Создайте эпическую задачу и повторите снова.");
                            } else {
                                System.out.println("Укажите номер эпической задачи.");
                                int epicTaskID = checkIfDigit();

                                while (!manager.epicTaskTable.containsKey(epicTaskID)) {
                                    System.out.println("Ошибка: эпической задачи с указанным номером не существует."
                                            + '\n' + " Повторите попытку ввода.");
                                    epicTaskID = checkIfDigit();
                                }
                                taskName = writeTaskName();
                                taskDescription = writeTaskDescription();
                                String epicTaskName = manager.epicTaskTable.get(epicTaskID).taskName;
                                manager.addSubTask(taskName, taskDescription, epicTaskID, epicTaskName);
                            }
                            break;
                        default:
                    }
                break;
                default: System.out.println("Ошибка: некорректный вариант. Повторите попытку ввода.");
            }

            if (!AccountManager.accountName.equals(null)) {
                TaskMapBuffer buffer = new TaskMapBuffer(InMemeoryTaskManager.simpleTaskTable,
                        InMemeoryTaskManager.subTaskTable, InMemeoryTaskManager.epicTaskTable);
                buffer.saveProgress();
            }

            System.out.println();
            printMenu();
            menuPoint = checkIfDigit();
        }
        System.out.println();
        System.out.println("Программа завершена.");
    }

    private static void printMenu () {
        System.out.println("""
                Выберите соответствующий вариант в меню*:
                \
                1 - Получить список всех задач.
                \
                2 - Удалить все существующие задач.
                \
                3 - Получить информацию о задаче по идентификатору.
                \
                4 - Создать задачу.
                \
                5 - Обновить задачу по идентификатору.
                \
                6 - Удалить задачу по идентификатору.
                \
                0 - Выйти из приложения.
                \
                * выбор осуществляется посредством ввода чисел, стоящих напротив интересующего варианта, в консоль.
                """);
    }

    public static Integer checkIfDigit () {
        Scanner scanner = new Scanner(System.in);
        int number = 0;
        boolean isValid = false;
        while (!isValid) {
            String a = scanner.next();
            try {
                number = Integer.parseInt(a);
                isValid = true;
            } catch (NumberFormatException e) {
                System.out.println(e.getMessage());
                System.out.println("Ошибка: введено не число либо введенное значение выходит за пределы диапазона."
                        + "\n" + "Повторите попытку ввода.");
            }
        }
        return number;
    }

    public static String writeTaskName () {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите название задачи.");
        String taskName = scanner.nextLine();
        return taskName;
    }

    public static String writeTaskDescription () {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Введите описание задачи.");
        String taskDescription = scanner.nextLine();
        return taskDescription;
    }

    //add manager variable to argument of method, replace Manager to manager links
    public static void makeOperationToTask (int menuPoint, InMemeoryTaskManager manager) {
        int taskNumber;
        if (manager.simpleTaskTable.isEmpty() && manager.subTaskTable.isEmpty()
        && manager.epicTaskTable.isEmpty()) {
            System.out.println("Ошибка: в настоящий момент отсутствуют задачи.");
            taskNumber = 0;
        } else {
            System.out.println("Введите ID-номер задачи.");
            taskNumber = checkIfDigit();

            while (taskNumber < 1 || (!manager.simpleTaskTable.containsKey(taskNumber)
                    && !manager.subTaskTable.containsKey(taskNumber)
                    && !manager.epicTaskTable.containsKey(taskNumber))) {
                System.out.println("Ошибка, задачи с таким ID-номером не существует, повторите ввод.");
                taskNumber = checkIfDigit();
            }
        }
        if (taskNumber != 0) {
            switch (menuPoint) {
                case 3:
                    manager.getTaskInfo(taskNumber);
                    break;
                case 5:
                    manager.changeTask(taskNumber);
                    break;
                case 6:
                    manager.removeTask(taskNumber);
                    break;
            }
        }
    }

    public static String changeTaskName(String taskName) {
        System.out.println("""
                    Желаете поменять название переменной?
                    1 - да;
                    2 - нет.
                    """);
        int menuTaskPoint = checkResetTaskMenuPoint();
        switch (menuTaskPoint) {
            case 1:
                taskName = writeTaskName();
                break;
            case 2:
                break;
            default:
        }
        return taskName;
    }

    public static String changeTaskDescription (String taskDescription) {
        System.out.println("""
                    Желаете поменять описание переменной?
                    \
                    1 - да;
                    \
                    2 - нет.
                    """);
        int menuTaskPoint = checkResetTaskMenuPoint();
        switch (menuTaskPoint) {
            case 1:
                taskDescription = writeTaskName();
                break;
            case 2:
                break;
            default:
        }
        return taskDescription;
    }

    public static String changeTaskStatus (String taskStatus) {
        System.out.println("""
                    Желаете поменять статус переменной?
                    \
                    1 - да;
                    \
                    2 - нет.
                    """);
        int menuTaskPoint = checkResetTaskMenuPoint();
        switch (menuTaskPoint) {
            case 1:
                System.out.println("""
                        Выберите новый статус переменной:
                        \
                        1. "NEW";
                        \
                        2. "IN_PROGRESS";
                        \
                        3. "DONE";
                        
                        """);
                int statusTaskMenu = checkIfDigit();
                while (statusTaskMenu < 1 || statusTaskMenu > 3) {
                    System.out.println("Ошибка: некорректный вариант. Повторите попытку ввода.");
                    statusTaskMenu = checkIfDigit();
                }
                switch (statusTaskMenu) {
                    case 1:
                        taskStatus = "NEW";
                        break;
                    case 2:
                        taskStatus = "IN_PROGRESS";
                        break;
                    case 3:
                        taskStatus = "DONE";
                        break;
                    default:
                }
                break;
            case 2:
                break;
            default:
        }
        return taskStatus;
    }

    public static int checkResetTaskMenuPoint () {
        int menuTaskNamePoint = checkIfDigit();
        while (menuTaskNamePoint < 1 || menuTaskNamePoint > 2) {
            System.out.println("Ошибка: некорректный вариант. Повторите попытку ввода.");
            menuTaskNamePoint = checkIfDigit();
        }
        return menuTaskNamePoint;
    }
}