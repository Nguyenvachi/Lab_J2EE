package fit.hutech.spring.Nhom3_NguyenChiThanh.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Book;
import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Category;
import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Role;
import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.User;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.BookRepository;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.CategoryRepository;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.RoleRepository;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            Role userRole = roleRepository.findByName("USER");
            if (userRole == null) {
                userRole = new Role();
                userRole.setName("USER");
                roleRepository.save(userRole);
            }

            Role adminRole = roleRepository.findByName("ADMIN");
            if (adminRole == null) {
                adminRole = new Role();
                adminRole.setName("ADMIN");
                roleRepository.save(adminRole);
            }

            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@local.test");
                admin.setPhone("0123456789");
                admin.setProvider("LOCAL");
                admin.getRoles().add(adminRole);
                admin.getRoles().add(userRole);
                userRepository.save(admin);
            }
        };
    }

    @Bean
    CommandLineRunner seedBooks(BookRepository bookRepository, CategoryRepository categoryRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                Category it = new Category(null, "Công nghệ thông tin", null);
                Category eco = new Category(null, "Kinh tế", null);
                Category lit = new Category(null, "Văn học", null);
                categoryRepository.saveAll(List.of(it, eco, lit));
            }

            if (bookRepository.count() > 0) {
                return;
            }

            Category it = categoryRepository.findAll().stream()
                    .filter(c -> "Công nghệ thông tin".equals(c.getName()))
                    .findFirst()
                    .orElse(null);

            Category lit = categoryRepository.findAll().stream()
                    .filter(c -> "Văn học".equals(c.getName()))
                    .findFirst()
                    .orElse(null);

            Book b1 = new Book();
            b1.setTitle("Lập trình Java");
            b1.setAuthor("Nguyễn Văn A");
            b1.setPrice(99.99);
            b1.setCategory(it);

            Book b2 = new Book();
            b2.setTitle("Spring Boot Cơ bản");
            b2.setAuthor("Lê Văn B");
            b2.setPrice(150.00);
            b2.setCategory(it);

            Book b3 = new Book();
            b3.setTitle("Kỹ năng mềm");
            b3.setAuthor("Trần Thị C");
            b3.setPrice(50.50);
            b3.setCategory(lit);

            bookRepository.saveAll(List.of(b1, b2, b3));
        };
    }
}
