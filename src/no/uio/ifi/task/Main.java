package no.uio.ifi.task;

import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* You are allowed to 1. add modifiers to fields and method signatures of subclasses, and 2. add code at the marked places, including removing the following return */
public class Main {
    public static void main(String[] args) throws InterruptedException {

        LinkedQueue<Integer> inputQueue = new LinkedQueue<>();
        LinkedQueue<Integer> evenQueue = new LinkedQueue<>();
        LinkedQueue<Integer> oddQueue = new LinkedQueue<>();

        HashMap<Boolean, LinkedQueue<Integer>> layer = new HashMap<>();
        layer.put(true, evenQueue);
        layer.put(false, oddQueue);

        int n = 1000;

        ExecutorService inputExc = Executors.newCachedThreadPool();
        /* start n threads, each adding a single number to inputQueue */
        for (int i = 1; i <= n; i++) {
            int number = i;
            inputExc.submit(() -> {
                inputQueue.insert(number);
            });
        }
        inputExc.shutdown();

        Mapper<Integer, Boolean> mapper1 = new Mapper<Integer, Boolean>(layer) {
            @Override
            synchronized void transform(Integer input) {
                /* take number and put it into the right queue */
                this.count++;
                LinkedQueue<Integer> queue = this.layer.get(input % 2 == 0);
                queue.insert(input*input);
            }
        };
        Mapper<Integer, Boolean> mapper2 = new Mapper<Integer, Boolean>(layer) {
            @Override
            synchronized void transform(Integer input) {
                /* take number and put it into the right queue */
                this.count++;
                LinkedQueue<Integer> queue = this.layer.get(input % 2 == 0);
                queue.insert(input*input);
            }
        };



        ExecutorService distribute = Executors.newCachedThreadPool();
        /* TODO: start n threads, each taking a single number from inputQueue to either mapper1 or mapper2
        *        each mapper must have the same amount of work
        *        the mapper must add its number to the correct queue*/
        for (int i = 1; i <= n; i++) {
            distribute.submit(() -> {                
                Integer number;
                do { 
                    number = inputQueue.delfront();
                } while (number == null);

                Mapper<Integer, Boolean> mapper = (mapper1.count <= mapper2.count) ? mapper1 : mapper2;

                mapper.transform(number);
            });
        }
        distribute.shutdown();

        Reducer<Integer> reducer1 = new Reducer<Integer>() {
            @Override
            protected synchronized void reduce(Integer input) {
                this.count++;
                this.current += input;
            }
        };
        Reducer<Integer> reducer2 = new Reducer<Integer>() {

            @Override
            protected synchronized void reduce(Integer input) {
                this.count++;
                this.current += input;
            }
        };


        ExecutorService reduce = Executors.newCachedThreadPool();

        /* TODO: start n threads, each taking one number from either queue and giving it to a reducer.
        *        Reducer 1 will only add even numbers, reducer 2 will only add off numbers */
        for (int i = 1; i <= n; i++) {
            reduce.submit(() -> {
                Boolean takeFromEven = (reducer1.count <= reducer2.count);   // reading count may be inefficient, could also decide queue to take from based on own number
                LinkedQueue<Integer> queue = layer.get(takeFromEven);
                Reducer<Integer> reducer = takeFromEven ? reducer1 : reducer2;

                Integer square;
                do { 
                    square = queue.delfront();
                } while (square == null);

                reducer.reduce(square);
            });
        }
        reduce.shutdown();

        Thread.sleep(2000);
        System.out.println("Sum even: "+reducer1.current);
        System.out.println("Sum odd: "+reducer2.current);

        int total = 0;
        for(int i = 1; i<= n; i++){
            total += i*i;
        }
        System.out.println(total - (reducer1.current + reducer2.current));
    }
}