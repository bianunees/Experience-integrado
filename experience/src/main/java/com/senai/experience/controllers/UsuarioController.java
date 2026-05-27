package com.senai.experience.controllers;

import com.senai.experience.DTO.request.LoginRequest;
import com.senai.experience.DTO.request.UsuarioRequest;
import com.senai.experience.DTO.response.LoginResponse;
import com.senai.experience.DTO.response.UsuarioResponse;
import com.senai.experience.entities.Usuario;
import com.senai.experience.mappers.UsuarioMapper;
import com.senai.experience.security.JwtUtil;
import com.senai.experience.services.UsuarioService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    public UsuarioController(UsuarioService usuarioService, JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping
    public Page<UsuarioResponse> getAllUsuarios(Pageable pageable) {
        return usuarioService.findAll(pageable)
                .map(UsuarioMapper::toResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> getUsuarioById(@PathVariable Long id) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(UsuarioMapper.toResponse(usuario));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> createUsuario(@RequestBody UsuarioRequest dto) {
        Usuario salvo = usuarioService.save(UsuarioMapper.toEntity(dto));
        return ResponseEntity.status(201).body(UsuarioMapper.toResponse(salvo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable Long id) {
        usuarioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> updateUsuario(@PathVariable Long id, @RequestBody UsuarioRequest dto) {
        Usuario u = UsuarioMapper.toEntity(dto);
        u.setId(id);
        Usuario atualizado = usuarioService.update(u);
        if (atualizado == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(UsuarioMapper.toResponse(atualizado));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Usuario usuario = usuarioService.login(loginRequest.getEmail(), loginRequest.getSenha());
        if (usuario == null) {
            return ResponseEntity.status(401).body("Email ou senha inválidos.");
        }
        String role = usuario.getRole() != null ? usuario.getRole().name() : "CLIENTE";
        String token = jwtUtil.generateToken(usuario.getEmail(), role);
        return ResponseEntity.ok(new LoginResponse(token, usuario.getEmail(), usuario.getRole()));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Token não fornecido.");
        }
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(401).body("Token inválido ou expirado.");
        }
        String email = jwtUtil.extractUsername(token);
        Usuario usuario = usuarioService.findByEmail(email);
        if (usuario == null) return ResponseEntity.status(404).body("Usuário não encontrado.");
        return ResponseEntity.ok(UsuarioMapper.toResponse(usuario));
    }

    @PatchMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponse> ativar(@PathVariable Long id) {
        Usuario usuario = usuarioService.ativar(id);
        if (usuario == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(UsuarioMapper.toResponse(usuario));
    }

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponse> desativar(@PathVariable Long id) {
        Usuario usuario = usuarioService.desativar(id);
        if (usuario == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(UsuarioMapper.toResponse(usuario));
    }
}
