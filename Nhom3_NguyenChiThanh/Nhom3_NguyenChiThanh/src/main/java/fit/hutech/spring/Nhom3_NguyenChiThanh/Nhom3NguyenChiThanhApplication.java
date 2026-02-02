package fit.hutech.spring.Nhom3_NguyenChiThanh;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Role;
import fit.hutech.spring.Nhom3_NguyenChiThanh.repositories.RoleRepository;

@SpringBootApplication
public class Nhom3NguyenChiThanhApplication {

    public static void main(String[] args) {
        SpringApplication.run(Nhom3NguyenChiThanhApplication.class, args);
    }

    @Bean
    CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            if (roleRepository.findByName("ADMIN") == null) {
                Role admin = new Role();
                admin.setName("ADMIN");
                roleRepository.save(admin);
            }
            if (roleRepository.findByName("USER") == null) {
                Role user = new Role();
                user.setName("USER");
                roleRepository.save(user);
            }
        };
    }

}
