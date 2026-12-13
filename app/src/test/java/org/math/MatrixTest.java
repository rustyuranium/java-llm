package org.math;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatrixTest {
    private static final float TOL = 1e-6f;

    /**
     * Asserts that {@code actual} has the same dimensions as {@code expected}
     * and matches every cell within {@code tol}.
     */
    private static void assertMatrixEquals(@NotNull Matrix expected, @Nullable Matrix actual, float tol) {
        assertNotNull(actual, "Actual matrix should not be null");
        assertEquals(expected.rows(), actual.rows(), "Row count mismatch");
        assertEquals(expected.cols(), actual.cols(), "Column count mismatch");
        for (int r = 0; r < expected.rows(); r++) {
            for (int c = 0; c < expected.cols(); c++) {
                assertEquals(expected.get(r, c), actual.get(r, c), tol);
            }
        }
    }

    /**
     * Verifies that {@code assertMatrixEquals} throws {@link AssertionError} when
     * values exceed tolerance, shapes differ, or {@code actual} is null.
     */
    @Test
    void assertMatrixEquals_rejectsMismatchesAndNull() {
        Matrix base = Matrix.of(2, 2, 1.0f, 2.0f, 3.0f, 4.0f);
        Matrix outsideTol = Matrix.of(2, 2, 1.0f, 2.0f, 3.0f, 4.1f);
        Matrix wrongShape = Matrix.of(2, 1, 1.0f, 3.0f);

        assertThrows(AssertionError.class, () -> assertMatrixEquals(base, outsideTol, 1e-4f));
        assertThrows(AssertionError.class, () -> assertMatrixEquals(base, wrongShape, 1e-4f));
        assertThrows(AssertionError.class, () -> assertMatrixEquals(base, null, 1e-4f));
    }

    @Test
    void constructor_validShape_initializesZeros() {
        Matrix expected = Matrix.of(2, 3, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
        Matrix actual = new Matrix(2, 3);
        assertMatrixEquals(expected, actual, TOL);
    }

    @Test
    void constructor_invalidDimensions_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(2, -1));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(-2, -3));
        assertThrows(IllegalArgumentException.class, () -> new Matrix(100_000, 100_000));
    }

    @Test
    void checkedIndex_validAndOutOfBounds() throws InvalidIndexException {
        Matrix m = Matrix.of(2, 3, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);

        assertEquals(0, m.checkedIndex(0, 0));
        assertEquals(5, m.checkedIndex(1, 2));

        assertThrows(InvalidIndexException.class, () -> m.checkedIndex(-1, 0));
        assertThrows(InvalidIndexException.class, () -> m.checkedIndex(0, -1));
        assertThrows(InvalidIndexException.class, () -> m.checkedIndex(2, 0));
        assertThrows(InvalidIndexException.class, () -> m.checkedIndex(0, 3));
    }

    @Test
    void zeros_createsZeroMatrix() {
        Matrix expected = Matrix.of(2, 3, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
        Matrix actual = Matrix.zeros(2, 3);
        assertMatrixEquals(expected, actual, TOL);
    }

    @Test
    void getAndSet_validAndOutOfBounds() {
        Matrix matrix = new Matrix(2, 3);

        matrix.set(0, 0, 1.5f);
        matrix.set(0, 2, -2.25f);
        matrix.set(1, 1, 4.75f);

        assertEquals(1.5f, matrix.get(0, 0), TOL);
        assertEquals(-2.25f, matrix.get(0, 2), TOL);
        assertEquals(4.75f, matrix.get(1, 1), TOL);
        assertEquals(0.0f, matrix.get(0, 1), TOL);

        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(2, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.get(0, 3));

        assertThrows(IndexOutOfBoundsException.class, () -> matrix.set(-1, 0, 1.0f));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.set(0, -1, 1.0f));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.set(2, 0, 1.0f));
        assertThrows(IndexOutOfBoundsException.class, () -> matrix.set(0, 3, 1.0f));
    }

    @Test
    @SuppressWarnings("all")
    void of_validRowMajorAndInvalidLength() {
        Matrix actual = Matrix.of(2, 3, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
        assertEquals(2, actual.rows());
        assertEquals(3, actual.cols());

        assertEquals(1.0f, actual.get(0, 0), TOL, "Expected 1.0f at (0, 0) in row-major order");
        assertEquals(2.0f, actual.get(0, 1), TOL, "Expected 2.0f at (0, 1) in row-major order");
        assertEquals(3.0f, actual.get(0, 2), TOL, "Expected 3.0f at (0, 2) in row-major order");

        assertEquals(4.0f, actual.get(1, 0), TOL, "Expected 4.0f at (1, 0) in row-major order");
        assertEquals(5.0f, actual.get(1, 1), TOL, "Expected 5.0f at (1, 1) in row-major order");
        assertEquals(6.0f, actual.get(1, 2), TOL, "Expected 6.0f at (1, 2) in row-major order");

        int[] invalidLengths = {1, 2, 3, 4, 5, 7, 8, 9};
        for (int len : invalidLengths) {
            float[] values = new float[len];
            for (int i = 0; i < len; i++) {
                values[i] = i + 1.0f;
            }
            assertThrows(
                    IllegalArgumentException.class,
                    () -> Matrix.of(2, 3, values),
                    "Expected IllegalArgumentException for length " + len
            );
        }

        assertThrows(IllegalArgumentException.class, () -> Matrix.of(0, 3, 1.0f, 2.0f, 3.0f));
        assertThrows(IllegalArgumentException.class, () -> Matrix.of(-1, 2, 1.0f, 2.0f));

        assertThrows(
                NullPointerException.class,
                () -> Matrix.of(2, 3, (float[]) null),
                "Matrix.of must throw NullPointerException when values array is null"
        );
    }

    @Test
    void copy_createsIndependentClone() {
        Matrix original = Matrix.of(
                2, 3,
                1.0f, 2.0f, 3.0f,
                        4.0f, 5.0f, 6.0f
        );

        Matrix clone = original.copy();

        assertNotSame(original, clone);
        assertMatrixEquals(original, clone, TOL);

        clone.set(0, 1, 99.0f);
        clone.set(1, 2, -4.5f);

        assertEquals(2.0f, original.get(0, 1), TOL);
        assertEquals(6.0f, original.get(1, 2), TOL);
        assertEquals(99.0f, clone.get(0, 1), TOL);
        assertEquals(-4.5f, clone.get(1, 2), TOL);
    }

    @Test
    @SuppressWarnings("ConstantValue")
    void equalsWithin_toleranceAndEdgeCases() {
        Matrix base = Matrix.of(2, 2, 1.0f, 2.0f, 3.0f, 4.0f);
        Matrix sameExact = Matrix.of(2, 2, 1.0f, 2.0f, 3.0f, 4.0f);
        Matrix slightlyOff = Matrix.of(2, 2, 1.0f, 2.0f + 5e-5f, 3.0f, 4.0f - 5e-5f);
        Matrix outsideTol = Matrix.of(2, 2, 1.0f, 2.0f + 1e-3f, 3.0f, 4.0f);
        Matrix wrongShape = Matrix.of(2, 1, 1.0f, 3.0f);

        // Reflexive & within tolerance
        assertTrue(base.equalsWithin(base, 0.0f));
        assertTrue(base.equalsWithin(sameExact, 0.0f));
        assertTrue(base.equalsWithin(slightlyOff, 1e-4f));

        // Outside tolerance or different dimensions
        assertFalse(base.equalsWithin(slightlyOff, 1e-6f));
        assertFalse(base.equalsWithin(outsideTol, 1e-4f));
        assertFalse(base.equalsWithin(wrongShape, 1.0f));

        // Null matrix
        assertFalse(base.equalsWithin(null, 1e-4f));

        // Invalid tolerance (negative or NaN)
        assertFalse(base.equalsWithin(sameExact, -1e-4f));
        assertFalse(base.equalsWithin(sameExact, Float.NaN));
    }

    @Test
    @SuppressWarnings("all")
    void equalsAndHashCode_signedZerosAndShape() {
        Matrix posZero = Matrix.of(2, 2, 0.0f, 1.0f, 2.0f, 0.0f);
        Matrix negZero = Matrix.of(2, 2, -0.0f, 1.0f, 2.0f, -0.0f);
        Matrix differentShape = Matrix.of(1, 4, 0.0f, 1.0f, 2.0f, 0.0f);
        Matrix differentValue = Matrix.of(2, 2, 0.0f, 1.0f, 2.0f, 1.0f);

        // Signed zeros should be equal and share the same hashCode
        assertEquals(posZero, posZero);
        assertEquals(posZero, negZero);
        assertEquals(negZero, posZero);
        assertEquals(posZero.hashCode(), negZero.hashCode());

        // Different shape or different values should not be equal
        assertNotEquals(posZero, differentShape);
        assertNotEquals(differentShape, posZero);
        assertNotEquals(posZero, differentValue);

        // Null and unrelated types should return false cleanly
        assertNotEquals(null, posZero);
        assertNotEquals("not a matrix", posZero);
    }

    @Test
    void toString_smallAndLargeMatrices() {
        Matrix small = Matrix.of(2, 3, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
        String smallStr = small.toString();

        assertNotNull(smallStr);
        assertFalse(smallStr.isBlank());
        assertTrue(smallStr.contains("2") && smallStr.contains("3"));
        assertTrue(smallStr.contains("1.0"));
        assertTrue(smallStr.contains("6.0"));

        Matrix large = new Matrix(128, 128);
        String largeStr = large.toString();

        assertNotNull(largeStr);
        assertFalse(largeStr.isBlank());
        assertTrue(largeStr.contains("128"));
        assertTrue(largeStr.length() < 10_000, "Large matrix toString() should be bounded/summarized");
    }

    @Test
    void add_matchingShapesAndMismatch() {
        Matrix a = Matrix.of(
                2, 3,
                1.0f, -2.5f, 3.25f,
                        0.5f, 4.0f, -1.0f
        );
        Matrix b = Matrix.of(
                2, 3,
                2.0f, 2.5f, -1.25f,
                        1.5f, -4.0f, 3.0f
        );
        Matrix expected = Matrix.of(
                2, 3,
                3.0f, 0.0f, 2.0f,
                        2.0f, 0.0f, 2.0f
        );

        Matrix actual = a.add(b);

        assertNotSame(a, actual);
        assertNotSame(b, actual);
        assertMatrixEquals(expected, actual, TOL);
        // Ensure inputs were not mutated
        assertMatrixEquals(
                Matrix.of(2, 3, 1.0f, -2.5f, 3.25f, 0.5f, 4.0f, -1.0f),
                a,
                TOL
        );
        assertMatrixEquals(
                Matrix.of(2, 3, 2.0f, 2.5f, -1.25f, 1.5f, -4.0f, 3.0f),
                b,
                TOL
        );

        Matrix wrongRows = new Matrix(1, 3);
        Matrix wrongCols = new Matrix(2, 2);

        assertThrows(IllegalArgumentException.class, () -> a.add(wrongRows));
        assertThrows(IllegalArgumentException.class, () -> a.add(wrongCols));
        assertThrows(IllegalArgumentException.class, () -> wrongRows.add(a));
    }

    @Test
    void sub_matchingShapesAndMismatch() {
        Matrix a = Matrix.of(
                2, 3,
                5.0f, -2.5f, 3.25f,
                2.0f, 4.0f, -1.0f
        );
        Matrix b = Matrix.of(
                2, 3,
                2.0f, -2.5f, -1.25f,
                3.5f, 6.0f, 2.0f
        );
        Matrix expected = Matrix.of(
                2, 3,
                3.0f, 0.0f, 4.5f,
                -1.5f, -2.0f, -3.0f
        );

        Matrix actual = a.sub(b);

        assertNotSame(a, actual);
        assertNotSame(b, actual);
        assertMatrixEquals(expected, actual, TOL);
        // Ensure inputs were not mutated
        assertMatrixEquals(
                Matrix.of(2, 3, 5.0f, -2.5f, 3.25f, 2.0f, 4.0f, -1.0f),
                a,
                TOL
        );
        assertMatrixEquals(
                Matrix.of(2, 3, 2.0f, -2.5f, -1.25f, 3.5f, 6.0f, 2.0f),
                b,
                TOL
        );

        Matrix wrongRows = new Matrix(1, 3);
        Matrix wrongCols = new Matrix(2, 2);

        assertThrows(IllegalArgumentException.class, () -> a.sub(wrongRows));
        assertThrows(IllegalArgumentException.class, () -> a.sub(wrongCols));
        assertThrows(IllegalArgumentException.class, () -> wrongRows.sub(a));
    }

    @Test
    void scale_multipliesAllElements() {
        Matrix original = Matrix.of(
                2, 3,
                1.0f, -2.5f, 3.0f,
                0.5f, -4.0f, 0.0f
        );

        Matrix scaledUp = original.scale(2.0f);
        assertNotSame(original, scaledUp);
        assertMatrixEquals(
                Matrix.of(2, 3, 2.0f, -5.0f, 6.0f, 1.0f, -8.0f, 0.0f),
                scaledUp,
                TOL
        );

        Matrix scaledNeg = original.scale(-0.5f);
        assertNotSame(original, scaledNeg);
        assertMatrixEquals(
                Matrix.of(2, 3, -0.5f, 1.25f, -1.5f, -0.25f, 2.0f, -0.0f),
                scaledNeg,
                TOL
        );

        Matrix scaledZero = original.scale(0.0f);
        assertNotSame(original, scaledZero);
        assertMatrixEquals(new Matrix(2, 3), scaledZero, TOL);

        // Ensure original matrix was not mutated
        assertMatrixEquals(
                Matrix.of(2, 3, 1.0f, -2.5f, 3.0f, 0.5f, -4.0f, 0.0f),
                original,
                TOL
        );
    }

    @Test
    void hadamard_elementWiseProductAndMismatch() {
        Matrix a = Matrix.of(
                2, 3,
                1.5f, -2.0f, 3.0f,
                0.5f, -4.0f, 0.0f
        );
        Matrix b = Matrix.of(
                2, 3,
                2.0f, -3.0f, -0.5f,
                -6.0f, 0.25f, 9.0f
        );
        Matrix expected = Matrix.of(
                2, 3,
                3.0f, 6.0f, -1.5f,
                -3.0f, -1.0f, 0.0f
        );

        Matrix actual = a.hadamard(b);

        assertNotSame(a, actual);
        assertNotSame(b, actual);
        assertMatrixEquals(expected, actual, TOL);
        // Ensure inputs were not mutated
        assertMatrixEquals(
                Matrix.of(2, 3, 1.5f, -2.0f, 3.0f, 0.5f, -4.0f, 0.0f),
                a,
                TOL
        );
        assertMatrixEquals(
                Matrix.of(2, 3, 2.0f, -3.0f, -0.5f, -6.0f, 0.25f, 9.0f),
                b,
                TOL
        );

        Matrix wrongRows = new Matrix(1, 3);
        Matrix wrongCols = new Matrix(2, 2);

        assertThrows(IllegalArgumentException.class, () -> a.hadamard(wrongRows));
        assertThrows(IllegalArgumentException.class, () -> a.hadamard(wrongCols));
        assertThrows(IllegalArgumentException.class, () -> wrongRows.hadamard(a));
    }

    @Test
    void transpose_swapsRowsAndCols() {
        Matrix original = Matrix.of(
                2, 3,
                1.0f, 2.0f, 3.0f,
                4.0f, 5.0f, 6.0f
        );
        Matrix expected = Matrix.of(
                3, 2,
                1.0f, 4.0f,
                2.0f, 5.0f,
                3.0f, 6.0f
        );

        Matrix transposed = original.transpose();

        assertNotSame(original, transposed);
        assertEquals(3, transposed.rows());
        assertEquals(2, transposed.cols());
        assertMatrixEquals(expected, transposed, TOL);

        // Original remains unmutated
        assertMatrixEquals(
                Matrix.of(2, 3, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f),
                original,
                TOL
        );

        // Double transpose restores original dimensions and entries
        Matrix roundTrip = transposed.transpose();
        assertMatrixEquals(original, roundTrip, TOL);

        // Square matrix transpose
        Matrix square = Matrix.of(
                2, 2,
                1.0f, 2.0f,
                3.0f, 4.0f
        );
        assertMatrixEquals(
                Matrix.of(2, 2, 1.0f, 3.0f, 2.0f, 4.0f),
                square.transpose(),
                TOL
        );
    }

    @Test
    void matmul_validShapesAndInnerDimensionMismatch() {
        // (2x3) * (3x4) -> (2x4)
        // Row 0: [1*1 + 2*0 + 3*2,  1*2 + 2*1 + 3*1,  1*0 + 2*3 + 3*1,  1*4 + 2*2 + 3*0]
        //      = [7,                 7,                 9,                 8]
        // Row 1: [4*1 + 5*0 + 6*2,  4*2 + 5*1 + 6*1,  4*0 + 5*3 + 6*1,  4*4 + 5*2 + 6*0]
        //      = [16,                19,                21,                26]
        Matrix a = Matrix.of(
                2, 3,
                1.0f, 2.0f, 3.0f,
                4.0f, 5.0f, 6.0f
        );
        Matrix b = Matrix.of(
                3, 4,
                1.0f, 2.0f, 0.0f, 4.0f,
                0.0f, 1.0f, 3.0f, 2.0f,
                2.0f, 1.0f, 1.0f, 0.0f
        );
        Matrix expected = Matrix.of(
                2, 4,
                7.0f, 7.0f, 9.0f, 8.0f,
                16.0f, 19.0f, 21.0f, 26.0f
        );

        Matrix actual = a.matmul(b);

        assertNotSame(a, actual);
        assertNotSame(b, actual);
        assertEquals(2, actual.rows());
        assertEquals(4, actual.cols());
        assertMatrixEquals(expected, actual, TOL);

        // Ensure inputs were not mutated
        assertMatrixEquals(
                Matrix.of(2, 3, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f),
                a,
                TOL
        );
        assertMatrixEquals(
                Matrix.of(3, 4, 1.0f, 2.0f, 0.0f, 4.0f, 0.0f, 1.0f, 3.0f, 2.0f, 2.0f, 1.0f, 1.0f, 0.0f),
                b,
                TOL
        );

        // Non-commuting rectangular shapes: (2x3) * (3x2) -> (2x2) vs (3x2) * (2x3) -> (3x3)
        Matrix m2x3 = Matrix.of(2, 3, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f);
        Matrix m3x2 = Matrix.of(3, 2, 7.0f, 8.0f, 9.0f, 10.0f, 11.0f, 12.0f);

        assertMatrixEquals(
                Matrix.of(2, 2, 58.0f, 64.0f, 139.0f, 154.0f),
                m2x3.matmul(m3x2),
                TOL
        );
        assertMatrixEquals(
                Matrix.of(3, 3, 39.0f, 54.0f, 69.0f, 49.0f, 68.0f, 87.0f, 59.0f, 82.0f, 105.0f),
                m3x2.matmul(m2x3),
                TOL
        );

        // Inner dimension mismatch: (2x3) * (2x3) or (4x2) * (3x4)
        Matrix wrongInner2x3 = new Matrix(2, 3);
        Matrix wrongInner4x2 = new Matrix(4, 2);
        Matrix valid3x4 = new Matrix(3, 4);

        assertThrows(IllegalArgumentException.class, () -> a.matmul(wrongInner2x3));
        assertThrows(IllegalArgumentException.class, () -> wrongInner4x2.matmul(valid3x4));
    }

    @Test
    void matMulFast_matchesIndependentReferenceDotProduct() {
        Matrix a = Matrix.of(
                3, 2,
                1.0f, -2.0f,
                0.5f, 4.0f,
                -3.0f, 1.5f
        );
        Matrix b = Matrix.of(
                2, 3,
                2.0f, 0.0f, -1.0f,
                3.0f, -0.5f, 4.0f
        );
        Matrix expected = Matrix.of(
                3, 3,
                -4.0f, 1.0f, -9.0f,
                13.0f, -2.0f, 15.5f,
                -1.5f, -0.75f, 9.0f
        );
        Matrix result = new Matrix(3, 3);

        a.matMulFast(b, result);

        assertMatrixEquals(expected, result, 1e-5f);
    }



    @Test
    void addRowVector_broadcastsAcrossRowsAndValidatesShape() {
        Matrix matrix = Matrix.of(
                3, 4,
                1.0f, 2.0f, 3.0f, 4.0f,
                5.0f, 6.0f, 7.0f, 8.0f,
                -1.0f, 0.0f, 1.0f, 2.0f
        );
        Matrix rowVec = Matrix.of(
                1, 4,
                10.0f, -2.0f, 0.5f, -4.0f
        );
        Matrix expected = Matrix.of(
                3, 4,
                11.0f, 0.0f, 3.5f, 0.0f,
                15.0f, 4.0f, 7.5f, 4.0f,
                9.0f, -2.0f, 1.5f, -2.0f
        );

        Matrix actual = matrix.addRowVector(rowVec);

        assertNotSame(matrix, actual);
        assertNotSame(rowVec, actual);
        assertMatrixEquals(expected, actual, TOL);

        // Ensure inputs were not mutated
        assertMatrixEquals(
                Matrix.of(
                        3, 4,
                        1.0f, 2.0f, 3.0f, 4.0f,
                        5.0f, 6.0f, 7.0f, 8.0f,
                        -1.0f, 0.0f, 1.0f, 2.0f
                ),
                matrix,
                TOL
        );
        assertMatrixEquals(
                Matrix.of(1, 4, 10.0f, -2.0f, 0.5f, -4.0f),
                rowVec,
                TOL
        );

        // Invalid shapes: wrong row count (e.g., 2x4 or 3x4) or wrong column count (e.g., 1x3 or 1x5)
        Matrix twoRows = new Matrix(2, 4);
        Matrix sameShapeAsMatrix = new Matrix(3, 4);
        Matrix wrongCols = new Matrix(1, 3);
        Matrix columnVector = new Matrix(4, 1);

        assertThrows(IllegalArgumentException.class, () -> matrix.addRowVector(twoRows));
        assertThrows(IllegalArgumentException.class, () -> matrix.addRowVector(sameShapeAsMatrix));
        assertThrows(IllegalArgumentException.class, () -> matrix.addRowVector(wrongCols));
        assertThrows(IllegalArgumentException.class, () -> matrix.addRowVector(columnVector));
    }

    @Test
    void sumRows_collapsesColumnsIntoRowVector() {
        Matrix matrix = Matrix.of(
                3, 4,
                1.0f, -2.5f, 3.0f, 0.5f,
                4.0f, 5.0f, -1.0f, 2.0f,
                -3.0f, 0.0f, 6.0f, 1.5f
        );
        // Col 0: 1.0 + 4.0 + (-3.0) = 2.0f
        // Col 1: -2.5 + 5.0 + 0.0    = 2.5f
        // Col 2: 3.0 + (-1.0) + 6.0   = 8.0f
        // Col 3: 0.5 + 2.0 + 1.5      = 4.0f
        Matrix expected = Matrix.of(1, 4, 2.0f, 2.5f, 8.0f, 4.0f);

        Matrix actual = matrix.sumRows();

        assertNotSame(matrix, actual);
        assertEquals(1, actual.rows());
        assertEquals(4, actual.cols());
        assertMatrixEquals(expected, actual, TOL);

        // Original matrix remains unmutated
        assertMatrixEquals(
                Matrix.of(
                        3, 4,
                        1.0f, -2.5f, 3.0f, 0.5f,
                        4.0f, 5.0f, -1.0f, 2.0f,
                        -3.0f, 0.0f, 6.0f, 1.5f
                ),
                matrix,
                TOL
        );
    }

    @Test
    void argmax_findsMaxIndexAndTieBreaksFirst() {
        Matrix logits = Matrix.of(
                3, 4,
                -5.0f, -1.2f, -3.4f, -2.0f, // max is -1.2f at col 1
                2.5f, 7.0f, 7.0f, 3.1f,     // tied max 7.0f -> first index is col 1
                4.0f, 1.0f, 4.0f, 4.0f      // tied max 4.0f -> first index is col 0
        );

        assertEquals(1, logits.argmax(0));
        assertEquals(1, logits.argmax(1));
        assertEquals(0, logits.argmax(2));

        // Single-column matrix always returns index 0
        Matrix singleCol = Matrix.of(2, 1, -10.0f, 5.0f);
        assertEquals(0, singleCol.argmax(0));
        assertEquals(0, singleCol.argmax(1));

        // Out-of-bounds row indices
        assertThrows(IndexOutOfBoundsException.class, () -> logits.argmax(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> logits.argmax(3));
    }

    @Test
    void matMulFast_squareMatrices_computesExpectedProduct() {
        Matrix a = Matrix.of(
                2, 2,
                1.0f, 2.0f,
                3.0f, 4.0f
        );
        Matrix b = Matrix.of(
                2, 2,
                5.0f, 6.0f,
                7.0f, 8.0f
        );
        Matrix expected = Matrix.of(
                2, 2,
                19.0f, 22.0f,
                43.0f, 50.0f
        );
        Matrix result = new Matrix(2, 2);

        a.matMulFast(b, result);

        assertMatrixEquals(expected, result, 1e-5f);
    }

    @Test
    void matMulFast_rectangularMatrices_handlesNonSquareDimensions() {
        // (2 x 3) * (3 x 4) -> (2 x 4)
        Matrix a = Matrix.of(
                2, 3,
                1.0f, 0.0f, 2.0f,
                -1.0f, 3.0f, 1.0f
        );
        Matrix b = Matrix.of(
                3, 4,
                3.0f, 1.0f, 2.0f, 0.0f,
                0.0f, 4.0f, 1.0f, 2.0f,
                1.0f, 2.0f, 0.0f, 5.0f
        );
        Matrix expected = Matrix.of(
                2, 4,
                5.0f, 5.0f, 2.0f, 10.0f,
                -2.0f, 13.0f, 1.0f, 11.0f
        );
        Matrix result = new Matrix(2, 4);

        a.matMulFast(b, result);

        assertMatrixEquals(expected, result, 1e-5f);
    }

    @Test
    void matMulFast_accumulatesWhenResultIsNotZeroed() {
        Matrix a = Matrix.of(
                2, 2,
                1.0f, 2.0f,
                0.0f, 1.0f
        );
        Matrix b = Matrix.of(
                2, 2,
                2.0f, 3.0f,
                4.0f, 5.0f
        );
        Matrix result = Matrix.of(
                2, 2,
                1.0f, 1.0f,
                1.0f, 1.0f
        );
        Matrix expected = Matrix.of(
                2, 2,
                11.0f, 14.0f,
                5.0f, 6.0f
        );

        a.matMulFast(b, result);

        assertMatrixEquals(expected, result, 1e-5f);
    }

    @Test
    void matMulFast_zeroMatrixInput_producesZeros() {
        Matrix a = Matrix.of(
                2, 3,
                1.0f, 2.0f, 3.0f,
                4.0f, 5.0f, 6.0f
        );
        Matrix zeroB = new Matrix(3, 2);
        Matrix expected = new Matrix(2, 2);
        Matrix result = new Matrix(2, 2);

        a.matMulFast(zeroB, result);

        assertMatrixEquals(expected, result, 1e-5f);
    }

    @Test
    @SuppressWarnings("all")
    void equals_nanAndInfinities_matchesFloatCompareSemantics() {
        Matrix nanA = Matrix.of(2, 2, Float.NaN, 1.0f, 2.0f, 3.0f);
        Matrix nanB = Matrix.of(2, 2, Float.NaN, 1.0f, 2.0f, 3.0f);
        Matrix nonNan = Matrix.of(2, 2, 0.0f, 1.0f, 2.0f, 3.0f);

        // Float.compare treats NaN == NaN for equals(), unlike '=='
        assertEquals(nanA, nanA);
        assertEquals(nanA, nanB);
        assertEquals(nanA.hashCode(), nanB.hashCode());
        assertNotEquals(nanA, nonNan);

        Matrix posInfA = Matrix.of(2, 2, Float.POSITIVE_INFINITY, 1.0f, Float.NEGATIVE_INFINITY, 3.0f);
        Matrix posInfB = Matrix.of(2, 2, Float.POSITIVE_INFINITY, 1.0f, Float.NEGATIVE_INFINITY, 3.0f);
        Matrix swappedInf = Matrix.of(2, 2, Float.NEGATIVE_INFINITY, 1.0f, Float.POSITIVE_INFINITY, 3.0f);
        Matrix finite = Matrix.of(2, 2, Float.MAX_VALUE, 1.0f, -Float.MAX_VALUE, 3.0f);

        assertEquals(posInfA, posInfA);
        assertEquals(posInfA, posInfB);
        assertEquals(posInfA.hashCode(), posInfB.hashCode());
        assertNotEquals(posInfA, swappedInf);
        assertNotEquals(posInfA, finite);
    }
}