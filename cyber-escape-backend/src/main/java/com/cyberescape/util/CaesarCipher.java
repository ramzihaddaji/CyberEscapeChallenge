package com.cyberescape.util;

public final class CaesarCipher {

    private CaesarCipher() {}

    public static String encrypt(String text, int shift) {
        return shift(text, shift);
    }

    public static String decrypt(String text, int shift) {
        return shift(text, -shift);
    }

    private static String shift(String text, int shift) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                sb.append((char) ('A' + Math.floorMod(c - 'A' + shift, 26)));
            } else if (c >= 'a' && c <= 'z') {
                sb.append((char) ('a' + Math.floorMod(c - 'a' + shift, 26)));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
