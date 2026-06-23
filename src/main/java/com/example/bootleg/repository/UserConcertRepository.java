package com.example.bootleg.repository;

import com.example.bootleg.model.AppUser;
import com.example.bootleg.model.Concert;
import com.example.bootleg.model.UserConcert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserConcertRepository extends JpaRepository<UserConcert, Long> {

    Optional<UserConcert> findByUserAndConcert(AppUser user, Concert concert);

    List<UserConcert> findByUser(AppUser user);
}
