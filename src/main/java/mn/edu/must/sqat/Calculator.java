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

    /**
     * Хоёр тооны үржвэр.
     *
     * <p>add, subtract-тай адил int-ийн хүрээнээс хэтэрвэл Java-ийн дүрмээр эргэж
     * (overflow) шилжинэ — шалгалт хийхгүй.</p>
     */
    public int multiply(int a, int b) {
        return a * b;
    }

    /**
     * Бүхэл хуваалт: үр дүн 0 руу тайрагдана (divide(-7, 2) == -3, -4 биш).
     *
     * @throws IllegalArgumentException b == 0 үед
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        return a / b;
    }

    /** a нь b-ийн хэдэн хувь вэ. b == 0 үед 0 буцаана. */
    public double percentOf(int a, int b) {
        if (b == 0) {
            return 0;
        }
        return a * 100.0 / b;
    }
}
