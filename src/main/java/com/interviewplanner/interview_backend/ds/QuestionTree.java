package com.interviewplanner.interview_backend.ds;
import java.util.ArrayList;
import java.util.List;

public class QuestionTree {

    public static class TreeNode {
        public String name;
        public List<TreeNode> children = new ArrayList<>();
        public List<String> questions = new ArrayList<>();

        public TreeNode(String name) {
            this.name = name;
        }
    }

    private TreeNode root = new TreeNode("Root");

    // parent ke andar naya folder (category) banata hai
    public TreeNode addCategory(TreeNode parent, String name) {
        TreeNode node = new TreeNode(name);
        parent.children.add(node);
        return node;
    }

    // kisi category mein sawal daalta hai
    public void addQuestion(TreeNode category, String question) {
        category.questions.add(question);
    }

    // naam se category dhoondta hai (DFS)
    public TreeNode find(String name) {
        return find(root, name);
    }

    private TreeNode find(TreeNode node, String name) {
        if (node.name.equalsIgnoreCase(name)) return node;
        for (TreeNode child : node.children) {
            TreeNode result = find(child, name);
            if (result != null) return result;
        }
        return null;
    }

    public TreeNode getRoot() { return root; }

    // poora tree print karta hai
    public void print() {
        print(root, 0);
    }

    private void print(TreeNode node, int level) {
        System.out.println("  ".repeat(level) + node.name);
        for (String q : node.questions) {
            System.out.println("  ".repeat(level + 1) + "- " + q);
        }
        for (TreeNode child : node.children) {
            print(child, level + 1);
        }
    }
}