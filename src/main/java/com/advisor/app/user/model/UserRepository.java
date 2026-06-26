package com.advisor.app.user.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    void deleteByUserName(String userName);

    Optional<User> findByUserName(String userName);
}
