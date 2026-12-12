package coursehub.demo;

import java.util.List;

public final class Task02ExceptionChoices {
    private record Choice(String situation, String decision, String reason) {
    }

    private Task02ExceptionChoices() {
    }

    public static void run() {
        System.out.println("\nЗадание 2. Checked или unchecked");
        List<Choice> choices = List.of(
                new Choice("Отрицательный индекс метода", "unchecked: IllegalArgumentException", "Исправляет вызывающий код"),
                new Choice("Не найден необязательный файл", "Optional или значение по умолчанию", "Отсутствие ожидаемо"),
                new Choice("Не найден обязательный файл", "checked: IOException", "Операция ввода может завершиться отказом"),
                new Choice("Курс уже заполнен", "checked: EnrollmentRejectedException", "Вызывающий код выбирает другой курс"),
                new Choice("Истёк сетевой таймаут", "checked: SocketTimeoutException", "Можно повторить запрос с лимитом"),
                new Choice("Сеть недоступна", "checked: ConnectException", "Инфраструктура может восстановиться"),
                new Choice("Нарушен внутренний переход состояния", "unchecked: IllegalStateException", "Программа вызвала метод в неверном состоянии"),
                new Choice("Обязательная конфигурация отсутствует", "unchecked: ошибка запуска", "Сервис нельзя корректно запустить"),
                new Choice("Конфигурация содержит неверное значение", "unchecked: IllegalArgumentException", "Исправляют настройки"),
                new Choice("Недостаток памяти", "OutOfMemoryError", "Обычная обработка не гарантирует восстановление")
        );
        for (int index = 0; index < choices.size(); index++) {
            Choice choice = choices.get(index);
            System.out.printf("%2d. %s — %s. %s.%n", index + 1, choice.situation(), choice.decision(), choice.reason());
        }
    }
}
