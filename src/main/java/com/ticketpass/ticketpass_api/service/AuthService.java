package com.ticketpass.ticketpass_api.service;

import java.util.Locale;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.enums.Role;
import com.ticketpass.ticketpass_api.entity.User;
import com.ticketpass.ticketpass_api.repository.UserRepository;
import com.ticketpass.ticketpass_api.dto.AuthResponse;
import com.ticketpass.ticketpass_api.dto.LoginRequest;
import com.ticketpass.ticketpass_api.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final RefreshTokenService refreshTokens;

    // Pre-computed hash used to equalise timing when the email does not exist
    private final String dummyHash = new BCryptPasswordEncoder(12)
                                          .encode("not-a-real-password");

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (r.role() != Role.BUYER && r.role() != Role.ORGANIZER)
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Role must be BUYER or ORGANIZER");
        String email = r.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email))
            throw new ApiException(ErrorCode.EMAIL_TAKEN, "Email already registered");
        User u = new User();
        u.setEmail(email); u.setFullName(r.fullName().trim());
        u.setPasswordHash(encoder.encode(r.password())); u.setRole(r.role());
        try { users.saveAndFlush(u); }
        catch (DataIntegrityViolationException e) { // lost a race with a parallel signup
             throw new ApiException(ErrorCode.EMAIL_TAKEN, "Email already registered"); }
        return tokensFor(u);
    }

    @Transactional
    public AuthResponse login(LoginRequest r) {
        String email = r.email().trim().toLowerCase(Locale.ROOT);
        Optional<User> found = users.findByEmail(email);
        String hash = found.map(User::getPasswordHash).orElse(dummyHash);
        boolean ok = encoder.matches(r.password(), hash);          // always runs a BCrypt compare
        if (found.isEmpty() || !ok)
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password");
        return tokensFor(found.get());
    }

    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse refresh(String rawRefresh) {
        var rotated = refreshTokens.rotate(rawRefresh);
        User u = users.findById(rotated.userId())
                      .orElseThrow(() -> new ApiException(ErrorCode.INVALID_REFRESH_TOKEN,
                                                                     "Invalid refresh token"));
        return new AuthResponse(jwt.issue(u.getId(), u.getRole()), rotated.rawToken(),
                 "Bearer", jwt.accessTtlSeconds());
    }

    private AuthResponse tokensFor(User u) {
        return new AuthResponse(jwt.issue(u.getId(), u.getRole()),
                refreshTokens.startFamily(u.getId()),
                "Bearer", jwt.accessTtlSeconds()); }

}
