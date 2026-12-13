package org.math;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Dense two-dimensional matrix of {@code float} values stored in row-major
 * order ({@code index = row * cols + col}).
 *
 * <p>Operations return a new {@code Matrix} instance rather than mutating
 * existing matrices in place.
 *
 * @author Kashinath Anoop
 * @since 0.1.0
 */
public final class Matrix {

    /**
     * Number of rows in this matrix (always positive).
     */
    private final int rows;

    /**
     * Number of columns in this matrix (always positive).
     */
    private final int cols;

    /**
     * Flat row-major storage of length {@code rows * cols} as <b>{@code float}</b>.
     */
    private final float[] data;

    /**
     * Creates a zero-initialized matrix with the specified dimensions.
     *
     * @param rows number of rows (must be greater than {@code 0})
     * @param cols number of columns (must be greater than {@code 0})
     * @throws IllegalArgumentException if {@code rows <= 0}, {@code cols <= 0},
     *                                  or {@code rows * cols} exceeds {@code Integer.MAX_VALUE}
     */
    public Matrix(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Shape must be positive: " + rows + "x" + cols);
        }
        long total = (long) rows * (long) cols;
        if (total > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Size exceeding the maximum matrix size limit: " + total);
        }

        this.rows = rows;
        this.cols = cols;
        this.data = new float[(int) total];
    }

    /**
     * {@return the value inside the attribute rows}
     */
    public int rows() {
        return this.rows;
    }

    /**
     * {@return the value inside the attribute cols}
     */
    public int cols() {
        return this.cols;
    }

    /**
     * Returns the flat array index for the given zero-based row and column.
     *
     * @param r row index in range {@code [0, rows)}
     * @param c column index in range {@code [0, cols)}
     * @return flat index {@code r * cols + c} in {@code data}
     * @throws IndexOutOfBoundsException if {@code r} or {@code c} is out of bounds
     */
    private int index(int r, int c) {
        if (r < 0 || r >= this.rows) {
            throw new IndexOutOfBoundsException("Row index out of bounds: " + r + " (rows=" + rows + ")");
        } else if (c < 0 || c >= this.cols) {
            throw new IndexOutOfBoundsException("Column index out of bounds: " + c + " (cols=" + cols + ")");
        }
        return r * this.cols + c;
    }

    /**
     * Validates zero-based row and column coordinates against this matrix's
     * dimensions and computes the corresponding flat row-major array index.
     *
     * @param r zero-based row index
     * @param c zero-based column index
     * @return the flat array index {@code r * this.cols + c}
     * @throws InvalidIndexException if {@code r} or {@code c} is outside
     *                               {@code [0, rows)} or {@code [0, cols)}
     * @since 0.1.1
     */
    @Dangerous("Declares a checked exception on a package-private indexing helper" +
            " and requires callers to handle or propagate InvalidIndexException")
    int checkedIndex(int r, int c) throws InvalidIndexException {
        if (r < 0 || r >= this.rows || c < 0 || c >= this.cols) {
            throw new InvalidIndexException(
                    "Index out of bounds: (" + r + ", " + c + ") for " + this.rows + "x" + this.cols
            );
        }
        return r * this.cols + c;
    }

    /**
     * Returns the value at the given zero-based row and column indices.
     *
     * @param r zero-based row index
     * @param c zero-based column index
     * @return element value at {@code (r, c)}
     * @throws IndexOutOfBoundsException if {@code r} or {@code c} is out of range
     */
    public float get(int r, int c) {
        return this.data[index(r, c)];
    }

    /**
     * Sets the value at the given zero-based row and column indices.
     *
     * @param r     zero-based row index
     * @param c     zero-based column index
     * @param value new <b>{@code float}</b> value to store at {@code (r, c)}
     * @throws IndexOutOfBoundsException if {@code r} or {@code c} is out of range
     */
    public void set(int r, int c, float value) {
        this.data[index(r, c)] = value;
    }

    /**
     * Creates a new matrix of size {@code rows} by {@code cols} filled with {@code 0.0}.
     *
     * @param rows number of rows (must be positive)
     * @param cols number of columns (must be positive)
     * @return zero-filled {@code Matrix}
     * @throws IllegalArgumentException if dimensions are invalid or overflow
     */
    @Contract(value = "_, _ -> new", pure = true)
    public static @NotNull Matrix zeros(int rows, int cols) {
        return new Matrix(rows, cols);
    }

    /**
     * Creates a matrix of size {@code rows} by {@code cols} filled from
     * {@code values} in row-major order.
     *
     * @param rows   number of rows (must be positive)
     * @param cols   number of columns (must be positive)
     * @param values flat elements in row-major order; length must equal {@code rows * cols}
     * @return a new populated {@code Matrix}
     * @throws IllegalArgumentException if dimensions are invalid or {@code values.length != rows * cols}
     */
    @Contract(value = "_, _, _ -> new", pure = true)
    public static @NotNull Matrix of(int rows, int cols, float @NotNull ... values) {
        long total = (long) rows * (long) cols;
        if (values.length != total) {
            throw new IllegalArgumentException(
                    "Size of values does not match matrix shape: " + values.length + " != " + (total)
            );
        }
        Matrix matrix = new Matrix(rows, cols);
        System.arraycopy(values, 0, matrix.data, 0, values.length);
        return matrix;
    }

    /**
     * Constructs and returns a deep copy of this matrix.
     *
     * <p>The returned instance contains an independent copy of the underlying
     * element array with identical dimensions; subsequent modifications to either
     * matrix do not affect the other.
     *
     * @return a newly allocated {@code Matrix} identical in shape and contents to this matrix
     */
    @Contract(value = " -> new", pure = true)
    public @NotNull Matrix copy() {
        Matrix result = new Matrix(this.rows, this.cols);
        System.arraycopy(this.data, 0, result.data, 0, this.data.length);
        return result;
    }

    /**
     * Checks whether this matrix is element-wise equal to {@code other} within
     * the given absolute tolerance {@code tol}.
     *
     * @param other the matrix to compare against (may be {@code null})
     * @param tol   maximum allowed absolute difference per element (must be non-negative)
     * @return {@code true} if both matrices have identical dimensions and all corresponding
     * elements differ by at most {@code tol}; {@code false} otherwise
     */
    @Contract(value = "null, _ -> false", pure = true)
    public boolean equalsWithin(@Nullable Matrix other, float tol) {
        if (other == null) {
            return false;
        } else if (this.rows != other.rows || this.cols != other.cols) {
            return false;
        } else if (Float.isNaN(tol) || tol < 0.0f) {
            return false;
        } else {
            for (int i = 0; i < this.data.length; i++) {
                // Fast-path exact matches (also handles +Infinity == +Infinity without NaN subtraction)
                if (this.data[i] == other.data[i]) {
                    continue;
                }
                // Negated comparison ensures any NaN element returns false instead of passing silently
                if (!(Math.abs(this.data[i] - other.data[i]) <= tol)) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Returns a new matrix equal to the element-wise sum {@code this + other}.
     *
     * <p><b>Mathematical Definition:</b> Given two matrices {@code A} and {@code B}
     * of identical shape {@code (M x N)}, this computes {@code C} of shape {@code (M x N)}
     * where {@code C[i][j] = A[i][j] + B[i][j]}.
     *
     * @param other the matrix to add (must have the same shape as this matrix)
     * @return a new {@code Matrix} containing the element-wise sum
     * @throws IllegalArgumentException if {@code this} and {@code other} do not have the same shape
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull Matrix add(@NotNull Matrix other) {
        if (this.rows != other.rows || this.cols != other.cols) {
            throw new IllegalArgumentException(
                    "Shape of the matrices are not equal: " + this.rows + "x" + this.cols
                            + " != " + other.rows + "x" + other.cols
            );
        }
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.data.length; i++) {
            result.data[i] = this.data[i] + other.data[i];
        }
        return result;
    }

    /**
     * Returns a new matrix equal to the element-wise difference {@code this - other}.
     *
     * <p><b>Mathematical Definition:</b> Given two matrices {@code A} and {@code B}
     * of identical shape {@code (M x N)}, this computes {@code C} of shape {@code (M x N)}
     * where {@code C[i][j] = A[i][j] - B[i][j]}.
     *
     * @param other the matrix to subtract (must have the same shape as this matrix)
     * @return a new {@code Matrix} containing the element-wise difference
     * @throws IllegalArgumentException if {@code this} and {@code other} do not have the same shape
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull Matrix sub(@NotNull Matrix other) {
        if (this.rows != other.rows || this.cols != other.cols) {
            throw new IllegalArgumentException(
                    "Shape of the matrices are not equal for sub: " + this.rows + "x" + this.cols
                            + " != " + other.rows + "x" + other.cols
            );
        }
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.data.length; i++) {
            result.data[i] = this.data[i] - other.data[i];
        }
        return result;
    }

    /**
     * Returns a new matrix with every element multiplied by {@code factor}.
     *
     * <p><b>Mathematical Definition:</b> Given matrix {@code A} of shape {@code (M x N)}
     * and scalar {@code c}, this computes {@code C} of shape {@code (M x N)} where
     * {@code C[i][j] = c * A[i][j]}.
     *
     * @param factor scalar multiplier
     * @return a new scaled {@code Matrix}
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull Matrix scale(float factor) {
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.data.length; i++) {
            result.data[i] = this.data[i] * factor;
        }
        return result;
    }

    /**
     * Returns a new matrix equal to the Hadamard (element-wise) product {@code this ⊙ other}.
     *
     * <p><b>Mathematical Definition:</b> Given two matrices {@code A} and {@code B}
     * of identical shape {@code (M x N)}, this computes {@code C} of shape {@code (M x N)}
     * where {@code C[i][j] = A[i][j] * B[i][j]}.
     *
     * @param other the matrix of element-wise scaling factors (must have the same shape as this matrix)
     * @return a new {@code Matrix} containing the element-wise product
     * @throws IllegalArgumentException if {@code this} and {@code other} do not have the same shape
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull Matrix hadamard(@NotNull Matrix other) {
        if (this.rows != other.rows || this.cols != other.cols) {
            throw new IllegalArgumentException(
                    "Shape of the matrices are not equal for Hadamard: " + this.rows + "x" + this.cols
                            + " != " + other.rows + "x" + other.cols
            );
        }
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.data.length; i++) {
            result.data[i] = this.data[i] * other.data[i];
        }
        return result;
    }

    /**
     * Returns the transpose of this matrix, flipping rows and columns ({@code A^T}).
     *
     * <p><b>Mathematical Definition:</b> Given matrix {@code A} of shape {@code (M x N)},
     * this computes {@code B} of shape {@code (N x M)} where {@code B[j][i] = A[i][j]}.
     *
     * <p><b>Role in an LLM:</b> Used to align dimensions when computing attention scores
     * ({@code Q * K^T}) and when propagating gradients backward through linear layers
     * ({@code X^T * dY} and {@code dY * W^T}).
     *
     * @return a new transposed {@code Matrix} of shape {@code (this.cols x this.rows)}
     */
    @Contract(value = "-> new", pure = true)
    public @NotNull Matrix transpose() {
        // Flip dimensions: (rows x cols) becomes (cols x rows)
        Matrix result = new Matrix(this.cols, this.rows);

        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < this.cols; j++) {
                // Move element at (row i, col j) to (row j, col i) using result's flipped stride
                result.data[result.index(j, i)] = this.data[index(i, j)];
            }
        }
        return result;
    }

    /**
     * Multiplies this matrix by {@code other} using standard matrix multiplication.
     *
     * <p><b>Mathematical Definition:</b> Given matrix {@code A} of shape {@code (M x K)}
     * and matrix {@code B} of shape {@code (K x N)}, this computes {@code C} of shape
     * {@code (M x N)} where each element is the dot product of row {@code i} from {@code A}
     * and column {@code j} from {@code B}:
     * {@code C[i][j] = sum_{k=0}^{K-1} A[i][k] * B[k][j]}.
     *
     * <p><b>Role in an LLM:</b> Core operation for linear projections ({@code X * W}),
     * attention score computation ({@code Q * K^T}), and value aggregation
     * ({@code AttentionWeights * V}). Note that matrix multiplication is not commutative
     * ({@code A * B != B * A}).
     *
     * @param other the right-hand matrix of shape {@code (this.cols x N)}
     * @return a new {@code Matrix} of shape {@code (this.rows x other.cols)}
     * @throws IllegalArgumentException if {@code this.cols != other.rows}
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull Matrix matmul(@NotNull Matrix other) {
        // Domino rule: (M x K) * (K x N) requires inner dimensions (this.cols and other.rows) to match
        if (this.cols != other.rows){
            throw new IllegalArgumentException("Inner dimensions do not match for matmul: " + this.rows + "x" + this.cols
                    + " * " + other.rows + "x" + other.cols
                    + " (this.cols=" + this.cols + " != other.rows=" + other.rows + ")");
        }

        // Output takes the outer dimensions: (this.rows x other.cols)
        Matrix result = new Matrix(this.rows, other.cols);
        try{
            for (int i = 0; i < this.rows; i++) {
                for (int j = 0; j < other.cols; j++) {
                    // Dot product of row i from this matrix and column j from other matrix
                    float sum = 0;
                    for (int k = 0; k < other.rows; k++) {
                        sum += this.data[this.checkedIndex(i, k)] * other.data[other.checkedIndex(k, j)];
                    }
                    result.data[result.checkedIndex(i, j)] = sum;
                }
            }
        }
        catch (InvalidIndexException e) {
            throw new IllegalStateException("Unexpected out-of-bounds loop index", e);
        }
        return result;
    }

    /**
     * Computes a fast matrix multiplication of this matrix ({@code m x p}) and
     * {@code other} ({@code p x n}), accumulating products into {@code result}
     * ({@code m x n}) using {@code i -> k -> j} loop ordering for contiguous
     * row-major memory access.
     *
     * <p>The caller must ensure {@code result} is zero-initialized before calling
     * if accumulating into an existing matrix, and that all dimension and index
     * preconditions hold.
     *
     * @param other  right-hand matrix with dimensions {@code p x n}
     * @param result destination matrix with dimensions {@code m x n}
     * @since 0.1.1
     */
    @Dangerous("Assumes this.cols == other.rows, result is sized rows x other.cols, and loop bounds are valid")
    public void matMulFast(@NotNull Matrix other,@NotNull Matrix result) {
        final int m = this.rows;
        final int n = other.cols;
        final int p = other.rows; // == this.cols

        // Zero result first if accumulating (+=), or compute directly when overwriting
        for (int i = 0; i < m; i++) {
            final int thisRowBase = i * p;
            final int resRowBase = i * n;

            for (int k = 0; k < p; k++) {
                final float aVal = this.data[thisRowBase + k];
                final int otherRowBase = k * n;

                for (int j = 0; j < n; j++) {
                    result.data[resRowBase + j] += aVal * other.data[otherRowBase + j];
                }
            }
        }
    }

    /**
     * Broadcasts and adds a single-row vector {@code rowVec} to every row of this matrix.
     *
     * <p><b>Mathematical Definition:</b> Given matrix {@code A} of shape {@code (M x N)}
     * and row vector {@code b} of shape {@code (1 x N)}, this computes {@code C} of shape
     * {@code (M x N)} where {@code C[i][j] = A[i][j] + b[0][j]}.
     *
     * <p><b>Role in an LLM:</b> Used in linear layers ({@code Y = X * W + b}) to add
     * a learned bias vector to every token row simultaneously.
     *
     * @param rowVec a single-row matrix of shape {@code (1 x this.cols)}
     * @return a new {@code Matrix} of shape {@code (this.rows x this.cols)}
     * @throws IllegalArgumentException if {@code rowVec} does not have shape {@code (1 x this.cols)}
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull Matrix addRowVector(@NotNull Matrix rowVec) {
        if (rowVec.rows != 1 || rowVec.cols != this.cols){
            throw new IllegalArgumentException(
                    "Row vector must have shape 1x" + this.cols + ", got " + rowVec.rows + "x" + rowVec.cols
            );
        }

        Matrix result = new Matrix(this.rows, this.cols);
        try {
            for (int i = 0; i < this.rows; i++) {
                for (int j = 0; j < this.cols; j++) {
                    result.data[result.checkedIndex(i, j)] = this.data[this.checkedIndex(i, j)] + rowVec.data[j];
                }
            }
        }
        catch (InvalidIndexException e) {
            throw new IllegalStateException("Unexpected out-of-bounds loop index", e);
        }
        return result;
    }

    /**
     * Sums all rows together vertically, collapsing this matrix into a single row vector.
     *
     * <p><b>Mathematical Definition:</b> Given matrix {@code A} of shape {@code (M x N)},
     * this computes {@code b} of shape {@code (1 x N)} where
     * {@code b[0][j] = sum_{i=0}^{M-1} A[i][j]}.
     *
     * <p><b>Role in an LLM:</b> Reverses {@link #addRowVector(Matrix)} during backpropagation
     * to accumulate bias gradients across all token rows ({@code db = sumRow(dY)}).
     *
     * @return a new {@code Matrix} of shape {@code (1 x this.cols)} containing column sums
     */
    @Contract(value = " -> new",  pure = true)
    public @NotNull Matrix sumRows() {
        // Collapse all rows down into a single 1 x cols row vector
        Matrix result = new Matrix(1, this.cols);
        float data = 0.0f;

        // Loop column-by-column (i = col), summing down every row (j = row)
        try {
            for (int i = 0; i < this.cols; i++) {
                for (int j = 0; j < this.rows; j++) {
                    // index(row, col) -> row is j, col is i
                    data += this.data[this.checkedIndex(j, i)];
                }
                result.data[i] = data;
                data = 0;
            }
        }
        catch (InvalidIndexException e) {
            throw new IllegalStateException("Unexpected out-of-bounds loop index", e);
        }
        return result;
    }

    /**
     * Returns the zero-based column index of the largest element in the specified {@code row}.
     *
     * <p><b>Mathematical Definition:</b> Given matrix {@code A} of shape {@code (M x N)}
     * and row index {@code i}, this finds {@code argmax_{j in [0, N)} A[i][j]}. If multiple
     * columns tie for the maximum value, the smallest column index is returned.
     *
     * <p><b>Role in an LLM:</b> Used during greedy decoding to select the token ID with
     * the highest raw logit or softmax probability for a given sequence position.
     *
     * @param row zero-based row index in range {@code [0, rows)}
     * @return zero-based column index of the maximum element in {@code row}
     * @throws IndexOutOfBoundsException if {@code row < 0} or {@code row >= this.rows}
     */
    @Contract(pure  = true)
    public int argmax(int row) {
        if (0 > row || row >= this.rows){
            throw new IndexOutOfBoundsException("Row index out of bounds: " + row + " (rows=" + this.rows + ")");
        }

        // Initialize with column 0 so rows containing all negative logits still work
        float max = this.data[index(row, 0)];
        int index = 0;

        // Scan remaining columns; strict '>' keeps the first index on ties
        try {
            for (int i = 1; i < this.cols; i++) {
                if (this.data[this.checkedIndex(row, i)] > max) {
                    max = this.data[this.checkedIndex(row, i)];
                    index = i;
                }
            }
        }
        catch (InvalidIndexException e) {
            throw new IllegalStateException("Unexpected out-of-bounds loop index", e);
        }
        return index;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Matrix matrix = (Matrix) o;
        if (rows != matrix.rows || cols != matrix.cols) return false;
        for (int i = 0; i < data.length; i++) {
            // Normalize -0.0 to +0.0 before comparing
            float a = data[i] + 0.0f;
            float b = matrix.data[i] + 0.0f;
            if (Float.compare(a, b) != 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(rows, cols);
        for (float v : data) {
            // Must normalize -0.0 to +0.0 here too so equal matrices have identical hashCodes
            result = 31 * result + Float.hashCode(v + 0.0f);
        }
        return result;
    }

    @Override
    public @NotNull String toString() {
        if (rows > 10 || cols > 10) {
            return "Matrix(" + rows + "x" + cols + ")";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Matrix(").append(rows).append("x").append(cols).append(")[\n");
        for (int r = 0; r < rows; r++) {
            sb.append("  [");
            for (int c = 0; c < cols; c++) {
                if (c > 0) sb.append(", ");
                sb.append(String.format("%.4f", data[r * cols + c]));
            }
            sb.append("]\n");
        }
        sb.append("]");
        return sb.toString();
    }
}