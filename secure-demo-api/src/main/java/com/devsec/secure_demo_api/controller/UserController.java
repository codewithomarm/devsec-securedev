package com.devsec.secure_demo_api.controller;

import com.devsec.secure_demo_api.dto.response.HomeResponse;
import com.devsec.secure_demo_api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * GET /api/user/me
     *
     * Returns the authenticated user's display name.
     * Requires a valid {@code Authorization: Bearer <token>} header.
     */
    @GetMapping("/me")
    public ResponseEntity<HomeResponse> getMe(
            @AuthenticationPrincipal UserDetails userDetails) {

        HomeResponse response = userService.getHomeData(userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/user/logout
     *
     * Stateless logout: the server acknowledges the request but the client is
     * responsible for discarding the JWT.  No session to invalidate.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // Nothing to do server-side for a stateless JWT API.
        // The Angular app removes the token from memory on this response.
        return ResponseEntity.noContent().build();
    }
}
