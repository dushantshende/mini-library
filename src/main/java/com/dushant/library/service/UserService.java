package com.dushant.library.service;

import com.dushant.library.dto.RegisterRequest;
import com.dushant.library.entity.Role;
import com.dushant.library.entity.User;
import com.dushant.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    /** First registered user becomes ADMIN, everyone after is USER. */
    @Transactional
    public Role register(RegisterRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new IllegalStateException("Username already taken");
        }
        Role role = users.count() == 0 ? Role.ADMIN : Role.USER;
        users.save(new User(null, req.username(), encoder.encode(req.password()), role));
        return role;
    }
}
