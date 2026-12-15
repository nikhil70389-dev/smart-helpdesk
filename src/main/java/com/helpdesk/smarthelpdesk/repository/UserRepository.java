package com.helpdesk.smarthelpdesk.repository;

import com.helpdesk.smarthelpdesk.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    public Optional<User> findUserByEmail(String email);
}
