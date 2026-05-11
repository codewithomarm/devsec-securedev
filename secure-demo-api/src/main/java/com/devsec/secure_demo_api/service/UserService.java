package com.devsec.secure_demo_api.service;

import com.devsec.secure_demo_api.dto.response.HomeResponse;
import com.devsec.secure_demo_api.exception.Exceptions;
import com.devsec.secure_demo_api.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository userRepository;

    /**
     * Returns the data the home page needs for a given username.
     * Only the username is exposed in {@link HomeResponse} – not the email,
     * UUID or password hash.
     *
     * @param username extracted from the validated JWT by the controller
     * @return safe home page payload
     * @throws Exceptions.ResourceNotFoundException if the user was deleted after the token
     *         was issued (edge case, but handled explicitly)
     */
    public HomeResponse getHomeData(String username) {
        userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new Exceptions.ResourceNotFoundException("User account not found"));
        return new HomeResponse(username);
    }
}

