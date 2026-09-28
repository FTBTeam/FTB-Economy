package dev.ftb.mods.ftbeconomy.api.resource;

/**
 * Used to store a temporary shadow copy of the object being modified. Modifications made to the shadow copy do not
 * affect the underlying object until the {@link #commit()} method is called.
 * <p>
 * The implementation is responsible for making a copy of the original wrapped object, although it is free to use
 * a lazy copy-on-write approach (or even copy-on-read for mutable objects, like those containing item stacks), as
 * long as no changes are made to the original wrapped object until {@code commit()} is called.
 *
 * @param <T> the type of object being shadowed
 */
public interface TransactionContext <T> {
    /**
     * Get the shadow copy of the object being modified. All changes should be made to this object.
     * @return the shadow copy
     */
    T getStore();

    /**
     * Commit any changes made, basically copying the shadow store back to the original wrapped object.
     */
    void commit();

    /**
     * Convenience method to get a special passthrough context which can be used when no transaction is in effect.
     * In this case, the shadow store <em>is</em> the wrapped object, and any changes to it take effect immediately.
     * The {@code commit()} method is a no-op.
     *
     * @param wrapped the wrapped object
     * @return a passthrough context for the wrapped object
     * @param <T> the wrapped object type
     */
    static <T> TransactionContext<T> passThrough(T wrapped) {
        return new Passthrough<>(wrapped);
    }

    class Passthrough<T> implements TransactionContext<T> {
        private final T wrapped;

        public Passthrough(T wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public T getStore() {
            return wrapped;
        }

        @Override
        public void commit() {
            // no-op
        }
    }
}
