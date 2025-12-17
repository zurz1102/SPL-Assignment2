package memory;

import java.util.concurrent.locks.ReadWriteLock;

public class SharedVector {

    private double[] vector;
    private VectorOrientation orientation;
    private ReadWriteLock lock = new java.util.concurrent.locks.ReentrantReadWriteLock();

    public SharedVector(double[] vector, VectorOrientation orientation) {
        // TODO: store vector data and its orientation
        this.vector = vector;
        this.orientation = orientation;
    }

    public double get(int index) {
        // TODO: return element at index (read-locked)
        readLock();
        try {
            return vector[index];
        } finally {
            readUnlock();
        }
    }

    public int length() {
        // TODO: return vector length
        return vector.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return vector orientation
        return orientation;
    }

    public void writeLock() {
        // TODO: acquire write lock
        lock.writeLock().lock();
    }

    public void writeUnlock() {
        // TODO: release write lock
        lock.writeLock().unlock();
    }

    public void readLock() {
        // TODO: acquire read lock
        lock.readLock().lock();
    }

    public void readUnlock() {
        // TODO: release read lock
        lock.readLock().unlock();
    }

    public void transpose() {
        // TODO: transpose vector
    }

    public void add(SharedVector other) {
        // TODO: add two vectors
        if (other == null) throw new IllegalArgumentException("other is null");
        if (this.length() != other.length()) throw new IllegalArgumentException("Vector lengths do not match");
        double[] tmp = new double[other.length()];
        other.readLock();
        try {
            for (int i = 0; i < tmp.length; i++) {
                tmp[i] = other.vector[i];
            }
        } finally {
            other.readUnlock();
        }
        this.writeLock();
        try {
            for (int i = 0; i < vector.length; i++) {
                vector[i] += tmp[i];
            }
        } finally {
            this.writeUnlock();
        }
    }

    public void negate() {
        // TODO: negate vector
        writeLock();
        try {
            for (int i = 0; i < vector.length; i++) {
                vector[i] = -vector[i];
            }
        } finally {
            writeUnlock();
        }
    }

    public double dot(SharedVector other) {
        // TODO: compute dot product (row · column)
        if (other == null) {
            throw new IllegalArgumentException("other is null");
        }
        if (this.length() != other.length()) {
            throw new IllegalArgumentException("Vector lengths do not match");
        }
        double[] tmp = new double[other.length()];
        other.readLock();
        try {
            for (int i = 0; i < tmp.length; i++) {
                tmp[i] = other.vector[i];
            }
        } finally {
            other.readUnlock();
        }
        double sum = 0.0;
        this.readLock();
        try {
            for (int i = 0; i < vector.length; i++) {
                sum += vector[i] * tmp[i];
            }
        } finally {
            this.readUnlock();
        }
        return sum;
    }

    public void vecMatMul(SharedMatrix matrix) {
        // TODO: compute row-vector × matrix
        if (matrix == null) {
            throw new IllegalArgumentException("matrix is null");
        }
        if (this.orientation != VectorOrientation.ROW_MAJOR) {
            throw new IllegalStateException("vecMatMul requires ROW vector");
        }
        if (matrix.getOrientation() != VectorOrientation.COLUMN_MAJOR) {
            throw new IllegalStateException("Matrix must be COLUMN-major for vecMatMul");
        }
        if (this.length() != matrix.get(0).length()) {
            throw new IllegalArgumentException("Dimension mismatch");
        }
        int cols = matrix.length();
        double[] result = new double[cols];
        for (int j = 0; j < cols; j++) {
            SharedVector col = matrix.get(j);
            double[] tmp = new double[col.length()];
            col.readLock();
            try {
                for (int i = 0; i < tmp.length; i++) {
                    tmp[i] = col.get(i);
                }
            } finally {
                col.readUnlock();
            }
            double sum = 0.0;
            this.readLock();
            try {
                for (int i = 0; i < vector.length; i++) {
                    sum += vector[i] * tmp[i];
                }
            } finally {
                this.readUnlock();
            }

            result[j] = sum;
        }
        this.writeLock();
        try {
            this.vector = result;
            this.orientation = VectorOrientation.ROW_MAJOR;
        } finally {
            this.writeUnlock();
        }
    }
}
