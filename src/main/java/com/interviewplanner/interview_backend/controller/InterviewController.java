package com.interviewplanner.interview_backend.controller;

import com.interviewplanner.interview_backend.ai.GeminiService;
import com.interviewplanner.interview_backend.algo.MergeSort;
import com.interviewplanner.interview_backend.ds.BST;
import com.interviewplanner.interview_backend.ds.MyQueue;
import com.interviewplanner.interview_backend.ds.TopicGraph;
import com.interviewplanner.interview_backend.model.Result;
import com.interviewplanner.interview_backend.repository.ResultRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final ResultRepository repo;
    private final GeminiService gemini;

    private BST bst = new BST();
    private MyQueue<Integer> queue = new MyQueue<>();
    private TopicGraph graph = new TopicGraph();
    private Map<Integer, String> topicOf = new HashMap<>();
    private int currentDifficulty = -1;
    private int totalQuestions = 3;
    private int asked = 0;

    public InterviewController(ResultRepository repo) {
        this.repo = repo;
        String key = System.getenv("GEMINI_API_KEY");
        this.gemini = new GeminiService(key == null ? "" : key.trim());
    }

    private void reset() {
        bst = new BST();
        queue = new MyQueue<>();
        graph = new TopicGraph();
        topicOf = new HashMap<>();
        currentDifficulty = -1;
        asked = 0;
    }

    // Difficulty ko MergeSort se sort karke Queue mein lagata hai
    private void fillQueue(int[] d) {
        MergeSort.sort(d);
        for (int x : d) queue.enqueue(x);
    }

    // Default interview: 3 Java sawal
    @PostMapping("/start")
    public Map<String, Object> start() {
        reset();
        bst.insert(2, "What is a constructor?");
        bst.insert(5, "What is polymorphism?");
        bst.insert(8, "What is the difference between an interface and an abstract class?");
        topicOf.put(2, "Constructors");
        topicOf.put(5, "Polymorphism");
        topicOf.put(8, "Interfaces");
        graph.addPrerequisite("Constructors", "Classes");
        graph.addPrerequisite("Inheritance", "Classes");
        graph.addPrerequisite("Polymorphism", "Inheritance");
        graph.addPrerequisite("Interfaces", "Polymorphism");
        totalQuestions = 3;
        fillQueue(new int[]{8, 2, 5});
        return next();
    }

    // Custom interview: job title + requirements + resume se AI sawal banata hai
    @PostMapping("/custom")
    public Map<String, Object> custom(@RequestBody Map<String, String> body) throws Exception {
        String job = body.getOrDefault("jobTitle", "").trim();
        String req = body.getOrDefault("requirements", "").trim();
        String resume = body.getOrDefault("resume", "").trim();
        if (resume.length() > 3000) resume = resume.substring(0, 3000);

        String prompt = "You are an expert interview designer. Job title: " + job + ". "
                + "Job requirements: " + req + ". "
                + "Candidate resume: " + (resume.isEmpty() ? "not provided" : resume) + ". "
                + "Create exactly 5 interview questions tailored to this job and resume, ordered from easiest to hardest. "
                + "Output exactly 5 lines. Each line must be: Topic | Prerequisite topic | Question. "
                + "No numbering, no headings, no extra text.";
        String text = gemini.ask(prompt);

        reset();
        int[] diffs = new int[5];
        int n = 0;
        for (String line : text.split("\n")) {
            String[] p = line.split("\\|");
            if (p.length < 3 || n >= 5) continue;
            int d = 2 * (n + 1);
            String topic = p[0].trim();
            String pre = p[1].trim();
            String question = p[2].trim();
            bst.insert(d, question);
            topicOf.put(d, topic);
            graph.addPrerequisite(topic, pre);
            diffs[n++] = d;
        }
        if (n == 0) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Could not generate questions. Try again.");
            return err;
        }
        totalQuestions = n;
        int[] used = new int[n];
        System.arraycopy(diffs, 0, used, 0, n);
        Random r = new Random();
        for (int i = n - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = used[i];
            used[i] = used[j];
            used[j] = t;
        }
        fillQueue(used);
        return next();
    }

    @GetMapping("/next")
    public Map<String, Object> next() {
        Map<String, Object> res = new HashMap<>();
        res.put("total", totalQuestions);
        if (queue.isEmpty()) {
            res.put("finished", true);
            return res;
        }
        currentDifficulty = queue.dequeue();
        asked++;
        res.put("finished", false);
        res.put("number", asked);
        res.put("difficulty", currentDifficulty);
        res.put("question", bst.search(currentDifficulty));
        res.put("topic", topicOf.get(currentDifficulty));
        return res;
    }

    @PostMapping("/answer")
    public Map<String, Object> answer(@RequestBody Map<String, String> body) throws Exception {
        String answer = body.getOrDefault("answer", "");
        String question = bst.search(currentDifficulty);

        String prompt = "You are a professional interview coach. "
                + "The candidate may answer in English, Urdu or Roman Urdu; understand any of them. "
                + "ALWAYS reply in formal, professional English only. "
                + "Question: " + question + " Candidate answer: " + answer + " "
                + "Reply in this format only: Score: X/10. Feedback: one or two short, professional sentences.";
        String feedback = gemini.ask(prompt);

        Matcher m = Pattern.compile("Score:\\s*(\\d+)").matcher(feedback);
        int score = m.find() ? Integer.parseInt(m.group(1)) : 0;

        Map<String, Object> res = new HashMap<>();
        res.put("score", score);
        res.put("feedback", feedback);
        String topic = topicOf.get(currentDifficulty);
        if (score < 5 && topic != null) {
            List<String> path = graph.getLearningPath(topic);
            res.put("learningPath", path);
        }
        repo.save(new Result(question, answer, score, feedback));
        return res;
    }
}