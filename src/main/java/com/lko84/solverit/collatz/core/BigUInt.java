package com.lko84.solverit.collatz.core;

import com.google.common.primitives.Ints;

import java.util.Arrays;

public final class BigUInt implements Comparable<BigUInt>{

    private final int[] digits; // little-endian

    static final int BASE = 1_000_000_000;
    static final int BASE_DIGITS = 9;

    public static final BigUInt ZERO = new BigUInt(new int[]{0});
    public static final BigUInt ONE = new BigUInt(new int[]{1});
    public static final BigUInt TEN_THOUSAND =  new BigUInt(new int[]{10000});
    public static final BigUInt MAX_INT =  new BigUInt(new int[]{Integer.MAX_VALUE});

    BigUInt(int[] digits) { this.digits = Arrays.copyOf(digits, digits.length);}

    public static BigUInt parseString(String input) {
        if (input.isBlank()) return ZERO;

        input = input.trim().replaceFirst("^0+", "");
        if (input.isEmpty()) return ZERO;

        int[] digits = new int[(input.length() + BASE_DIGITS - 1)/BASE_DIGITS];
        int index = 0;
        for (int i = input.length(); i > 0; i -= BASE_DIGITS) {
            int start = Math.max(0, i - BASE_DIGITS);
            String chunk = input.substring(start, i);
            if (chunk.charAt(0)=='-') throw new NumberFormatException("Negative not supported");
            digits[index++] = Integer.parseInt(chunk);
        }

        return new BigUInt(digits);
    }

    boolean isOne() {
        return digits.length==1 && digits[0] == 1;
    }
    boolean isEven() {
        return (digits[0] & 1) == 0;
    }

    // divide by 2
    BigUInt divideBy2() {
        int[] res = new int[digits.length];
        int carry = 0;
        for (int i = digits.length - 1; i >= 0; i--) {
            long cur = digits[i] + (long)carry * BASE;
            res[i] = (int)(cur / 2);
            carry = (int)(cur % 2);
        }
        return new BigUInt(normalize(res));
    }

    // multiply by 3 and add 1, returns new BigUInt
    BigUInt multiply3Add1() {
        int[] res = new int[digits.length];
        long carry = 1; // adding 1
        for (int i = 0; i < digits.length; i++) {
            long cur = (long)digits[i] * 3 + carry;
            res[i] = (int)(cur % BASE);
            carry = cur / BASE;
        }
        if (carry > 0) {
            res = Arrays.copyOf(res, res.length + 1);
            res[res.length-1] = (int)carry;
        }
        return new BigUInt(res);
    }

    public BigUInt add(BigUInt o) {
        int max = Math.max(this.digits.length, o.digits.length);
        int[] res = new int[max];

        long carry = 0;
        for (int i = 0; i < max; i++) {
            long sum = carry;
            if (i < this.digits.length) sum += this.digits[i] & 0xFFFFFFFFL;
            if (i < o.digits.length)    sum += o.digits[i] & 0xFFFFFFFFL;
            res[i] = (int)(sum % BASE);
            carry = sum / BASE;
        }
        if (carry > 0) {
            res = Arrays.copyOf(res, res.length + 1);
            res[res.length-1] = (int)carry;
        }

        return new BigUInt(res);
    }

    public BigUInt subtract(BigUInt o) {
        if (this.compareTo(o) < 0)
            throw new ArithmeticException("Negative result in BigUInt subtraction");

        int[] res = new int[this.digits.length];
        long borrow = 0;

        for (int i = 0; i < this.digits.length; i++) {
            long diff = (this.digits[i] & 0xFFFFFFFFL) - borrow;
            if (i < o.digits.length) diff -= (o.digits[i] & 0xFFFFFFFFL);

            if (diff < 0) {
                diff += BASE;
                borrow = 1;
            } else {
                borrow = 0;
            }

            res[i] = (int) diff;
        }

        return new BigUInt(normalize(res));
    }


    private static int[] normalize(int[] in){
        int newLength = in.length;
        while (newLength > 1 && in[newLength - 1] == 0) newLength--;

        return Arrays.copyOf(in, newLength);
    }


    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(digits[digits.length - 1]);
        for (int i = digits.length - 2; i >= 0; i--) {
            String part = Integer.toString(digits[i]);
            // pad with zeros
            for (int k = part.length(); k < 9; k++) sb.append('0');
            sb.append(part);
        }
        return sb.toString();
    }

    // clamp to int, returning Integer.MAX_VALUE if the BigUInt is too large
    public int toClampedInt() {
        if (digits == null || digits.length == 0) return 0;

        long acc = 0L;
        for (int i = digits.length - 1; i >= 0; i--) {
            int chunk = digits[i];                // 0 <= chunk < BASE
            // Check if acc * BASE + chunk > Integer.MAX_VALUE
            long limit = Integer.MAX_VALUE;
            // (limit - chunk) / BASE is safe because both are non-negative and in long
            if (acc > (limit - chunk) / (long) BASE) return Integer.MAX_VALUE;
            acc = acc * (long) BASE + (long) chunk;
        }
        return (int) acc;
    }

    // clamp to long, returning Long.MAX_VALUE if the BigUInt is too large
    public long toClampedLong() {
        if (digits == null || digits.length == 0) return 0L;

        long acc = 0L;
        for (int i = digits.length - 1; i >= 0; i--) {
            int chunk = digits[i];
            long limit = Long.MAX_VALUE;
            if (acc > (limit - chunk) / (long) BASE) return Long.MAX_VALUE;
            acc = acc * (long) BASE + (long) chunk;
        }
        return acc;
    }


    @Override
    public int compareTo(BigUInt o) {
        int out = 0;

        if ((out = Integer.compare(this.digits.length, o.digits.length)) != 0 ) return out;

        for (int i = this.digits.length -1 ; i>=0; i--) {
            if ((out = Integer.compare(this.digits[i], o.digits[i])) != 0 ) return out;
        }
        return out;
    }
}
