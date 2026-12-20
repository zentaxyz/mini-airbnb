package com.airbnbmini.client.core;

import javax.swing.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Chay tac vu goi API o luong nen (SwingWorker) de KHONG lam do giao dien Swing.
 */
public final class AsyncHelper {

    private AsyncHelper() {}

    public static <T> void run(
            Callable<T> backgroundTask,
            Consumer<T> onSuccess,
            Consumer<Exception> onError
    ) {
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return backgroundTask.call();
            }

            @Override
            protected void done() {
                try {
                    T result = get();
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    if (onError != null) {
                        onError.accept(e);
                    }
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    Exception ex = (cause instanceof Exception ce) ? ce : new Exception(cause);
                    if (onError != null) {
                        onError.accept(ex);
                    }
                }
            }
        };
        worker.execute();
    }
}
