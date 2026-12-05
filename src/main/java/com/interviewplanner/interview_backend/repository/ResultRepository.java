package com.interviewplanner.interview_backend.repository;

import com.interviewplanner.interview_backend.model.Result;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ResultRepository extends MongoRepository<Result, String> {
}