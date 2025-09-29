package com.vilt.tapti.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_auth")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAuth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long authId;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    private String role;  // FARMER / CONSUMER / ADMIN

    private String status = "ACTIVE";
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
