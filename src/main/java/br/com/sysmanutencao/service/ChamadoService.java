package br.com.sysmanutencao.service;

import br.com.sysmanutencao.model.Chamado;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.ChamadoRepository;
import br.com.sysmanutencao.repository.UsuarioRepository;
import br.com.sysmanutencao.util.ImagemValidator;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;

    public ChamadoService(ChamadoRepository chamadoRepository,
                          UsuarioRepository usuarioRepository) {
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Chamado abrir(Chamado chamado) {
        chamado.setStatus("Aberto");
        chamado.setDataAbertura(LocalDateTime.now());

        if (chamado.getClienteEmail() != null && !chamado.getClienteEmail().isBlank()) {
            Usuario cliente = usuarioRepository.findByEmail(chamado.getClienteEmail());
            if (cliente != null) {
                if (cliente.getCidade() != null) {
                    chamado.setCidadeCliente(cliente.getCidade().trim());
                }
                // ✅ Sincroniza a foto de perfil do cliente no chamado
                chamado.setClienteFoto(cliente.getFotoPerfil());
            }
        }

        return chamadoRepository.save(chamado);
    }

    public Chamado salvarFoto(Long id, MultipartFile foto) throws Exception {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chamado não encontrado."));

        ImagemValidator.validar(foto);

        String contentType = foto.getContentType() != null ? foto.getContentType() : "image/jpeg";
        String base64  = Base64.getEncoder().encodeToString(foto.getBytes());
        String dataUri = "data:" + contentType + ";base64," + base64;

        chamado.setFotoBase64(dataUri);
        chamado.setFotoNome(foto.getOriginalFilename());

        return chamadoRepository.save(chamado);
    }

    public List<Chamado> listarTodos() {
        return chamadoRepository.findAll();
    }

    public List<Chamado> listarPorCliente(String email) {
        return chamadoRepository.findByClienteEmail(email);
    }

    public List<Chamado> listarPorCidade(String cidade) {
        return chamadoRepository.findByCidadeClienteIgnoreCase(cidade.trim());
    }

    public Chamado atualizarStatus(Long id, Map<String, String> dados) {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chamado não encontrado."));

        chamado.setStatus(dados.get("status"));

        if (dados.get("profissionalNome") != null) {
            chamado.setProfissionalNome(dados.get("profissionalNome"));
        }
        if (dados.get("profissionalEmail") != null) {
            chamado.setProfissionalEmail(dados.get("profissionalEmail"));
        }

        return chamadoRepository.save(chamado);
    }
}