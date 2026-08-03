package br.com.sysmanutencao.repository;

import br.com.sysmanutencao.model.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Usuario findByEmail(String email);

    // ✅ Retorna usuários de uma cidade e tipo específico (para lista de contatos do chat)
    List<Usuario> findByCidadeIgnoreCaseAndTipoUsuarioIgnoreCase(String cidade, String tipoUsuario);
}