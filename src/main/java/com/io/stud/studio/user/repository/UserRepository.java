package com.io.stud.studio.user.repository;

import com.io.stud.studio.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
