package org.example.common.utils;

public final class Feistel42 {

    private static final int ROUNDS = 4;

    // 42 bits -> 21 bits + 21 bits
    private static final long MASK = (1L << 21) - 1;

    private static final int[] KEYS = {
            0x13579,
            0x2468A,
            0xABCDE,
            0x54321
    };

    private Feistel42() {
    }

    public static long encrypt(long value) {

        if (value < 0 || value >= (1L << 42)) {
            throw new IllegalArgumentException("Value must fit in 42 bits.");
        }

        long left = value >>> 21;
        long right = value & MASK;

        for (int i = 0; i < ROUNDS; i++) {

            long temp = right;

            right = left ^ roundFunction(right, KEYS[i]);

            right &= MASK;

            left = temp;
        }

        return (left << 21) | right;
    }

    public static long decrypt(long value) {

        if (value < 0 || value >= (1L << 42)) {
            throw new IllegalArgumentException("Value must fit in 42 bits.");
        }

        long left = value >>> 21;
        long right = value & MASK;

        for (int i = ROUNDS - 1; i >= 0; i--) {

            long temp = left;

            left = right ^ roundFunction(left, KEYS[i]);

            left &= MASK;

            right = temp;
        }

        return (left << 21) | right;
    }

    private static long roundFunction(long value, int key) {

        long x = value;

        x ^= key;

        x *= 0x9E3779B1L;

        x ^= (x >>> 13);

        return x & MASK;
    }
}