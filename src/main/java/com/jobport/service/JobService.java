package com.jobport.service;

import com.jobport.model.Job;
import com.jobport.model.JobType;
import com.jobport.model.User;
import com.jobport.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    public Job save(Job job) {
        return jobRepository.save(job);
    }

    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }

    public List<Job> findAllActive() {
        return jobRepository.findByActiveTrue();
    }

    public List<Job> findAll() {
        return jobRepository.findAll();
    }

    public List<Job> findByRecruiter(User recruiter) {
        return jobRepository.findByRecruiter(recruiter);
    }

    public List<Job> searchJobs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return jobRepository.findByActiveTrue();
        }
        return jobRepository.searchJobs(keyword.trim());
    }

    public List<Job> searchJobsWithFilter(String keyword, String jobTypeStr) {
        JobType jobType = null;
        if (jobTypeStr != null && !jobTypeStr.isEmpty()) {
            try {
                jobType = JobType.valueOf(jobTypeStr);
            } catch (IllegalArgumentException ignored) {}
        }

        String kw = (keyword == null) ? "" : keyword.trim();

        if (kw.isEmpty() && jobType == null) {
            return jobRepository.findByActiveTrue();
        }
        return jobRepository.searchJobsWithFilter(kw, jobType);
    }

    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }

    public void toggleActive(Long id) {
        jobRepository.findById(id).ifPresent(job -> {
            job.setActive(!job.isActive());
            jobRepository.save(job);
        });
    }

    public long countActive() {
        return jobRepository.countByActiveTrue();
    }

    public long countAll() {
        return jobRepository.count();
    }
}
