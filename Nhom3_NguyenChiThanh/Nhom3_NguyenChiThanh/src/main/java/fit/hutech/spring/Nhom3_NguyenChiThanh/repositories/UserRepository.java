package fit.hutech.spring.Nhom3_NguyenChiThanh.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);
}
