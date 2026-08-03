package br.com.sysmanutencao.service;

import br.com.sysmanutencao.model.Anuncio;
import br.com.sysmanutencao.repository.AnuncioRepository;
import br.com.sysmanutencao.util.ImagemValidator;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AnuncioService {

    private final AnuncioRepository repository;

    public AnuncioService(AnuncioRepository repository) {
        this.repository = repository;
    }

    public Anuncio criar(String titulo, String linkDestino, String posicao,
                         String publicoAlvo, MultipartFile imagem) throws Exception {

        if (posicao == null || (!posicao.equalsIgnoreCase("esquerda") && !posicao.equalsIgnoreCase("direita"))) {
            throw new RuntimeException("Posição inválida. Use 'esquerda' ou 'direita'.");
        }
        if (publicoAlvo == null ||
            (!publicoAlvo.equalsIgnoreCase("cliente")
             && !publicoAlvo.equalsIgnoreCase("profissional")
             && !publicoAlvo.equalsIgnoreCase("ambos"))) {
            throw new RuntimeException("Público-alvo inválido. Use 'cliente', 'profissional' ou 'ambos'.");
        }

        ImagemValidator.validar(imagem);

        String contentType = imagem.getContentType() != null ? imagem.getContentType() : "image/jpeg";
        String base64  = Base64.getEncoder().encodeToString(imagem.getBytes());
        String dataUri = "data:" + contentType + ";base64," + base64;

        Anuncio anuncio = new Anuncio();
        anuncio.setTitulo(titulo != null ? titulo.trim() : "Anúncio");
        anuncio.setLinkDestino(linkDestino != null ? linkDestino.trim() : null);
        anuncio.setPosicao(posicao.toLowerCase());
        anuncio.setPublicoAlvo(publicoAlvo.toLowerCase());
        anuncio.setImagemBase64(dataUri);
        anuncio.setAtivo(true);

        return repository.save(anuncio);
    }

    public List<Anuncio> listarTodos() {
        return repository.findAllByOrderByDataCriacaoDesc();
    }

    public List<Anuncio> listarAtivos(String posicao, String publico) {
        String pos = posicao != null ? posicao.toLowerCase() : "";
        String pub = publico != null ? publico.toLowerCase() : "";

        return repository.findByAtivoTrueAndPosicaoIgnoreCase(pos).stream()
                .filter(a -> a.getPublicoAlvo() != null && (
                        a.getPublicoAlvo().equalsIgnoreCase("ambos")
                     || a.getPublicoAlvo().equalsIgnoreCase(pub)))
                .collect(Collectors.toList());
    }

    public Anuncio alternarAtivo(Long id) {
        Anuncio a = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Anúncio não encontrado."));
        a.setAtivo(!a.isAtivo());
        return repository.save(a);
    }

    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Anúncio não encontrado.");
        }
        repository.deleteById(id);
    }
}