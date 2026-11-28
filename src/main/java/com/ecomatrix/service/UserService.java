package com.ecomatrix.service;
import com.ecomatrix.entity.Role;
import com.ecomatrix.entity.User;
import com.ecomatrix.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository; this.passwordEncoder = passwordEncoder;
    }

    public User register(String fullName, String email, String rawPassword, String phone, Role role) {
        User user = new User(fullName, email, passwordEncoder.encode(rawPassword), role);
        user.setPhone(phone);
        return userRepository.save(user);
    }
    public boolean emailTaken(String email) { return userRepository.existsByEmail(email); }
    public User findByEmail(String email) { return userRepository.findByEmail(email).orElseThrow(); }
    public List<User> findByRole(Role role) { return userRepository.findByRole(role); }
    public User save(User user) { return userRepository.save(user); }
    public User findById(Long id) { return userRepository.findById(id).orElseThrow(); }
    public void toggleVerified(Long userId) {
        User user = findById(userId);
        user.setVerified(!user.isVerified());
        userRepository.save(user);
    }
}
