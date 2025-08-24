package test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class MyCompletableFuture<V> {
    private V value = null;
    private boolean isSet = false;

    private final List<Consumer<V>> acceptors = new ArrayList<>();
    private final List<ThenApplyEntry<?, ?>> thenApplyEntries = new ArrayList<>();

    private static final class ThenApplyEntry<R, V> {
        final Function<V, R> fn;
        final MyCompletableFuture<R> target;
        ThenApplyEntry(Function<V, R> fn, MyCompletableFuture<R> target){
            this.fn = fn;
            this.target = target;
        }
    }

    /** set the value and trigger the reaction chain */
    public synchronized void set(V v){
        if(isSet) return; // ignore duplicate sets
        this.value = v;
        this.isSet = true;

        // trigger thenAccept
        for(Consumer<V> c : acceptors){
            try { c.accept(v); } catch(Throwable t){ /* swallow per spec */ }
        }
        // trigger thenApply: compute R and set to target future
        for(ThenApplyEntry<?, ?> eRaw : thenApplyEntries){
            @SuppressWarnings("unchecked")
            ThenApplyEntry<Object, V> e = (ThenApplyEntry<Object, V>) eRaw;
            Object r = e.fn.apply(v);
            e.target.set(r);
        }
        // no longer need listeners
        acceptors.clear();
        thenApplyEntries.clear();
    }

    /** return value immediately (can be null if not set yet) */
    public synchronized V get(){
        return value;
    }

    /** define the action that will consume V once it is set */
    public synchronized void thenAccept(Consumer<V> c){
        if(isSet){
            // already have value -> run immediately
            try { c.accept(value); } catch(Throwable t){}
        }else{
            acceptors.add(c);
        }
    }

    /** define a mapping V->R and return a future that will hold R */
    public synchronized <R> MyCompletableFuture<R> thenApply(Function<V, R> f){
        MyCompletableFuture<R> next = new MyCompletableFuture<>();
        if(isSet){
            // compute immediately
            R r = f.apply(value);
            next.set(r);
        }else{
            thenApplyEntries.add(new ThenApplyEntry<R, V>(f, next));
        }
        return next;
    }
}
