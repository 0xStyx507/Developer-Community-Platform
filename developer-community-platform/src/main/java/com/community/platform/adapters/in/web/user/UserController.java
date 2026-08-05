package com.community.platform.adapters.in.web.user;

import com.community.platform.application.dto.auth.UserResponse;
import com.community.platform.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
/** HTTP adapter for the authenticated user's profile. */
public class UserController {

    @GetMapping("/me")
    /** Returns only the public profile projection for the current principal. */
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserResponse.from(user);
    }
}
