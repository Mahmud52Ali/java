package coursehub.demo;

public final class Task04Finally {
    private Task04Finally() {
    }

    public static void run() {
        System.out.println("\nЗадание 4. try-catch-finally");
        System.out.println("return из try: " + returnFromTry());
        System.out.println("return из catch: " + returnFromCatch());
        try {
            throwFromCatch();
        } catch (IllegalStateException exception) {
            System.out.println("Исключение из catch после finally: " + exception.getMessage());
        }
        try {
            throwFromFinally();
        } catch (IllegalStateException exception) {
            System.out.println("Исключение из finally заменило предыдущее: " + exception.getMessage());
            System.out.println("Первичная ошибка потеряна: " + (exception.getCause() == null));
        }
        System.out.println("finally выполняется перед возвратом или передачей исключения.");
        System.out.println("return в finally заменил бы return из try/catch и мог бы скрыть активное исключение.");
    }

    private static String returnFromTry() {
        try {
            System.out.println("  try: подготовлен return");
            return "значение из try";
        } finally {
            System.out.println("  finally: возврат ещё не завершён");
        }
    }

    private static String returnFromCatch() {
        try {
            throw new IllegalArgumentException("ошибка операции");
        } catch (IllegalArgumentException exception) {
            System.out.println("  catch: подготовлен return");
            return "значение из catch";
        } finally {
            System.out.println("  finally: выполняется после catch");
        }
    }

    private static void throwFromCatch() {
        try {
            throw new IllegalArgumentException("первичная ошибка");
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("новая ошибка из catch", exception);
        } finally {
            System.out.println("  finally: выполняется и при throw");
        }
    }

    private static void throwFromFinally() {
        try {
            throw new IllegalArgumentException("исходная ошибка из try");
        } finally {
            throw new IllegalStateException("новая ошибка из finally");
        }
    }
}
