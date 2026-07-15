package org.example.common.utils;

import org.springframework.stereotype.Component;

@Component
public class Jumbler {

    /**
     * Fixed permutation for a 7-character code.
     *
     * Original indexes:
     * 0 1 2 3 4 5 6
     *
     * Jumbled indexes:
     * 3 0 5 1 6 2 4
     */
    private static final int[] PERMUTATION = {3, 0, 5, 1, 6, 2, 4};

    public String jumble(String code) {

        if (code == null || code.length() != 7) {
            throw new IllegalArgumentException(
                    "Short code must contain exactly 7 characters.");
        }

        char[] input = code.toCharArray();
        char[] output = new char[7];

        for (int i = 0; i < 7; i++) {
            output[i] = input[PERMUTATION[i]];
        }

        return new String(output);
    }
}