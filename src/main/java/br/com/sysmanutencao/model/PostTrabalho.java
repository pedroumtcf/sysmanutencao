package br.com.sysmanutencao.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Entity
public class PostTrabalho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String profissionalNome;
    private String profissionalEmail;
    private String cidadeProfissional;
    private String titulo;

    @Column(length = 2000)
    private String descricao;

    private String categoria;

    @Column(columnDefinition = "LONGTEXT")
    private String fotoBase64;

    private String fotoNome;

    // ✅ Avatar do profissional (sincronizado com o perfil)
    @Column(columnDefinition = "LONGTEXT")
    private String profissionalFoto;

    private LocalDateTime dataPublicacao;

    @Column(length = 5000)
    private String curtidas;

    @JsonManagedReference
    @OneToMany(mappedBy = "postTrabalho", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComentarioPost> comentarios = new ArrayList<>();

    public PostTrabalho() {
        this.dataPublicacao = LocalDateTime.now();
        this.curtidas = "";
    }

    public Long getId() { return id; }

    public String getProfissionalNome() { return profissionalNome; }
    public void setProfissionalNome(String v) { this.profissionalNome = v; }

    public String getProfissionalEmail() { return profissionalEmail; }
    public void setProfissionalEmail(String v) { this.profissionalEmail = v; }

    public String getCidadeProfissional() { return cidadeProfissional; }
    public void setCidadeProfissional(String v) { this.cidadeProfissional = v; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String v) { this.titulo = v; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String v) { this.descricao = v; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String v) { this.categoria = v; }

    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(String v) { this.fotoBase64 = v; }

    public String getFotoNome() { return fotoNome; }
    public void setFotoNome(String v) { this.fotoNome = v; }

    // ✅ Getter e Setter da foto de perfil do profissional
    public String getProfissionalFoto() { return profissionalFoto; }
    public void setProfissionalFoto(String v) { this.profissionalFoto = v; }

    public LocalDateTime getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(LocalDateTime v) { this.dataPublicacao = v; }

    public String getCurtidas() { return curtidas; }
    public void setCurtidas(String v) { this.curtidas = v; }

    public List<ComentarioPost> getComentarios() { return comentarios; }
    public void setComentarios(List<ComentarioPost> v) { this.comentarios = v; }

    public int totalCurtidas() {
        if (curtidas == null || curtidas.isBlank()) return 0;
        return (int) Arrays.stream(curtidas.split(","))
                .filter(e -> !e.isBlank()).count();
    }

    public boolean clienteJaCurtiu(String email) {
        if (curtidas == null || curtidas.isBlank()) return false;
        for (String e : curtidas.split(",")) {
            if (e.trim().equalsIgnoreCase(email)) return true;
        }
        return false;
    }

    public void adicionarCurtida(String email) {
        if (clienteJaCurtiu(email)) return;
        curtidas = (curtidas == null || curtidas.isBlank()) ? email : curtidas + "," + email;
    }

    public void removerCurtida(String email) {
        if (curtidas == null || curtidas.isBlank()) return;
        StringBuilder sb = new StringBuilder();
        for (String e : curtidas.split(",")) {
            if (!e.trim().equalsIgnoreCase(email)) {
                if (sb.length() > 0) sb.append(",");
                sb.append(e.trim());
            }
        }
        curtidas = sb.toString();
    }
}