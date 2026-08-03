package br.com.sysmanutencao.repository;

import br.com.sysmanutencao.model.ComentarioPost;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComentarioPostRepository extends JpaRepository<ComentarioPost, Long> {

    List<ComentarioPost> findByPostTrabalhoIdOrderByDataComentarioAsc(Long postId);

    // ✅ NOVO: comentários de um cliente que JÁ receberam resposta do profissional
    // (usado pela notificação "o profissional respondeu seu comentário")
    List<ComentarioPost> findByAutorEmailIgnoreCaseAndRespostaProfissionalIsNotNullOrderByDataRespostaDesc(String autorEmail);
}