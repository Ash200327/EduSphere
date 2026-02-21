package com.example.EduSphere.api.v1.admin;

import com.example.EduSphere.service.UserManagementService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserManagementController {

    private final UserManagementService userManagementService;

    public UserManagementController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @PostMapping
    public ResponseEntity<UserSummary> create(
        @Valid @RequestBody AdminCreateUserRequest request,
        Authentication authentication
    ) {
        UserSummary user = userManagementService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @GetMapping
    public ResponseEntity<Page<UserSummary>> list(
        Pageable pageable,
        @RequestParam(required = false) String universityId
    ) {
        return ResponseEntity.ok(userManagementService.list(pageable, universityId));
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<UserSummary> update(
        @PathVariable UUID userId,
        @Valid @RequestBody AdminUpdateUserRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(userManagementService.update(userId, request, authentication.getName()));
    }
}
