package fit.hutech.spring.Nhom3_NguyenChiThanh.services;

import java.security.SecureRandom;
import java.util.Locale;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Role;
import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.User;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.RoleRepository;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.UserRepository;


@Service
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setProvider("LOCAL");
        userRepository.save(user);
    }

    public boolean existsByUsername(String username) {
        return username != null && userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return email != null && userRepository.existsByEmail(email);
    }

    public boolean existsByPhone(String phone) {
        return phone != null && !phone.isBlank() && userRepository.existsByPhone(phone);
    }

    public void setDefaultRole(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            Role role = roleRepository.findByName("USER");
            if (role == null) {
                role = new Role();
                role.setName("USER");
                roleRepository.save(role);
            }
            user.getRoles().add(role);
            userRepository.save(user);
        });
    }

    public void ensureDefaultRoleByEmail(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                return;
            }
            Role role = roleRepository.findByName("USER");
            if (role == null) {
                role = new Role();
                role.setName("USER");
                roleRepository.save(role);
            }
            user.getRoles().add(role);
            userRepository.save(user);
        });
    }

    public User processOAuthPostLogin(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setProvider("GOOGLE");
            user.setUsername(generateUniqueUsername(email));
            user.setPassword(passwordEncoder.encode(randomPassword()));
            userRepository.save(user);
            setDefaultRole(user.getUsername());
            return user;
        }

        user.setProvider("GOOGLE");
        userRepository.save(user);
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            ensureDefaultRoleByEmail(email);
        }
        return user;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        GrantedAuthority[] authorities = user.getRoles().stream()
                .map(Role::getName)
                .map(SimpleGrantedAuthority::new)
                .toArray(GrantedAuthority[]::new);

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .build();
    }

    private String generateUniqueUsername(String email) {
        String base = (email == null ? "user" : email.split("@", 2)[0])
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9._-]", "");
        if (base.isBlank()) {
            base = "user";
        }

        String candidate = base;
        int attempt = 0;
        while (userRepository.existsByUsername(candidate)) {
            attempt++;
            candidate = base + attempt;
        }
        return candidate;
    }

    private String randomPassword() {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
