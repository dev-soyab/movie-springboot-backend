package com.project.movie.service;

public interface EmailService {

    void sendPasswordResetEmail(
            String email,
            String username,
            String resetToken
    );
}
