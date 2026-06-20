package com.vaultdrop.vaultdrop.repo;

import com.vaultdrop.vaultdrop.model.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users,Long> {
    Optional<Users> findByEmail(String email);
    Optional<Users> findByUsername(String username);

    Boolean existsByEmail(String email);
    Boolean existsByUsername(String username);



}
