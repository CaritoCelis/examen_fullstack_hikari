package com.hikari.pasteleria.security;

import com.hikari.pasteleria.models.Usuario;
import com.hikari.pasteleria.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

private final UsuarioRepository usuarioRepository;

public UserDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
}

@Override
public UserDetails loadUserByUsername(String username)
        throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado: " + username)
                );

        return new User(
                usuario.getUsername(),          // username
                usuario.getPassword(),          // password encriptada (BCrypt)
                usuario.isEnabled(),             // enabled
                true,                            // accountNonExpired
                true,                            // credentialsNonExpired
                true,                            // accountNonLocked
                usuario.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .toList()
        );
}
}
