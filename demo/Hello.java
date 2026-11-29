package demo;

public class Hello {
    public static void main(String[] args) {
        System.out.println("hello from DashO demo: " + greet("world"));
    }

    static String greet(String who) {
        return "Hello, " + who + "!";
    }
}
