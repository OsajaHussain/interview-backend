package com.interviewplanner.interview_backend.ds;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TopicGraph {

    private Map<String, List<String>> prerequisites = new HashMap<>();

    public void addTopic(String topic) {
        prerequisites.putIfAbsent(topic, new ArrayList<>());
    }

    public void addPrerequisite(String topic, String prereq) {
        addTopic(topic);
        addTopic(prereq);
        prerequisites.get(topic).add(prereq);
    }

    public List<String> getLearningPath(String topic) {
        List<String> path = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        dfs(topic, visited, path);
        return path;
    }

    private void dfs(String topic, Set<String> visited, List<String> path) {
        if (!prerequisites.containsKey(topic) || visited.contains(topic)) return;
        visited.add(topic);
        for (String prereq : prerequisites.get(topic)) {
            dfs(prereq, visited, path);
        }
        path.add(topic);
    }

    public boolean hasTopic(String topic) {
        return prerequisites.containsKey(topic);
    }
}