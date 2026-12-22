package uz.teznasiya.user.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uz.teznasiya.user.dto.CreateUserRequest;
import uz.teznasiya.user.dto.UserResponse;
import uz.teznasiya.user.model.User;
import uz.teznasiya.user.repository.UserRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest createUserRequest) {
        if ( userRepository.existsByPhone(createUserRequest.phone()) ) {
            throw new IllegalStateException("Phone number is already registered!");
        }

        if ( userRepository.existsByPinfl(createUserRequest.pinfl()) ) {
            throw new IllegalStateException("Pinfl is already registered!");
        }

        User user = new User();
        user.setFullname(createUserRequest.fullName());
        user.setPhone(createUserRequest.phone());
        user.setPinfl(createUserRequest.pinfl());
        user.setMonthlyIncome(createUserRequest.monthlyIncome());
        user.setRole(createUserRequest.role());
        user.setPasswordHash(passwordEncoder.encode(createUserRequest.password()));



        return UserResponse.from(userRepository.save(user));
    }


    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("No user with id: " + id));

        return UserResponse.from(user);
    }


    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }


}
