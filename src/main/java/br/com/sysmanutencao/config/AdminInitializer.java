package br.com.sysmanutencao.config;

import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Cria a conta de ADMINISTRADOR automaticamente no primeiro start,
 * lendo as credenciais do application.properties.
 */
@Configuration
public class AdminInitializer {

    @Value("${app.admin.email:admin@sysmanutencao.com}")
    private String adminEmail;

    @Value("${app.admin.senha:}")
    private String adminSenha;

    @Value("${app.admin.nome:Administrador do Sistema}")
    private String adminNome;

    @Bean
    public CommandLineRunner adminSeederRunner(UsuarioRepository usuarioRepository,
                                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (usuarioRepository.findByEmail(adminEmail) == null) {
                Usuario admin = new Usuario();
                admin.setNome(adminNome);
                admin.setEmail(adminEmail);
                admin.setSenha(passwordEncoder.encode(adminSenha));
                admin.setTipoUsuario("admin");
                admin.setCidade("—");
                admin.setBloqueado(false);
                usuarioRepository.save(admin);

                System.out.println("====================================================");
                System.out.println(" ADMIN criado: " + adminEmail);
                System.out.println(" TROQUE a senha padrão antes de ir para produção!");
                System.out.println("====================================================");
            }
        };
    }
}