package adventofcode.y2021;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;

import java.io.BufferedReader;
import java.util.*;

/**
 * Day 8: Seven Segment Search
 * https://adventofcode.com/2021/day/8
 */
public class Problem08 extends AoCProblem<Long, Problem08> {

    public static void main(String[] args) throws Exception {
        new Problem08().loadResourceAndSolve(false);
    }

    class Data {

        String[] sequence;
        String[] value;
    }

    List<Data> dataList = new ArrayList<>();

    @Override
    public void processInput(AoCInput input) throws Exception {
        BufferedReader reader = input.newReader();
        reader.lines()
              .forEach(line -> {
                  String[] parts = line.split(" \\| ");
                  Data data = new Data();
                  data.sequence =
                      Arrays.stream(parts[0].split(" "))
                            .map(str -> {
                                char[] chars = str.toCharArray();
                                Arrays.sort(chars);
                                return new String(chars);
                            })
                            .toArray(String[]::new);
                  data.value =
                      Arrays.stream(parts[1].split(" "))
                            .map(str -> {
                                char[] chars = str.toCharArray();
                                Arrays.sort(chars);
                                return new String(chars);
                            })
                            .toArray(String[]::new);
                  dataList.add(data);
              });
    }

    @Override
    public Long solvePartOne() throws Exception {
        long result = 0;
        for (Data data : dataList) {
            result += Arrays.stream(data.value)
                            .filter(str ->
                                str.length() == 2
                                    || str.length() == 3
                                    || str.length() == 4
                                    || str.length() == 7)
                            .count();
        }
        return result;
    }

    @Override
    public Long solvePartTwo() throws Exception {
        long result = 0;
        for (Data data : dataList) {
            Map<String, Integer> map = decode(data.sequence);
            for (int i = 0; i < data.value.length; ++i) {
                String digit = data.value[data.value.length - 1 - i];
                long value = map.get(digit) * (long) Math.pow(10, i);
                result += value;
            }
        }
        return result;
    }


    private Map<String, Integer> decode(String[] sequence0) {
        List<String> sequence = new ArrayList<>(Arrays.asList(sequence0));

        // simple patterns
        String digit1 = sequence.stream().filter(s -> s.length() == 2).findFirst().get();
        sequence.remove(digit1);
        String digit7 = sequence.stream().filter(s -> s.length() == 3).findFirst().get();
        sequence.remove(digit7);
        String digit4 = sequence.stream().filter(s -> s.length() == 4).findFirst().get();
        sequence.remove(digit4);
        String digit8 = sequence.stream().filter(s -> s.length() == 7).findFirst().get();
        sequence.remove(digit8);

        String p4n1 = diff(digit4, digit1);

        // 2, 3, 5 -> 5 segments
        String digit3 = sequence
            .stream()
            .filter(s -> s.length() == 5)
            .filter(s -> matches(s, digit1))
            .findFirst()
            .get();
        sequence.remove(digit3);
        String digit5 = sequence.stream().filter(s -> s.length() == 5).filter(s -> matches(s, p4n1)).findFirst().get();
        sequence.remove(digit5);
        String digit2 = sequence.stream().filter(s -> s.length() == 5).findFirst().get();
        sequence.remove(digit2);

        // 0, 6, 9 -> 6 segments
        String digit6 = sequence
            .stream()
            .filter(s -> s.length() == 6)
            .filter(s -> !matches(s, digit1))
            .findFirst()
            .get();
        sequence.remove(digit6);
        String digit9 = sequence.stream().filter(s -> s.length() == 6).filter(s -> matches(s, p4n1)).findFirst().get();
        sequence.remove(digit9);

        String digit0 = sequence.getFirst();

        //
        Map<String, Integer> map = new HashMap<>();
        map.put(digit0, 0);
        map.put(digit1, 1);
        map.put(digit2, 2);
        map.put(digit3, 3);
        map.put(digit4, 4);
        map.put(digit5, 5);
        map.put(digit6, 6);
        map.put(digit7, 7);
        map.put(digit8, 8);
        map.put(digit9, 9);
        return map;
    }

    private boolean matches(String sequence, String pattern) {
        for (int i = 0; i < pattern.length(); i++) {
            if (sequence.indexOf(pattern.charAt(i)) == -1)
                return false;
        }
        return true;
    }

    private String diff(String sequence, String pattern) {
        String s = "";
        for (int i = 0; i < sequence.length(); i++) {
            if (pattern.indexOf(sequence.charAt(i)) == -1)
                s += sequence.charAt(i);
        }
        return s;
    }
}
