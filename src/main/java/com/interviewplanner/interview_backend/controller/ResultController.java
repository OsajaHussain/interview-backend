package com.interviewplanner.interview_backend.controller;

import com.interviewplanner.interview_backend.model.Result;
import com.interviewplanner.interview_backend.repository.ResultRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultRepository repo;

    public ResultController(ResultRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public Result save(@RequestBody Result result) {
        return repo.save(result);
    }

    @GetMapping
    public List<Result> all() {
        return repo.findAll();
    }
}