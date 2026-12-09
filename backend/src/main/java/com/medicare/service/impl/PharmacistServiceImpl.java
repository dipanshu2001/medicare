
package com.medicare.service.impl;

import com.medicare.dto.request.CreatePharmacistRequest;
import com.medicare.dto.response.PharmacistResponse;
import com.medicare.entity.User;
import com.medicare.enums.Role;
import com.medicare.repository.UserRepository;
import com.medicare.service.PharmacistService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class PharmacistServiceImpl implements PharmacistService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PharmacistServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Creates a pharmacist account with an encrypted password.
    @Override
    @Transactional
    public PharmacistResponse createPharmacist(
            CreatePharmacistRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists");
        }

        User pharmacist = User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.PHARMACIST)
                .active(true)
                .build();

        User savedPharmacist = userRepository.save(pharmacist);

        return mapToResponse(savedPharmacist);
    }

    // Converts the User entity into a safe pharmacist response.
    private PharmacistResponse mapToResponse(User pharmacist) {

        return new PharmacistResponse(
                pharmacist.getId(),
                pharmacist.getEmail(),
                pharmacist.getRole(),
                pharmacist.getActive()
        );
    }
}
