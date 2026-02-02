package fit.hutech.spring.Nhom3_NguyenChiThanh.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import fit.hutech.spring.Nhom3_NguyenChiThanh.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Role findByName(String name);
}
