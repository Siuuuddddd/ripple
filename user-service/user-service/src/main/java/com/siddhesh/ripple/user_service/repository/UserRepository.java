package com.siddhesh.ripple.user_service.repository;

import com.siddhesh.ripple.user_service.dto.SignUpDto;
import com.siddhesh.ripple.user_service.dto.UserDto;
import com.siddhesh.ripple.user_service.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);
}
