package com.project.movie.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name="PASSWORD_RESETS_TOKENS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PasswordResetToken {

    public PasswordResetToken(String tokenHash, User user, LocalDateTime expiryTime) {
        this.tokenHash = tokenHash;
        this.user = user;
        this.expiryTime = expiryTime;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "expiry_time", nullable = false)
    private LocalDateTime expiryTime;

    @Column(name = "used", nullable = false)
    private boolean used = false;
}
