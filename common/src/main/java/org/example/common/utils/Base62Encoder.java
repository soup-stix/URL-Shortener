package org.example.common.utils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Base62Encoder {

    private static final char[] ALPHABET =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
                    .toCharArray();

    public static String encode(long value) {

        char[] out = new char[7];

        for (int i = 6; i >= 0; i--) {
            out[i] = ALPHABET[(int)(value % 62)];
            value /= 62;
        }

        log.info("Base62Encoder: new encoded string " + out);
        return new String(out);
    }

}