package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.ResourceSink;
import dev.ftb.mods.ftbeconomy.api.resource.ResourceSource;
import dev.ftb.mods.ftbeconomy.api.resource.TransactionContext;

import java.util.function.Supplier;

public abstract class AbstractSourceSink<T> implements ResourceSource, ResourceSink {
    private final Supplier<TransactionContext<T>> contextCreator;
    private final Supplier<TransactionContext<T>> contextResetter;

    protected TransactionContext<T> txContext;
    private boolean txActive;

    protected AbstractSourceSink(Supplier<TransactionContext<T>> contextCreator, Supplier<TransactionContext<T>> contextResetter) {
        this.contextCreator = contextCreator;
        this.contextResetter = contextResetter;

        txContext = contextResetter.get();
        txActive = false;
    }

    @Override
    public void startTransaction() {
        if (txActive) {
            throw new IllegalStateException("transaction in progress!");
        }
        txContext = contextCreator.get();
        txActive = true;
    }

    @Override
    public boolean hasTransaction() {
        return txActive;
    }

    @Override
    public void commit() {
        endTx(true);
    }

    @Override
    public void rollback() {
        endTx(false);
    }

    protected T getStore() {
        return txContext.getStore();
    }

    private void endTx(boolean commit) {
        if (!txActive) {
            throw new IllegalStateException("no transaction in progress!");
        }
        if (commit) {
            txContext.commit();
        }
        txContext = contextResetter.get();
        txActive = false;
    }
}
