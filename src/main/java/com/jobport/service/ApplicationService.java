package com.jobport.service;

import com.jobport.model.Application;
import com.jobport.model.ApplicationStatus;
import com.jobport.model.Job;
import com.jobport.model.User;
import com.jobport.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Value("${app.upload.dir:uploads/resumes}")
    private String uploadDir;

    public Application apply(Job job, User student, MultipartFile resumeFile, String coverLetter) throws IOException {
        Application application = new Application();
        application.setJob(job);
        application.setStudent(student);
        application.setCoverLetter(coverLetter);

        if (resumeFile != null && !resumeFile.isEmpty()) {
            String fileName = saveResume(resumeFile, student.getId());
            application.setResumePath(fileName);
        }

        return applicationRepository.save(application);
    }

    private String saveResume(MultipartFile file, Long studentId) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalName = file.getOriginalFilename();
        String extension = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".pdf";
        String fileName = "resume_" + studentId + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    public boolean hasApplied(Job job, User student) {
        return applicationRepository.existsByJobAndStudent(job, student);
    }

    public List<Application> findByStudent(User student) {
        return applicationRepository.findByStudent(student);
    }

    public List<Application> findByJob(Job job) {
        return applicationRepository.findByJob(job);
    }

    public List<Application> findByJobRecruiter(User recruiter) {
        return applicationRepository.findByJobRecruiter(recruiter);
    }

    public Optional<Application> findById(Long id) {
        return applicationRepository.findById(id);
    }

    public void updateStatus(Long applicationId, ApplicationStatus status) {
        applicationRepository.findById(applicationId).ifPresent(app -> {
            app.setStatus(status);
            applicationRepository.save(app);
        });
    }

    public long countAll() {
        return applicationRepository.count();
    }
}
