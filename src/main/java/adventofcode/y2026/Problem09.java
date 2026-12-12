package adventofcode.y2026;

import adventofcode.commons.AoCInput;
import adventofcode.commons.AoCProblem;
import adventofcode.commons.Board;

/**
 * Day 9: Dusty Shed
 * https://adventofcode.com/2026/day/9
 */
public class Problem09 extends AoCProblem<Long, Problem09> {

    public static void main(String[] args) throws Exception {
        new Problem09().loadResourceAndSolve(true);
    }

    private Board<Character> board;

    @Override
    public void processInput(AoCInput input) throws Exception {
        board = input.toCharBoard();
    }

    /**
     */
    @Override
    public Long solvePartOne() throws Exception {
        var fixedBoard = board.clone();
        long fixedCells = 0;
        do {
            fixedCells = fixedBoard.forEach((p, c) -> {
                if (c == '.') {
                    char cs = fixedBoard.get(p.south(), '#');
                    char cn = fixedBoard.get(p.north(), '#');
                    char cw = fixedBoard.get(p.west(), '#');
                    char ce = fixedBoard.get(p.east(), '#');

                    if (("#LJ-".indexOf(cs) >= 0 && "#7J|".indexOf(cw) >= 0)
                        || ("LJ|".indexOf(cn) >= 0 && "7J-".indexOf(ce) >= 0)
                    ) {
                        fixedBoard.set(p, 'F');
                        return 1L;
                    } else if (("#LJ-".indexOf(cs) >= 0 && "#LF|".indexOf(ce) >= 0)
                        || ("LJ|".indexOf(cn) >= 0 && "LF-".indexOf(cw) >= 0)
                    ) {
                        fixedBoard.set(p, '7');
                        return 1L;
                    } else if (("#7F-".indexOf(cn) >= 0 && "#7J|".indexOf(cw) >= 0)
                        || ("7F|".indexOf(cs) >= 0 && "LF-".indexOf(ce) >= 0)
                    ) {
                        fixedBoard.set(p, 'L');
                        return 1L;
                    } else if (("#7F-".indexOf(cn) >= 0 && "#LF|".indexOf(ce) >= 0)
                        || ("7F|".indexOf(cs) >= 0 && "LF-".indexOf(cw) >= 0)
                    ) {
                        fixedBoard.set(p, 'J');
                        return 1L;
                    } else if ("7F|".indexOf(cs) >= 0 && "JL|".indexOf(cn) >= 0) {
                        fixedBoard.set(p, '|');
                        return 1L;
                    } else if ("LF-".indexOf(cw) >= 0 && "J7-".indexOf(ce) >= 0) {
                        fixedBoard.set(p, '-');
                        return 1L;
                    }
                }
                return 0L;
            });
            fixedBoard.dumpBoard("%c");
        } while (fixedCells > 0);
        fixedBoard.dumpBoard("%c");

        long result = fixedBoard.forEach((p, c) -> {
            long factor = 1L + p.y + p.x * 1000L;
            return switch (c) {
                case '|' -> 2 * factor;
                case '-' -> 3 * factor;
                case 'F' -> 5 * factor;
                case '7' -> 7 * factor;
                case 'L' -> 11 * factor;
                case 'J' -> 13 * factor;
                default -> 0L;
            };
        });

        return result;
    }

    /**
     */
    @Override
    public Long solvePartTwo() throws Exception {
        long result = 0;
        return result;
    }
}
