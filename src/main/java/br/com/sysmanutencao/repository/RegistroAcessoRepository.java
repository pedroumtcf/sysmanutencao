package br.com.sysmanutencao.repository;

import br.com.sysmanutencao.model.RegistroAcesso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroAcessoRepository extends JpaRepository<RegistroAcesso, Long> {

    List<RegistroAcesso> findAllByOrderByDataHoraDesc();
}