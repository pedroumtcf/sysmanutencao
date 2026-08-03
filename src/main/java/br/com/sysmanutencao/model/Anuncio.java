package br.com.sysmanutencao.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Anúncio (banner) exibido nas laterais dos dashboards.
 *  posicao     → "esquerda" ou "direita"
 *  publicoAlvo → "cliente", "profissional" ou "ambos"
 */
@Entity
@Table(name = "anuncio")
public class Anuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @Column(columnDefinition = "LONGTEXT")
    private String imagemBase64;

    private String linkDestino;

    private String posicao;       // esquerda | direita
    private String publicoAlvo;   // cliente | profissional | ambos

    private boolean ativo;

    private LocalDateTime dataCriacao;

    public Anuncio() {
        this.ativo = true;
        this.dataCriacao = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getImagemBase64() { return imagemBase64; }
    public void setImagemBase64(String imagemBase64) { this.imagemBase64 = imagemBase64; }

    public String getLinkDestino() { return linkDestino; }
    public void setLinkDestino(String linkDestino) { this.linkDestino = linkDestino; }

    public String getPosicao() { return posicao; }
    public void setPosicao(String posicao) { this.posicao = posicao; }

    public String getPublicoAlvo() { return publicoAlvo; }
    public void setPublicoAlvo(String publicoAlvo) { this.publicoAlvo = publicoAlvo; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
}