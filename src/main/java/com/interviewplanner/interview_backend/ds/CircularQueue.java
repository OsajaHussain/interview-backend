package com.interviewplanner.interview_backend.ds;

public class CircularQueue<T> {
    private Object[] arr;
    private int front = 0, rear = -1, size = 0;
    private int capacity;

    public CircularQueue(int capacity) {
        this.capacity = capacity;
        arr = new Object[capacity];
    }

    // Jab queue full ho to sab se purana item hat jata hai
    public void add(T item) {
        if (size == capacity) {
            front = (front + 1) % capacity;
            size--;
        }
        rear = (rear + 1) % capacity;
        arr[rear] = item;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T remove() {
        if (size == 0) throw new RuntimeException("Queue empty");
        T val = (T) arr[front];
        front = (front + 1) % capacity;
        size--;
        return val;
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }
}