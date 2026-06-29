package com.dzw.ai.photo.security;

import com.dzw.ai.photo.pojo.User;
import com.dzw.ai.photo.pojo.admin;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

public class LoginUser implements UserDetails, Serializable {
    private final Integer id;
    private final String displayName;
    private final String email;
    private final String role;

    private LoginUser(Integer id, String displayName, String email, String role) {
        this.id = id;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
    }

    public static LoginUser fromAdmin(admin admin) {
        return new LoginUser(admin.getId(), admin.getUsername(), admin.getEmail(), "ADMIN");
    }

    public static LoginUser fromUser(User user) {
        return new LoginUser(user.getId(), user.getUsername(), user.getEmail(), "USER");
    }

    public Integer getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return String.valueOf(id);
    }
}
