package no.uio.ifi.task;


/* You are allowed to 1. add modifiers to fields and method signatures and 2. add code at the marked places, including removing the following return */
public class LinkedQueue<T> {
    private Node<T> head;
    private Node<T> tail;

    public Node<T> find(T t){
        Node<T> node = head;

        while (node != null && node.content != t) {
            node = node.next;
        }

        return node;
    }

    public synchronized void insert(T t){
        Node<T> newNode = new Node<>(t);
        
        if (tail == null) {
            head = newNode;
        } else {
            tail.next = newNode;
        }
        tail = newNode;
    }

    public synchronized T delfront(){
        if (head == null) return null;

        if (head == tail) tail = null;

        T value = head.content;
        head = head.next;

        return value;
    }
}
