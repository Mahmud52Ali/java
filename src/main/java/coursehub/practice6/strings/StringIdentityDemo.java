package coursehub.practice6.strings;

public final class StringIdentityDemo {
    private StringIdentityDemo() {
    }

    public static void run() {
        System.out.println("\nЗадание 1. String identity и value");
        String literal = "JAVA";
        String sameLiteral = "JAVA";
        String created = new String("JAVA");
        String compileTimeConcat = "JA" + "VA";
        String runtimeConcat = concatAtRuntime("JA", "VA");
        String internedRuntime = runtimeConcat.intern();

        System.out.println("литералы: == " + (literal == sameLiteral) + ", equals " + literal.equals(sameLiteral));
        System.out.println("new String: == " + (literal == created) + ", equals " + literal.equals(created));
        System.out.println("compile-time concat с литералом: " + (literal == compileTimeConcat));
        System.out.println("runtime concat с литералом: " + (literal == runtimeConcat));
        System.out.println("intern с литералом: " + (literal == internedRuntime));
        System.out.println("Для сравнения текста используйте equals, не ==.");
    }

    private static String concatAtRuntime(String first, String second) {
        return first + second;
    }
}
