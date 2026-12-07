package adventofcode.y2020;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;

/**
 * Day 25: Combo Breaker
 * https://adventofcode.com/2020/day/25
 */
public class Problem25 extends AoCProblem<Long, Problem25> {

    public static void main(String[] args) throws Exception {
        new Problem25().loadResourceAndSolve(false);
    }

    static final long MODULE = 20201227;
    static final long SUBJECT_NUMBER = 7;
    long cardPublicKey;
    long doorPublicKey;

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();
        cardPublicKey = Long.parseLong(reader.readLine());
        doorPublicKey = Long.parseLong(reader.readLine());
    }

    @Override
    public Long solvePartOne() throws Exception {
        long n;

        n = 1;
        int cardLoopSize = 0;
        while (n != cardPublicKey) {
            n = (n * SUBJECT_NUMBER) % MODULE;
            cardLoopSize++;
        }

        n = 1;
        int doorLoopSize = 0;
        while (n != doorPublicKey) {
            n = (n * SUBJECT_NUMBER) % MODULE;
            doorLoopSize++;
        }

        // card encryption key
        n = 1;
        for (int i = 0; i < cardLoopSize; ++i) {
            n = (n * doorPublicKey) % MODULE;
        }
        long cardEncryptionKey = n;

        // door encryption key
        n = 1;
        for (int i = 0; i < doorLoopSize; ++i) {
            n = (n * cardPublicKey) % MODULE;
        }
        long doorEncryptionKey = n;

        if (cardEncryptionKey != doorEncryptionKey)
            throw new IllegalStateException();

        return doorEncryptionKey;
    }
}
