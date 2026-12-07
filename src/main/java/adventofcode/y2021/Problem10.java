package adventofcode.y2021;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Day 10: Syntax Scoring
 * https://adventofcode.com/2021/day/10
 */
public class Problem10 extends AoCProblem<Long, Problem10> {

    public static void main(String[] args) throws Exception {
        new Problem10().loadResourceAndSolve(false);
    }

    private static Map<Character, Long> ERROR_SCORES = Map.of(
        ')', 3L,
        ']', 57L,
        '}', 1197L,
        '>', 25137L);

    private static Map<Character, Long> COMPLETION_SCORES = Map.of(
        ')', 1L,
        ']', 2L,
        '}', 3L,
        '>', 4L);

    private List<String> lines;


    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();
        lines = reader.lines()
                      .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public Long solvePartOne() throws Exception {
        long result = 0;
        for (String line : lines) {
            Deque<Character> stack = new ArrayDeque<>();
            for (char c : line.toCharArray()) {
                switch (c) {
                    case '(' -> stack.push(')');
                    case '[' -> stack.push(']');
                    case '{' -> stack.push('}');
                    case '<' -> stack.push('>');
                    default -> {
                        char last = stack.pop();
                        if (last != c) {
                            result += ERROR_SCORES.get(c);
                            break;
                        }
                    }
                }
            }
        }
        return result;
    }

    @Override
    public Long solvePartTwo() throws Exception {
        List<Long> result = new ArrayList<>();
        next:
        for (String line : lines) {
            Deque<Character> stack = new ArrayDeque<>();
            for (char c : line.toCharArray()) {
                switch (c) {
                    case '(' -> stack.push(')');
                    case '[' -> stack.push(']');
                    case '{' -> stack.push('}');
                    case '<' -> stack.push('>');
                    default -> {
                        char last = stack.pop();
                        if (last != c) {
                            continue next;
                        }
                    }
                }
            }
            long score = 0;
            while (!stack.isEmpty()) {
                char c = stack.pop();
                score = score * 5 + COMPLETION_SCORES.get(c);
            }
            result.add(score);
        }
        result.sort(Comparator.naturalOrder());
        return result.get(result.size() / 2);
    }
}
