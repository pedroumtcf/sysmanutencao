package br.com.sysmanutencao.repository;

import br.com.sysmanutencao.model.Mensagem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

    List<Mensagem> findByRemetenteEmailAndDestinatarioEmailOrDestinatarioEmailAndRemetenteEmail(
            String remetenteEmail,
            String destinatarioEmail,
            String destinatarioEmail2,
            String remetenteEmail2
    );

    // ✅ Todas as mensagens recebidas por um usuário (para o sistema de notificações)
    List<Mensagem> findByDestinatarioEmailOrderByDataEnvioAsc(String destinatarioEmail);
}