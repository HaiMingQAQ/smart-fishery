package com.zhyx.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class JwtUserDetails implements UserDetails {

    private final String userId;
    private final String account;
    private final String role;
    private final String boxId;
    private final Collection<? extends GrantedAuthority> authorities;

    public JwtUserDetails(String userId, String account, String role, String boxId,
                          Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.account = account;
        this.role = role;
        this.boxId = boxId;
        this.authorities = authorities;
    }

    public String getUserId() { return userId; }
    public String getAccount() { return account; }
    public String getRole() { return role; }
    public String getBoxId() { return boxId; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public String getPassword() { return null; }

    @Override
    public String getUsername() { return account; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
