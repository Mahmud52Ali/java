package coursehub.practice6.strings;

public final class ReportBuilder {
    private static final int ROW_COUNT = 10_000;

    private ReportBuilder() {
    }

    public static void run() {
        System.out.println("\nЗадание 2. Сборка строки");
        long plusStarted = System.nanoTime();
        String plusResult = buildWithPlus(ROW_COUNT);
        long plusElapsed = System.nanoTime() - plusStarted;

        long builderStarted = System.nanoTime();
        String builderResult = buildWithStringBuilder(ROW_COUNT);
        long builderElapsed = System.nanoTime() - builderStarted;

        System.out.println("строк=" + ROW_COUNT + ", результаты совпадают=" + plusResult.equals(builderResult));
        System.out.println("+ в цикле: " + plusElapsed / 1_000_000 + " мс");
        System.out.println("StringBuilder: " + builderElapsed / 1_000_000 + " мс");
        System.out.println("Это один учебный запуск, не JMH; String неизменяем, поэтому + создаёт новые промежуточные строки.");
    }

    public static String buildWithPlus(int rowCount) {
        String result = "";
        for (int index = 0; index < rowCount; index++) {
            result += "Курс " + index + '\n';
        }
        return result;
    }

    public static String buildWithStringBuilder(int rowCount) {
        StringBuilder result = new StringBuilder(rowCount * 12);
        for (int index = 0; index < rowCount; index++) {
            result.append("Курс ").append(index).append('\n');
        }
        return result.toString();
    }
}
