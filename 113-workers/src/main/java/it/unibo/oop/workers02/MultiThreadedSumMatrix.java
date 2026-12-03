package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;

/**
 * This is a standard implementation of the calculation for a matrix.
 *
 */
public final class MultiThreadedSumMatrix implements SumMatrix {

    private final int nthread;

    /**
     * Builds a multithreaded matrix sum.
     *
     * @param nthread
     *            no. of thread performing the sum.
     */
    public MultiThreadedSumMatrix(final int nthread) {
        this.nthread = nthread;
    }

    @Override
    public double sum(final double[][] matrix) {
        final int size = matrix.length % nthread + matrix.length / nthread;
        /*
         * Build a list of workers
         */
        final List<Worker> workers = new ArrayList<>(nthread);
        for (int start = 0; start < matrix.length; start += size) {
            workers.add(new Worker(matrix, start, size));
        }
        /*
         * Start them
         */
        for (final Worker w: workers) {
            w.start();
        }
        /*
         * Wait for every one of them to finish.
         */
        double sum = 0;
        for (final Worker worker: workers) {
            try {
                worker.join();
                sum += worker.getResult();
            } catch (final InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }
        /*
         * Return the sum
         */
        return sum;
    }

    private static class Worker implements Runnable {
        private final double[][] list;
        private final int startpos;
        private final int nlines;
        private final Thread thread;
        private double res;

        /**
         * Build a new worker.
         *
         * @param list
         *            the list to sum
         * @param startpos
         *            the initial position of the first line for this worker
         * @param nlines
         *            the no. of lines to sum up for this worker
         */
        @SuppressWarnings("PMD.ArrayIsStoredDirectly")
        Worker(final double[][] list, final int startpos, final int nlines) {
            this.list = list;
            this.startpos = startpos;
            this.nlines = nlines;
            this.thread = new Thread(this);
        }

        void start() {
            thread.start();
        }

        void join() throws InterruptedException {
            thread.join();
        }

        @Override
        public synchronized void run() {
            // Println used to show the working ranges for debugging purposes
            IO.println("Working from line " + startpos + " to line " + (startpos + nlines - 1));
            for (int i = startpos; i < list.length && i < startpos + nlines; i++) {
                for (final double num: list[i]) {
                    this.res += num;
                }
            }
        }

        /**
         * Returns the result of summing up the integers within the selected lines.
         *
         * @return the sum of every element in the selected lines
         */
        synchronized double getResult() {
            return this.res;
        }

    }
}
