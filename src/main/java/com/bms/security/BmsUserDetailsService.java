package com.bms.security;

import com.bms.repository.BmsUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BmsUserDetailsService implements UserDetailsService {

    private final BmsUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.bms.model.entity.BmsUser user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new UsernameNotFoundException("Usuario inactivo: " + username);
        }
        return User.builder()
            .username(user.getUsername())
            .password(user.getPasswordHash())   // ← usa passwordHash, no getPassword()
            .roles(user.getRole() != null ? user.getRole().name() : "VIEWER")
            .build();
    }
}
