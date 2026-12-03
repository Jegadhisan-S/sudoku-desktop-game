package sudoku.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import sudoku.model.exceptions.FillingBoardSudokuException;
import sudoku.model.models.SudokuBoard;
import sudoku.model.solver.BacktrackingSudokuSolver;

/**
 * Tests the puzzle-creation rule in DifficultyEnum: turning a fully solved
 * board into a playable puzzle by blanking a set number of cells.
 */
class DifficultyEnumTest {

    private static final int SIZE = SudokuBoard.BOARD_SIZE;

    private SudokuBoard newSolvedBoard() throws FillingBoardSudokuException {
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.solveGame();
        return board;
    }

    private int[][] snapshot(SudokuBoard board) {
        int[][] values = new int[SIZE][SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                values[y][x] = board.getField(x, y).getValue();
            }
        }
        return values;
    }

    private int countEmptyCells(SudokuBoard board) {
        int empty = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (board.getField(x, y).getValue() == 0) {
                    empty++;
                }
            }
        }
        return empty;
    }

    @ParameterizedTest(name = "{0} blanks exactly {1} cells")
    @CsvSource({ "EASY, 30", "MEDIUM, 50", "HARD, 70" })
    void clearsExactNumberOfCellsForEachDifficulty(DifficultyEnum difficulty, int expectedEmptyCells)
            throws FillingBoardSudokuException {
        SudokuBoard board = newSolvedBoard();
        assertEquals(0, countEmptyCells(board), "precondition: solver fills every cell");

        difficulty.clearSudokuFieldsFromSudokuBoardBasedOnDifficulty(board);

        assertEquals(expectedEmptyCells, countEmptyCells(board));
    }

    @Test
    void remainingCluesAreUnchangedFromTheSolution() throws FillingBoardSudokuException {
        SudokuBoard board = newSolvedBoard();
        int[][] solution = snapshot(board);

        DifficultyEnum.HARD.clearSudokuFieldsFromSudokuBoardBasedOnDifficulty(board);

        int[][] puzzle = snapshot(board);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (puzzle[y][x] != 0) {
                    assertEquals(solution[y][x], puzzle[y][x],
                            "clue at (" + x + "," + y + ") was altered");
                }
            }
        }
        assertTrue(board.isValidSudoku(), "a cleared puzzle must still obey the Sudoku rules");
    }
}