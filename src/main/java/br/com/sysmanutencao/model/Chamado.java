package br.com.sysmanutencao.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @Column(length = 1000)
    private String descricao;

    private String categoria;
    private String prioridade;
    private String status;
    private String clienteNome;
    private String clienteEmail;
    private String cidadeCliente;
    private String profissionalNome;
    private String profissionalEmail;
    private LocalDateTime dataAbertura;

    @Column(columnDefinition = "LONGTEXT")
    private String fotoBase64;

    private String fotoNome;

    // ✅ Foto de perfil do cliente (sincronizada com o perfil)
    @Column(columnDefinition = "LONGTEXT")
    private String clienteFoto;

    public Chamado() {
        this.status = "Aberto";
        this.dataAbertura = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getPrioridade() { return prioridade; }
    public void setPrioridade(String prioridade) { this.prioridade = prioridade; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public String getClienteEmail() { return clienteEmail; }
    public void setClienteEmail(String clienteEmail) { this.clienteEmail = clienteEmail; }

    public String getCidadeCliente() { return cidadeCliente; }
    public void setCidadeCliente(String cidadeCliente) { this.cidadeCliente = cidadeCliente; }

    public String getProfissionalNome() { return profissionalNome; }
    public void setProfissionalNome(String profissionalNome) { this.profissionalNome = profissionalNome; }

    public String getProfissionalEmail() { return profissionalEmail; }
    public void setProfissionalEmail(String profissionalEmail) { this.profissionalEmail = profissionalEmail; }

    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(LocalDateTime dataAbertura) { this.dataAbertura = dataAbertura; }

    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(String fotoBase64) { this.fotoBase64 = fotoBase64; }

    public String getFotoNome() { return fotoNome; }
    public void setFotoNome(String fotoNome) { this.fotoNome = fotoNome; }

    // ✅ Getter e Setter da foto de perfil do cliente
    public String getClienteFoto() { return clienteFoto; }
    public void setClienteFoto(String clienteFoto) { this.clienteFoto = clienteFoto; }
}