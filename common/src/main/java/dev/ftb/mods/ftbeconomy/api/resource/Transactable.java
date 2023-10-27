package dev.ftb.mods.ftbeconomy.api.resource;

/**
 * An object which support transactions: once a transaction has started, any subsequent changes are made to a
 * shadow copy of the object, and are not reflected in the original object until the transaction is committed. An active
 * transaction should be properly rolled back if it needs to be cancelled.
 */
public interface Transactable {
    /**
     * Start a transaction. The implementing object should maintain a {@link TransactionContext} object, which is
     * passed to methods that make changes to that object. If no transaction is active, the object should pass a
     * {@link TransactionContext.Passthrough} object instead.
     *
     * @throws IllegalStateException if a transaction is already in progress
     */
    void startTransaction();

    /**
     * Check if a transaction is currently active; if no transaction is active, any changes will affect the underlying
     * storage directly.
     *
     * @return true if a transaction is active, false otherwise
     */
    boolean hasTransaction();

    /**
     * Commit any changes made to the storage since the transaction started back to the underlying storage object.
     *
     * @throws IllegalStateException if no transaction is in progress
     */
    void commit();

    /**
     * Cancel the in-progress transaction, undoing any changes made since the transaction was started.
     *
     * @throws IllegalStateException if no transaction is in progress
     */
    void rollback();

    default void endTransaction(boolean commit) {
        if (commit) {
            commit();
        } else {
            rollback();
        }
    }

    /**
     * Convenience method to start a transaction on a transactable object.
     *
     * @param object a transactable object
     * @return the object, with a transaction started
     * @param <T> the object type
     */
    static <T extends Transactable> T start(T object) {
        object.startTransaction();
        return object;
    }
}
