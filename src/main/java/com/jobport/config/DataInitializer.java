package com.jobport.config;

import com.jobport.model.*;
import com.jobport.repository.JobRepository;
import com.jobport.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds demo data on first startup.
 * Safe to keep — skips if data already exists.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;  // already seeded

        // Admin
        User admin = new User();
        admin.setName("Admin User");
        admin.setEmail("admin@jobport.com");
        admin.setPassword(encoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        // Recruiter
        User recruiter = new User();
        recruiter.setName("Priya Sharma");
        recruiter.setEmail("recruiter@techcorp.com");
        recruiter.setPassword(encoder.encode("recruiter123"));
        recruiter.setRole(Role.RECRUITER);
        recruiter.setPhone("9876543210");
        userRepository.save(recruiter);

        // Student
        User student = new User();
        student.setName("Rahul Kumar");
        student.setEmail("student@test.com");
        student.setPassword(encoder.encode("student123"));
        student.setRole(Role.STUDENT);
        student.setPhone("9123456789");
        userRepository.save(student);

        // Sample Jobs
        String[][] jobData = {
            {"Software Engineer Intern", "TechCorp Solutions", "Bangalore", "INTERNSHIP", "₹20,000/month",
             "Join our engineering team to build scalable web applications. Work with senior engineers on real-world projects.",
             "• B.Tech/B.E. in CS or related field\n• Knowledge of Java or Python\n• Basic understanding of REST APIs\n• Good communication skills"},
            {"Frontend Developer", "Innovate Labs", "Remote", "FULL_TIME", "₹6-9 LPA",
             "Build beautiful and responsive web interfaces for our SaaS platform used by 50,000+ users worldwide.",
             "• 1+ years experience with React or Vue.js\n• Strong CSS/HTML skills\n• Experience with REST APIs\n• Git proficiency"},
            {"Data Analyst", "FinData Corp", "Mumbai", "FULL_TIME", "₹5-8 LPA",
             "Analyze large datasets to provide business insights. Create dashboards and reports for executive leadership.",
             "• Proficiency in SQL and Python/R\n• Experience with Tableau or Power BI\n• Strong analytical thinking\n• Excellent Excel skills"},
            {"Backend Developer", "CloudBase Inc", "Hyderabad", "FULL_TIME", "₹8-12 LPA",
             "Design and implement microservices for our cloud platform. Work with modern DevOps practices.",
             "• 2+ years in backend development\n• Spring Boot or Node.js experience\n• MySQL/PostgreSQL knowledge\n• Docker basics"},
            {"Marketing Intern", "GrowthBridge", "Delhi", "INTERNSHIP", "₹12,000/month",
             "Assist the marketing team in social media campaigns, content creation, and market research.",
             "• MBA student or recent graduate\n• Social media savvy\n• Good writing skills\n• Analytical mindset"},
            {"Full Stack Developer", "StartupXYZ", "Pune", "FULL_TIME", "Competitive",
             "Build end-to-end features for our e-commerce platform. Own complete features from design to deployment.",
             "• Proficiency in React and Node.js\n• Database design experience\n• Agile/Scrum familiarity\n• Problem-solving mindset"}
        };

        for (String[] jd : jobData) {
            Job job = new Job();
            job.setTitle(jd[0]);
            job.setCompany(jd[1]);
            job.setLocation(jd[2]);
            job.setJobType(JobType.valueOf(jd[3]));
            job.setSalary(jd[4]);
            job.setDescription(jd[5]);
            job.setRequirements(jd[6]);
            job.setRecruiter(recruiter);
            job.setActive(true);
            jobRepository.save(job);
        }

        System.out.println("\n✅ JobPort demo data loaded!");
        System.out.println("   Admin:     admin@jobport.com    / admin123");
        System.out.println("   Recruiter: recruiter@techcorp.com / recruiter123");
        System.out.println("   Student:   student@test.com     / student123\n");
    }
}
