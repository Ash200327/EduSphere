package com.example.EduSphere.api.v1;

import com.example.EduSphere.service.ReportingService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/kpis")
    public ResponseEntity<Map<String, Object>> kpis(@RequestParam(required = false) String universityId) {
        return ResponseEntity.ok(reportingService.kpis(universityId));
    }
}
