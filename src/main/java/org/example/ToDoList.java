import java.io.*;
import java.util.*;

class Task {
    private int id;
    private String text;
    private boolean done;

    public Task(int id, String text) {
        this.id = id;
        this.text = text;
        this.done = false;
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }

    @Override
    public String toString() {
        return id + ". [" + (done ? "X" : " ") + "] " + text;
    }

    public String toFile() {
        return id + ";" + text + ";" + done;
    }

    // Загрузка из строки
    public static Task fromFile(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) return null;

        Task task = new Task(Integer.parseInt(parts[0]), parts[1]);
        task.setDone(Boolean.parseBoolean(parts[2]));
        return task;
    }
}

public class ToDoList {
    private static List<Task> tasks = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static final String FILE = "tasks.txt";
    private static int nextId = 1;

    public static void main(String[] args) {
        loadTasks();
        showMenu();
    }

    private static void showMenu() {
        while (true) {
            System.out.println("\nToDo List");
            System.out.println("1. Показать задачи");
            System.out.println("2. Добавить задачу");
            System.out.println("3. Удалить задачу");
            System.out.println("4. Редактировать задачу");
            System.out.println("5. Выход");
            System.out.print("Выбор: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": showTasks(); break;
                case "2": addTask(); break;
                case "3": removeTask(); break;
                case "4": editTask(); break;
                case "5":
                    saveTasks();
                    System.out.println("До свидания!");
                    return;
                default: System.out.println("Неверный выбор");
            }
        }
    }

    private static void showTasks() {
        System.out.println("\nСписок задач:");
        if (tasks.isEmpty()) {
            System.out.println("Задач нет");
        } else {
            for (Task task : tasks) {
                System.out.println(task);
            }
        }
    }

    private static void addTask() {
        System.out.print("Введите задачу: ");
        String text = scanner.nextLine();
        if (!text.trim().isEmpty()) {
            tasks.add(new Task(nextId++, text));
            saveTasks();
            System.out.println("Задача добавлена");
        }
    }

    private static void removeTask() {
        showTasks();
        if (!tasks.isEmpty()) {
            System.out.print("ID для удаления: ");
            try {
                int id = Integer.parseInt(scanner.nextLine());
                Iterator<Task> it = tasks.iterator();
                while (it.hasNext()) {
                    if (it.next().getId() == id) {
                        it.remove();
                        saveTasks();
                        System.out.println("Задача удалена");
                        return;
                    }
                }
                System.out.println("ID не найден");
            } catch (NumberFormatException e) {
                System.out.println("Неверный ID");
            }
        }
    }

    private static void editTask() {
        showTasks();
        if (!tasks.isEmpty()) {
            System.out.print("ID для редактирования: ");
            try {
                int id = Integer.parseInt(scanner.nextLine());
                for (Task task : tasks) {
                    if (task.getId() == id) {
                        System.out.print("Новый текст: ");
                        String newText = scanner.nextLine();
                        if (!newText.trim().isEmpty()) {
                            task.setText(newText);
                            saveTasks();
                            System.out.println("Задача обновлена");
                        }
                        return;
                    }
                }
                System.out.println("ID не найден");
            } catch (NumberFormatException e) {
                System.out.println("Неверный ID");
            }
        }
    }

    private static void saveTasks() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (Task task : tasks) {
                writer.println(task.toFile());
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private static void loadTasks() {
        File file = new File(FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Task task = Task.fromFile(line);
                if (task != null) {
                    tasks.add(task);
                    if (task.getId() >= nextId) {
                        nextId = task.getId() + 1;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
        }
    }
}
