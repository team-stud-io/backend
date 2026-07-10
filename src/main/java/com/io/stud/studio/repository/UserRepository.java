package com.io.stud.studio.repository;

import com.io.stud.studio.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
