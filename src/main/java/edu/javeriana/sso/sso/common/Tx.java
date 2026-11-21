package edu.javeriana.sso.sso.common;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class Tx {
    private Tx() {}

    /** Ejecuta la acción tras el commit (así no se publica un evento de algo que la BD revirtió). Sin transacción: de inmediato. */
    public static void despuesDeCommit(Runnable accion) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    accion.run();
                }
            });
        } else {
            accion.run();
        }
    }
}
