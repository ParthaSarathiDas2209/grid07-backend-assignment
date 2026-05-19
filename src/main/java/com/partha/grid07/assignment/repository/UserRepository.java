package com.partha.grid07.assignment.repository;

import com.partha.grid07.assignment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
