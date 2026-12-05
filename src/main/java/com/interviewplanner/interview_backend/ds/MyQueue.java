package com.interviewplanner.interview_backend.ds;

public class MyQueue<T> {
    private class Node {
        T data;
        Node next;
        Node(T d) { data = d; }
    }

    private Node front, rear;
    private int size;

    public void enqueue(T item) {
        Node n = new Node(item);
        if (rear == null) {
            front = rear = n;
        } else {
            rear.next = n;
            rear = n;
        }
        size++;
    }

    public T dequeue() {
        if (isEmpty()) throw new RuntimeException("Queue empty");
        T val = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return val;
    }

    public T peek() {
        if (isEmpty()) throw new RuntimeException("Queue empty");
        return front.data;
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }
}