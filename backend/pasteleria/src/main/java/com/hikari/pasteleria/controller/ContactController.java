package com.hikari.pasteleria.controller;

import com.hikari.pasteleria.models.ContactMessage;
import com.hikari.pasteleria.models.Usuario;
import com.hikari.pasteleria.repository.ContactMessageRepository;
import com.hikari.pasteleria.repository.UsuarioRepository;
import com.hikari.pasteleria.service.EmailService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/contacto")
@CrossOrigin(origins = "http://localhost:3000")
public class ContactController {

    private final ContactMessageRepository contactRepository;
    private final EmailService emailService;
    private final UsuarioRepository usuarioRepository;

    public ContactController(
            ContactMessageRepository contactRepository,
            EmailService emailService,
            UsuarioRepository usuarioRepository) {

        this.contactRepository = contactRepository;
        this.emailService = emailService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public ResponseEntity<?> enviarMensaje(@RequestBody ContactMessage mensaje) {

        // 🔍 Validar email registrado
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(mensaje.getEmail());

        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "El correo no está registrado. Por favor, regístrate primero."
            ));
        }

        try {
            // 💾 Guardar mensaje
            contactRepository.save(mensaje);

            // 📧 Enviar correo
            emailService.enviarCorreoContacto(
                    mensaje.getEmail(),
                    mensaje.getNombre()
            );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Mensaje enviado correctamente. Revisa tu correo."
            ));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "Error al enviar el mensaje"
            ));
        }
    }
}
