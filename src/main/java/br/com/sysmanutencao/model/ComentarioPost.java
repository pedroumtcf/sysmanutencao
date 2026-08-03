package br.com.sysmanutencao.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ComentarioPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @JsonBackReference: este lado do relacionamento NÃO é serializado,
    // evitando o ciclo infinito PostTrabalho ↔ ComentarioPost.
    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_trabalho_id", nullable = false)
    private PostTrabalho postTrabalho;

    private String autorNome;
    private String autorEmail;

    @Column(length = 1000)
    private String texto;

    private LocalDateTime dataComentario;

    // ✅ NOVO: curtida do profissional (dono do post) no comentário do cliente
    private boolean curtidoPeloProfissional;

    // ✅ NOVO: resposta do profissional ao comentário
    @Column(length = 1000)
    private String respostaProfissional;

    private String respostaProfissionalNome;

    private LocalDateTime dataResposta;

    public ComentarioPost() {
        this.dataComentario = LocalDateTime.now();
        this.curtidoPeloProfissional = false;
    }

    public Long getId() { return id; }

    public PostTrabalho getPostTrabalho() { return postTrabalho; }
    public void setPostTrabalho(PostTrabalho v) { this.postTrabalho = v; }

    public String getAutorNome() { return autorNome; }
    public void setAutorNome(String v) { this.autorNome = v; }

    public String getAutorEmail() { return autorEmail; }
    public void setAutorEmail(String v) { this.autorEmail = v; }

    public String getTexto() { return texto; }
    public void setTexto(String v) { this.texto = v; }

    public LocalDateTime getDataComentario() { return dataComentario; }
    public void setDataComentario(LocalDateTime v) { this.dataComentario = v; }

    // ✅ NOVO: getters/setters da curtida do profissional
    public boolean isCurtidoPeloProfissional() { return curtidoPeloProfissional; }
    public void setCurtidoPeloProfissional(boolean v) { this.curtidoPeloProfissional = v; }

    // ✅ NOVO: getters/setters da resposta do profissional
    public String getRespostaProfissional() { return respostaProfissional; }
    public void setRespostaProfissional(String v) { this.respostaProfissional = v; }

    public String getRespostaProfissionalNome() { return respostaProfissionalNome; }
    public void setRespostaProfissionalNome(String v) { this.respostaProfissionalNome = v; }

    public LocalDateTime getDataResposta() { return dataResposta; }
    public void setDataResposta(LocalDateTime v) { this.dataResposta = v; }
}