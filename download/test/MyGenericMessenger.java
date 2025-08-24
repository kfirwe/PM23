package test;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class MyGenericMessenger extends Messenger {

    private final Consumer<String> logic;
    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();
    private final AtomicBoolean closing = new AtomicBoolean(false);
    private final Thread worker;

    public MyGenericMessenger(int id, Consumer<String> logic) {
        super(id);
        this.logic = logic;
        this.worker = new Thread(this::runLoop, "MyGenericMessenger-"+id);
        this.worker.setDaemon(true);
        this.worker.start();
    }

    private void runLoop(){
        try{
            while(true){
                if(closing.get() && queue.isEmpty()){
                    break; // stop after processing all messages that arrived before close()
                }
                String msg = queue.poll(100, TimeUnit.MILLISECONDS);
                if(msg == null){
                    continue; // rest
                }
                try{
                    logic.accept(msg);
                }catch(Throwable t){
                    // swallow exceptions from user logic to avoid killing the worker
                }
            }
        }catch(InterruptedException ie){
            // exit
        } finally {
            // No special draining needed; jobs remain queued for next worker
        }
    }

    @Override
    void addMessage(String msg) {
        if(!closing.get()){
            queue.offer(msg);
        }
    }

    @Override
    void close() {
        closing.set(true);
        // do not interrupt; allow draining of existing messages
        // wait for the worker to finish
        try{
            worker.join();
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
}
