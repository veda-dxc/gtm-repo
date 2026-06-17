package com.regpub.clientcapture.service;

import com.regpub.clientcapture.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User save(User user);

    List<User> all();

    void deleteById(Long id);

    User findById(Long id);

    User update(User user);

    Optional<User> findByEmail(String email);

    void updatePasswordByEmail(String email, String rawPassword);

    void setProcessorAccess(Long userId, boolean allowed);
}
