package com.miniproject.userservice.security;

import com.miniproject.userservice.model.Role;
import com.miniproject.userservice.model.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String displayUsername;
    private final String email;
    private final String password;
    private final Role role;

    public UserPrincipal(Long id, String displayUsername, String email, String password, Role role) {
        this.id = id;
        this.displayUsername = displayUsername;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public static UserPrincipal from(User user) {
        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                user.getRole()
        );
    }

    public static UserPrincipal fromClaims(Long userId, String email, Role role) {
        return new UserPrincipal(userId, null, email, "", role);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }
}
