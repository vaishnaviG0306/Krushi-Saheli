
package com.krushisaheli.identity.service;

import com.krushisaheli.common.security.JwtService;
import com.krushisaheli.farmer.entity.FarmerProfile;
import com.krushisaheli.farmer.repository.FarmerProfileRepository;
import com.krushisaheli.identity.dto.LoginRequest;
import com.krushisaheli.identity.dto.LoginResponse;
import com.krushisaheli.identity.dto.RegisterRequest;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.common.exception.ResourceAlreadyExistsException;
import com.krushisaheli.worker.entity.WorkerProfile;
import com.krushisaheli.worker.repository.WorkerProfileRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.Locale;
import java.util.HashSet;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            FarmerProfileRepository farmerProfileRepository,
            WorkerProfileRepository workerProfileRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.farmerProfileRepository = farmerProfileRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Register a new farmer or worker
    @Transactional
    public Long register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException(
                    "Email is already registered"
            );
        }

        Role role = request.getRole();

        if (role != Role.FARMER && role != Role.WORKER) {
            throw new IllegalArgumentException(
                    "Only FARMER and WORKER registration is allowed"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRoles(new HashSet<>(Set.of(role)));

        User savedUser = userRepository.save(user);

        if (role == Role.FARMER) {

            FarmerProfile profile = new FarmerProfile();
            profile.setUser(savedUser);

            farmerProfileRepository.save(profile);

        } else {

            WorkerProfile profile = new WorkerProfile();
            profile.setUser(savedUser);

            workerProfileRepository.save(profile);
        }

        return savedUser.getId();
    }

    // Authenticate an existing user and generate JWT
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        if (!user.isEnabled()) {
            throw new IllegalArgumentException("Account is disabled");
        }

        String accessToken = jwtService.generateAccessToken(user);

        return new LoginResponse(
                accessToken,
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRoles()
        );
    }
}
