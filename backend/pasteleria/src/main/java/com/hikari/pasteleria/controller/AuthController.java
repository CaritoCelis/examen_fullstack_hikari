package com.hikari.pasteleria.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.hikari.pasteleria.dto.AuthRequest;
import com.hikari.pasteleria.dto.RegisterRequest;
import com.hikari.pasteleria.models.Role;
import com.hikari.pasteleria.models.Usuario;
import com.hikari.pasteleria.repository.RoleRepository;
import com.hikari.pasteleria.repository.UsuarioRepository;
import com.hikari.pasteleria.security.JwtUtil;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private final UsuarioRepository usuarioRepo;
    private final RoleRepository roleRepo;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UsuarioRepository usuarioRepo,
            RoleRepository roleRepo,
            JwtUtil jwtUtil,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepo = usuarioRepo;
        this.roleRepo = roleRepo;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTER
    @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody AuthRequest req) {

    // 🔹 Primero buscar por email
    Optional<Usuario> uOpt = usuarioRepo.findByEmail(req.email());

    // 🔹 Si no se encuentra, buscar por username
    if (uOpt.isEmpty()) {
        uOpt = usuarioRepo.findByUsername(req.email()); // aquí email puede ser username
    }

    if (uOpt.isEmpty()) {
        return ResponseEntity.status(404).body(Map.of("error", "user not found"));
    }

    Usuario u = uOpt.get();

    if (!passwordEncoder.matches(req.password(), u.getPassword())) {
        return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
    }

    // 🔹 Generar token con username
    String token = jwtUtil.generateToken(u.getUsername(), u.getRoles());

    // 🔹 Respuesta con datos del usuario
    Map<String, Object> response = new HashMap<>();
    response.put("token", token);
    response.put("username", u.getUsername());
    response.put("email", u.getEmail());
    response.put("nombre", u.getNombre());
    response.put("apellido", u.getApellido());
    response.put("fechaNacimiento",
            u.getFechaNacimiento() != null ? u.getFechaNacimiento().toString() : null);
    response.put("roles", u.getRoles().stream().map(Role::getName).toList());

    return ResponseEntity.ok(response);
}}