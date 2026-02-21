package com.example.EduSphere;

import com.example.EduSphere.domain.enums.UserRole;
import com.example.EduSphere.domain.model.AppUser;
import com.example.EduSphere.repository.AppUserRepository;
import com.example.EduSphere.repository.AuditLogRepository;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityWorkflowIntegrationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private HttpClient httpClient;

    @BeforeEach
    void setup() {
        httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        if (appUserRepository.findByEmailIgnoreCase("admin@edusphere.local").isPresent()) {
            return;
        }

        AppUser admin = new AppUser();
        admin.setName("Admin");
        admin.setEmail("admin@edusphere.local");
        admin.setPhone("+15550000001");
        admin.setRole(UserRole.ADMIN);
        admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
        admin.setUniversityId("UNIV-001");
        appUserRepository.save(admin);
    }

    @Test
    void studentCannotSelfRegisterAsAdmin() throws Exception {
        String payload = """
            {
              "name":"Hacker",
              "email":"hacker@edusphere.local",
              "phone":"+15550000002",
              "password":"Password@123",
              "role":"ADMIN"
            }
            """;

        HttpResponse<String> response = post("/api/v1/auth/register", payload, null);
        assertThat(response.statusCode()).isEqualTo(400);
    }

    @Test
    void adminCanCreateWorkflowRecordsAndAuditIsWritten() throws Exception {
        String loginPayload = """
            {
              "email":"admin@edusphere.local",
              "password":"Admin@123"
            }
            """;

        HttpResponse<String> loginResponse = post("/api/v1/auth/login", loginPayload, null);
        assertThat(loginResponse.statusCode()).isEqualTo(200);
        String token = jsonField(loginResponse.body(), "token");

        String studentPayload = """
            {
              "name":"Student One",
              "contactInfo":"+15551234567",
              "universityId":"UNIV-001"
            }
            """;
        HttpResponse<String> studentResponse = post("/api/v1/workflow/students", studentPayload, token);
        assertThat(studentResponse.statusCode()).isEqualTo(201);
        String studentId = jsonField(studentResponse.body(), "id");

        String coursePayload = """
            {
              "title":"Distributed Systems",
              "departmentId":"CSE",
              "credits":4,
              "duration":"16 weeks",
              "universityId":"UNIV-001"
            }
            """;
        HttpResponse<String> courseResponse = post("/api/v1/workflow/courses", coursePayload, token);
        assertThat(courseResponse.statusCode()).isEqualTo(201);
        String courseId = jsonField(courseResponse.body(), "id");

        String enrollmentPayload = """
            {
              "studentId":"%s",
              "courseId":"%s",
              "semester":"2026-Spring"
            }
            """.formatted(studentId, courseId);
        HttpResponse<String> enrollmentResponse = post("/api/v1/enrollments", enrollmentPayload, token);
        assertThat(enrollmentResponse.statusCode()).isEqualTo(201);

        assertThat(auditLogRepository.findTop100ByUniversityIdOrderByCreatedAtDesc("UNIV-001")).isNotEmpty();
    }

    private HttpResponse<String> post(String path, String payload, String token) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path))
            .timeout(Duration.ofSeconds(10))
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(payload));

        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String jsonField(String body, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(body);
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }
}
