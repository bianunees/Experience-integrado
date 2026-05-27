package com.senai.experience;

import com.senai.experience.entities.PessoaFisica;
import com.senai.experience.entities.role.UserRole;
import com.senai.experience.repositories.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Garante que os usuários de teste existam no banco ao subir o backend.
 * Se já existirem, recria com senha correta.
 *
 * Credenciais:
 *   vendedor@toyota.com / toyota123  (VENDEDOR)
 *   admin@toyota.com    / toyota123  (ADMIN)
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        garantir("vendedor@toyota.com", "Ricardo Mendes", "toyota123", "22255588846", LocalDate.of(1988, 3, 22), UserRole.VENDEDOR);
        garantir("admin@toyota.com",    "Admin Toyota",   "toyota123", "33366699957", LocalDate.of(1980, 1, 10), UserRole.ADMIN);
    }

    private void garantir(String email, String nome, String senha,
                          String cpf, LocalDate dataNasc, UserRole role) {
        // Remove se existir (garante hash correto sempre)
        var existente = usuarioRepository.findByEmail(email);
        if (existente != null) {
            usuarioRepository.delete(existente);
            usuarioRepository.flush();
        }

        PessoaFisica u = new PessoaFisica();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenhaHash(passwordEncoder.encode(senha)); // hash gerado pelo Spring
        u.setCpf(cpf);
        u.setDataNascimento(dataNasc);
        u.setRole(role);
        u.setAtivo(true);

        usuarioRepository.save(u);
        System.out.println("[DataInitializer] Pronto: " + email + " / " + senha + " (" + role + ")");
    }
}
