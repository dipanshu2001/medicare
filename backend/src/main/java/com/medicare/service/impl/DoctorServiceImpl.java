
package com.medicare.service.impl;

import com.medicare.dto.request.CreateDoctorRequest;
import com.medicare.dto.request.UpdateDoctorProfileRequest;
import com.medicare.dto.response.DoctorPageResponse;
import com.medicare.dto.response.DoctorResponse;
import com.medicare.entity.Doctor;
import com.medicare.entity.User;
import com.medicare.enums.Role;
import com.medicare.repository.DoctorRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.DoctorService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorServiceImpl(
            DoctorRepository doctorRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Creates a doctor account and its professional profile.
    @Override
    @Transactional
    public DoctorResponse createDoctor(CreateDoctorRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists");
        }

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.DOCTOR)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .user(savedUser)
                .fullName(request.fullName().trim())
                .specialization(request.specialization().trim())
                .qualification(request.qualification().trim())
                .experienceYears(request.experienceYears())
                .consultationFee(request.consultationFee())
                .bio(request.bio() == null ? null : request.bio().trim())
                .acceptingAppointments(true)
                .build();

        Doctor savedDoctor = doctorRepository.save(doctor);

        return mapToResponse(savedDoctor);
    }

    // Searches doctors using optional filters and database pagination.
    @Override
    @Transactional(readOnly = true)
    public DoctorPageResponse searchDoctors(
            String keyword,
            String specialization,
            BigDecimal minFee,
            BigDecimal maxFee,
            Integer minExperience,
            BigDecimal minRating,
            Boolean available,
            int page,
            int size,
            String sortBy,
            String sortDirection) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (minFee != null && minFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Minimum fee cannot be negative");
        }

        if (maxFee != null && maxFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Maximum fee cannot be negative");
        }

        if (minFee != null && maxFee != null
                && minFee.compareTo(maxFee) > 0) {
            throw new IllegalArgumentException(
                    "Minimum fee cannot exceed maximum fee");
        }

        if (minExperience != null && minExperience < 0) {
            throw new IllegalArgumentException(
                    "Minimum experience cannot be negative");
        }

        if (minRating != null
                && (minRating.compareTo(BigDecimal.ZERO) < 0
                || minRating.compareTo(BigDecimal.valueOf(5)) > 0)) {
            throw new IllegalArgumentException(
                    "Minimum rating must be between 0 and 5");
        }

        String normalizedSortBy = normalizeSortField(sortBy);

        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Sort direction must be ASC or DESC");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, normalizedSortBy)
        );

        Page<Doctor> doctorPage = doctorRepository.searchDoctors(
                normalizeOptionalText(keyword),
                normalizeOptionalText(specialization),
                minFee,
                maxFee,
                minExperience,
                minRating,
                available,
                pageable
        );

        return new DoctorPageResponse(
                doctorPage.getContent()
                        .stream()
                        .map(this::mapToResponse)
                        .toList(),
                doctorPage.getNumber(),
                doctorPage.getSize(),
                doctorPage.getTotalElements(),
                doctorPage.getTotalPages(),
                doctorPage.isLast()
        );
    }

    // Allows sorting only by supported doctor fields.
    private String normalizeSortField(String sortBy) {

        if (sortBy == null || sortBy.isBlank()) {
            return "fullName";
        }

        return switch (sortBy) {
            case "fullName",
                 "consultationFee",
                 "experienceYears",
                 "averageRating" -> sortBy;

            default -> throw new IllegalArgumentException(
                    "Unsupported sort field");
        };
    }

    // Converts blank search inputs into null so optional filters are ignored.
    private String normalizeOptionalText(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    // Returns an active doctor's public profile.
    @Override
    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long doctorId) {

        Doctor doctor = doctorRepository
                .findByIdAndUser_ActiveTrue(doctorId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Doctor not found"));

        return mapToResponse(doctor);
    }

    // Returns the profile belonging to the authenticated doctor.
    @Override
    @Transactional(readOnly = true)
    public DoctorResponse getMyProfile(String email) {

        User user = findUserByEmail(email);

        Doctor doctor = doctorRepository
                .findByUser_IdAndUser_ActiveTrue(user.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Doctor profile not found"));

        return mapToResponse(doctor);
    }

    // Updates only the profile belonging to the authenticated doctor.
    @Override
    @Transactional
    public DoctorResponse updateMyProfile(
            String email,
            UpdateDoctorProfileRequest request) {

        User user = findUserByEmail(email);

        Doctor doctor = doctorRepository
                .findByUser_IdAndUser_ActiveTrue(user.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Doctor profile not found"));

        doctor.setFullName(request.fullName().trim());
        doctor.setSpecialization(request.specialization().trim());
        doctor.setQualification(request.qualification().trim());
        doctor.setExperienceYears(request.experienceYears());
        doctor.setConsultationFee(request.consultationFee());
        doctor.setBio(request.bio() == null ? null : request.bio().trim());
        doctor.setAcceptingAppointments(request.acceptingAppointments());

        return mapToResponse(doctorRepository.save(doctor));
    }

    // Finds an account using its email address.
    private User findUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User account not found"));
    }

    // Converts the Doctor entity into a response without exposing its password.
    private DoctorResponse mapToResponse(Doctor doctor) {

        return new DoctorResponse(
                doctor.getId(),
                doctor.getFullName(),
                doctor.getUser().getEmail(),
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getExperienceYears(),
                doctor.getConsultationFee(),
                doctor.getAverageRating(),
                doctor.getBio(),
                doctor.getAcceptingAppointments()
        );
    }
}
