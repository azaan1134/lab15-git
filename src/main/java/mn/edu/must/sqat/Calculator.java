package mn.edu.must.sqat;

/**
 * Лаб 15 — Энгийн тооны машин.
 *
 * <p>add, subtract (эхлэлийн код), multiply, divide (PR #1).</p>
 */
public final class Calculator {

    /** Хоёр тооны нийлбэр. */
    public int add(int a, int b) {
        return a + b;
    }

    /** Хоёр тооны ялгавар. */
    public int subtract(int a, int b) {
        return a - b;
    }

    /** Хоёр тооны үржвэр. */
    public int multiply(int a, int b) {
        return a * b;
    }

    /** Бүхэл хуваалт. b == 0 үед IllegalArgumentException. */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        return a / b;
    }
}
