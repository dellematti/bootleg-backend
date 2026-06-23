package com.example.bootleg.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;

    private String role;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<UserConcert> userConcerts = new HashSet<>();

    public Set<UserConcert> getUserConcerts() {
        return userConcerts;
    }

    public void setUserConcerts(Set<UserConcert> userConcerts) {
        this.userConcerts = userConcerts;
    }
}


