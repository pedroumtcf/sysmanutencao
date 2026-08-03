package br.com.sysmanutencao.service;

import br.com.sysmanutencao.model.Chamado;
import br.com.sysmanutencao.model.Mensagem;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.ChamadoRepository;
import br.com.sysmanutencao.repository.MensagemRepository;
import br.com.sysmanutencao.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;
    private final ChamadoRepository  chamadoRepository;
    private final UsuarioRepository  usuarioRepository;

    public MensagemService(MensagemRepository mensagemRepository,
                           ChamadoRepository chamadoRepository,
                           UsuarioRepository usuarioRepository) {
        this.mensagemRepository = mensagemRepository;
        this.chamadoRepository  = chamadoRepository;
        this.usuarioRepository  = usuarioRepository;
    }

    public Mensagem enviar(Mensagem mensagem) {

        // ✅ Validação 1 — deve existir chamado "Em andamento" entre os dois usuários
        List<Chamado> todos = chamadoRepository.findAll();

        boolean chamadoAceito = todos.stream().anyMatch(c ->
            "em andamento".equalsIgnoreCase(c.getStatus()) &&
            (
                (c.getClienteEmail().equalsIgnoreCase(mensagem.getRemetenteEmail()) &&
                 c.getProfissionalEmail() != null &&
                 c.getProfissionalEmail().equalsIgnoreCase(mensagem.getDestinatarioEmail()))
                ||
                (c.getProfissionalEmail() != null &&
                 c.getProfissionalEmail().equalsIgnoreCase(mensagem.getRemetenteEmail()) &&
                 c.getClienteEmail().equalsIgnoreCase(mensagem.getDestinatarioEmail()))
            )
        );

        if (!chamadoAceito) {
            throw new RuntimeException(
                "Não é possível enviar mensagens sem um chamado aceito entre os usuários."
            );
        }

        // ✅ Validação 2 — remetente e destinatário devem ser da mesma cidade
        Usuario remetente    = usuarioRepository.findByEmail(mensagem.getRemetenteEmail());
        Usuario destinatario = usuarioRepository.findByEmail(mensagem.getDestinatarioEmail());

        if (remetente != null && destinatario != null
                && remetente.getCidade() != null && !remetente.getCidade().isBlank()
                && destinatario.getCidade() != null && !destinatario.getCidade().isBlank()) {

            if (!remetente.getCidade().trim().equalsIgnoreCase(destinatario.getCidade().trim())) {
                throw new RuntimeException(
                    "Comunicação permitida apenas entre usuários da mesma cidade."
                );
            }
        }

        mensagem.setDataEnvio(LocalDateTime.now());
        return mensagemRepository.save(mensagem);
    }

    public List<Mensagem> buscarConversa(String email1, String email2) {
        return mensagemRepository
                .findByRemetenteEmailAndDestinatarioEmailOrDestinatarioEmailAndRemetenteEmail(
                        email1, email2, email1, email2
                );
    }

    // ✅ Mensagens recebidas por um usuário (usado pelo sistema de notificações)
    public List<Mensagem> listarRecebidas(String email) {
        return mensagemRepository.findByDestinatarioEmailOrderByDataEnvioAsc(email);
    }
}