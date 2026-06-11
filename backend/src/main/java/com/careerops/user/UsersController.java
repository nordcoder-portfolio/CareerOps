package com.careerops.user;

import com.careerops.auth.UserResponse;
import com.careerops.common.error.NotFoundException;
import com.careerops.common.security.CurrentUserProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UsersController {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public UsersController(UserRepository userRepository, CurrentUserProvider currentUserProvider) {
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/me")
    public UserResponse me() {
        var currentUser = currentUserProvider.requireCurrentUser();
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new NotFoundException("User was not found"));
        return UserResponse.from(user);
    }
}
