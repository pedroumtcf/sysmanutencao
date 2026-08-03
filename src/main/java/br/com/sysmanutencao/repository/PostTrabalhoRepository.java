package br.com.sysmanutencao.repository;

import br.com.sysmanutencao.model.PostTrabalho;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostTrabalhoRepository extends JpaRepository<PostTrabalho, Long> {

    List<PostTrabalho> findByProfissionalEmailOrderByDataPublicacaoDesc(String profissionalEmail);

    List<PostTrabalho> findAllByOrderByDataPublicacaoDesc();

    // ✅ Posts de profissionais de uma cidade específica (case-insensitive)
    List<PostTrabalho> findByCidadeProfissionalIgnoreCaseOrderByDataPublicacaoDesc(String cidadeProfissional);
}