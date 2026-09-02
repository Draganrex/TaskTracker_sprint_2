import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AccountManager implements Serializable {
    static Path savesDirPath = Paths.get("", "Saves");
    static String accountName;

    public static void setAccountName(String accountName) {
        AccountManager.accountName = accountName;
    }

    public static void printAccountMenu() throws IOException {
        if (!Files.exists(savesDirPath)) {
            try {
                Files.createDirectory(savesDirPath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        if (Files.list(savesDirPath).count() == 0) {
            System.out.println("""
                    Добрый день!
                    \
                    В настоящий момент не создано ни одной учетной записи.
                    \
                    Вы можете создать учетную запись либо продолжить без авторизации.*
                    \
                    1 - Продолжить без авторизации.
                    \
                    2 - Создать учетную запись.
                    \
                    *для продолжения необходимо ввести в консоль одну из предложенных выше цифр;
                    \
                    попытка ввести иные комбинации может привести к ошибке!
                    """);
        } else {
            System.out.println("""
                    Добрый день! Необходимо пройти авторизацию.
                    \
                    Пожалуйста, выберите способ из предложенных ниже*:
                    \
                    1 - Продолжить без авторизации/перейти в меню (если уже авторизованы ранее); **
                    \
                    2 - Создать новую учетную запись;
                    \
                    3 - Загрузить существующую учетную запись;
                    \
                    4 - Удалить учетную запись.
                    \
                    * для продолжения необходимо ввести в консоль одну из предложенных выше цифр;
                    \
                    попытка ввести иные комбинации может привести к ошибке!
                    \
                    ** - Без авторизации прогресс не будет сохранен.
                    """);
        }
    }

    public static String accountMenu () {
        InMemeoryTaskManager manager = new InMemeoryTaskManager();
        int accountMenuPoint = Main.checkIfDigit();

        try {
            if (Files.list(savesDirPath).count() == 0) {
                switch (accountMenuPoint) {
                    case 1:
                        accountName = null;
                        manager.clearAllTaskTables();
                        break;
                    case 2:
                        accountName = createAccount();
                        break;
                }
            } else { switch (accountMenuPoint) {
                case 1:
                    accountName = null;
                    manager.clearAllTaskTables();
                    break;
                case 2:
                    accountName = createAccount();
                    break;
                case 3, 4:
                    setAccountName(enterOrDeleteAccount(accountMenuPoint));
                    break;

            }

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return accountName;
    }

    public static String createAccount() throws IOException {
        System.out.println("""
                * Название должно соответствовать следующим требованиям:
                \
                - состоять не менее, чем из 4, не более, чем из 10 символов;
                \
                - может включать в себя лишь латинские строчные и прописные буквы и цифры;
                \
                - не допускается использование иных символов, в т.ч. пробельных.
                """);

        Scanner scanner = new Scanner(System.in); // to get info from console
        Pattern pattern = Pattern.compile("[^a-zA-Z_0-9]"); // to set pattern
        String accountName = "";
        String testName;
        boolean coorectName = false;
        boolean isItSameName = false;
        Matcher matcher;

        while (!coorectName) {
            testName = scanner.nextLine();
            matcher = pattern.matcher(testName);

            if (Files.list(savesDirPath).count() != 0) {
                for (File file : savesDirPath.toFile().listFiles()) {
                    String name = file.getName().substring(0, file.getName().indexOf("."));
                    if (testName.equals(name)) {
                        isItSameName = true;
                    }
                }
            }

            if (matcher.find()) {
                System.out.println("Название учетной записи содержит недопустимые символы. Повторите ввод.");
            } else if (testName.length() < 4 || testName.length() > 10) {
                System.out.println("Название учетной записи содержит недопустимое количество символов. Повторите ввод.");
            } else if (isItSameName) {
                System.out.println("Название учетной записи уже занято, повторите ввод.");
            } else {
                accountName = testName;
                coorectName = true;
                Path saveFilePath = Paths.get(savesDirPath.toString(), accountName + ".dat");

                if (!Files.exists(saveFilePath)) {
                    try {
                        Files.createFile(saveFilePath);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    break;
                }

            }
        }
        return accountName;
    }

    public static String enterOrDeleteAccount(int accountPoint) {
        System.out.println("Выберите учетную запись:");
        for (File file : savesDirPath.toFile().listFiles()) {
            String name = file.getName().substring(0, file.getName().indexOf("."));
            System.out.println("- " + name + ";");
        }

        System.out.println("""
                \
                Для выбора варианта введите его в консоль и нажмите \"Enter\".
                \
                * В случае некорректного ввода программа выдаст ошибку.
                """);

        boolean isCorrectName = false;
        Scanner scanner = new Scanner(System.in);
        String testName;
        while (!isCorrectName) {
            testName = scanner.nextLine();

            for (File file : savesDirPath.toFile().listFiles()) {
                String name = file.getName().substring(0, file.getName().indexOf("."));
                if (testName.equals(name)) {
                    isCorrectName = true;
                }
            }

            if (isCorrectName) {
                Path loadFromPath = Paths.get(savesDirPath.toString(), (testName + ".dat"));

                switch (accountPoint) {
                    case 3:
                        accountName = testName;
                        accountLoad(loadFromPath);
                        System.out.println("Вы вошли в учетную запись: " + accountName + ".");
                        break;
                    case 4:
                        accountDelete(loadFromPath, testName);
                        break;
                }

            } else {
                System.out.println("""
                        К сожалению, учетной записи с таким именем не существует. Попробуйте снова.
                        """);
            }
        }
        return accountName;
    }

    private static void accountLoad (Path loadFromPath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(loadFromPath.toString()))){
            TaskMapBuffer buffer = (TaskMapBuffer) ois.readObject();
            buffer.loadTablesFromSave();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void accountDelete (Path loadFromPath, String accountName) {
        try {
            Files.deleteIfExists(loadFromPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Учетная запись под названием: " + accountName + " удалена.");

    }
}
