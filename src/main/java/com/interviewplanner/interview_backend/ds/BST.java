package com.interviewplanner.interview_backend.ds;

public class BST {

    private class Node {
        int difficulty;
        String question;
        Node left, right;

        Node(int difficulty, String question) {
            this.difficulty = difficulty;
            this.question = question;
        }
    }

    private Node root;
    private int size;

    // naya sawal daalta hai (difficulty ke hisaab se sahi jagah par)
    public void insert(int difficulty, String question) {
        root = insert(root, difficulty, question);
    }

    private Node insert(Node node, int difficulty, String question) {
        if (node == null) {
            size++;
            return new Node(difficulty, question);
        }
        if (difficulty < node.difficulty) {
            node.left = insert(node.left, difficulty, question);
        } else {
            node.right = insert(node.right, difficulty, question);
        }
        return node;
    }

    // difficulty se sawal dhoondta hai (nahi mila to null)
    public String search(int difficulty) {
        Node current = root;
        while (current != null) {
            if (difficulty == current.difficulty) return current.question;
            if (difficulty < current.difficulty) current = current.left;
            else current = current.right;
        }
        return null;
    }

    // sawal aasan se mushkil ki tarteeb mein print karta hai (in-order)
    public void printSorted() {
        printSorted(root);
    }

    private void printSorted(Node node) {
        if (node == null) return;
        printSorted(node.left);
        System.out.println(node.difficulty + " -> " + node.question);
        printSorted(node.right);
    }

    public int size() { return size; }
}