package com.jobport.repository;

import com.jobport.model.Application;
import com.jobport.model.Job;
import com.jobport.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudent(User student);

    List<Application> findByJob(Job job);

    boolean existsByJobAndStudent(Job job, User student);

    Optional<Application> findByJobAndStudent(Job job, User student);

    @Query("SELECT a FROM Application a JOIN a.job j WHERE j.recruiter = :recruiter")
    List<Application> findByJobRecruiter(@Param("recruiter") User recruiter);

    long countByJob(Job job);
}
