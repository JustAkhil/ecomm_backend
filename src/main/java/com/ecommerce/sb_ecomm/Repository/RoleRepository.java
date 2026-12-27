package com.ecommerce.sb_ecomm.Repository;

import com.ecommerce.sb_ecomm.Models.AppRole;
import com.ecommerce.sb_ecomm.Models.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role,Integer> {
    Optional<Role> findByRoleName(AppRole appRole);
}
