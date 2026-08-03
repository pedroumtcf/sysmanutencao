package br.com.sysmanutencao.repository;

import br.com.sysmanutencao.model.Chamado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findByClienteEmail(String clienteEmail);

    List<Chamado> findByStatus(String status);

    // ✅ Chamados de clientes de uma cidade específica (case-insensitive)
    List<Chamado> findByCidadeClienteIgnoreCase(String cidadeCliente);
    
    // ✅ NOVO: chamados de um cliente, do mais recente para o mais antigo (perfil público)
    List<Chamado> findByClienteEmailIgnoreCaseOrderByDataAberturaDesc(String clienteEmail);
}