package com.regpub.clientcapture.service;

public interface PasswordResetService {

    void sendResetLinkIfUserExists(String email, String appBaseUrl);

    boolean isValidToken(String email, String token);

    void resetPassword(String email, String token, String newPassword);
}

