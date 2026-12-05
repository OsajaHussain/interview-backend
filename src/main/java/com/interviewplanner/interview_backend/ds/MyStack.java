package com.interviewplanner.interview_backend.ds;

public class MyStack<T> {
    private class Node {
        T data;
        Node next;
        Node(T d) { data = d; }
    }

    private Node top;
    private int size;

    public void push(T item) {
        Node n = new Node(item);
        n.next = top;
        top = n;
        size++;
    }

    public T pop() {
        if (isEmpty()) throw new RuntimeException("Stack empty");
        T val = top.data;
        top = top.next;
        size--;
        return val;
    }

    public T peek() {
        if (isEmpty()) throw new RuntimeException("Stack empty");
        return top.data;
    }

    public boolean isEmpty() { return top == null; }

    public int size() { return size; }
}