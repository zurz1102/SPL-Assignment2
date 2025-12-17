package memory;

public class SharedMatrix {

    private volatile SharedVector[] vectors = {}; // underlying vectors

    public SharedMatrix() {
        // empty constructor, nothing to initialize.
    }

    public SharedMatrix(double[][] matrix) {
        // TODO: construct matrix as row-major SharedVectors
        loadRowMajor(matrix);
    }

    public void loadRowMajor(double[][] matrix) {
        // TODO: replace internal data with new row-major matrix
        if (matrix == null) {
            throw new IllegalArgumentException("matrix is null");
        }
        SharedVector[] newVectors = new SharedVector[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            double[] row = matrix[i];
            if (row == null) {
                throw new IllegalArgumentException("row " + i + " is null");
            }
            newVectors[i] = new SharedVector(row, VectorOrientation.ROW_MAJOR);
        }
        this.vectors = newVectors;
    }

    public void loadColumnMajor(double[][] matrix) {
        // TODO: replace internal data with new column-major matrix
        if (matrix == null) {
            throw new IllegalArgumentException("matrix is null");
        }
        int rows = matrix.length;
        int cols;
        if (rows == 0) {
            cols = 0;
        } else {
            cols = matrix[0].length;
        }
        for (int i = 0; i < rows; i++) {
            if (matrix[i] == null || matrix[i].length != cols) {
                throw new IllegalArgumentException("matrix is not rectangular");
            }
        }
        SharedVector[] newVecs = new SharedVector[cols];
        for (int j = 0; j < cols; j++) {
            double[] col = new double[rows];
            for (int i = 0; i < rows; i++) {
                col[i] = matrix[i][j];
            }
            newVecs[j] = new SharedVector(col, VectorOrientation.COLUMN_MAJOR);
        }
        this.vectors = newVecs;
    }

    public double[][] readRowMajor() {
        // TODO: return matrix contents as a row-major double[][]
        SharedVector[] local = vectors;
        if (local.length == 0) {
            return new double[0][0];
        }
        VectorOrientation orientation = getOrientation();
        int rows;
        int cols;
        if (orientation == VectorOrientation.ROW_MAJOR) {
            rows = local.length;
            cols = local[0].length();
        } else {
            cols = local.length;
            rows = local[0].length();
        }
        double[][] result = new double[rows][cols];
        acquireAllVectorReadLocks(local);
        try {
            if (orientation == VectorOrientation.ROW_MAJOR) {
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        result[i][j] = local[i].get(j);
                    }
                }
            } else {
                for (int j = 0; j < cols; j++) {
                    for (int i = 0; i < rows; i++) {
                        result[i][j] = local[j].get(i);
                    }
                }
            }
        } finally {
            releaseAllVectorReadLocks(local);
        }
        return result;
    }

    public SharedVector get(int index) {
        // TODO: return vector at index
        SharedVector[] local = vectors;
        if (index < 0 || index >= local.length) {
            throw new IndexOutOfBoundsException("index: " + index);
        }
        return local[index];
    }

    public int length() {
        // TODO: return number of stored vectors
        SharedVector[] local = vectors;
        return local.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return orientation
        SharedVector[] local = vectors;
        if (local.length == 0) {
            return null;
        }
        return local[0].getOrientation();
    }

    private void acquireAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: acquire read lock for each vector
        for (SharedVector v : vecs) {
            v.readLock();
        }
    }

    private void releaseAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: release read locks
        for (int i = vecs.length - 1; i >= 0; i--) {
            vecs[i].readUnlock();
        }
    }

    private void acquireAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: acquire write lock for each vector
        for (SharedVector v : vecs) {
            v.writeLock();
        }
    }

    private void releaseAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: release write locks
        for (int i = vecs.length - 1; i >= 0; i--) {
            vecs[i].writeUnlock();
        }
    }
}
