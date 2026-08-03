package br.com.sysmanutencao.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Registra cada acesso (login) ao sistema: quem, de onde, com qual
 * dispositivo e quando. Usado pelo painel de controle do administrador.
 */
@Entity
@Table(name = "registro_acesso")
public class RegistroAcesso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Quem acessou (snapshot) ──
    private Long usuarioId;
    private String usuarioNome;
    private String usuarioEmail;
    private String tipoUsuario;
    private String telefone;
    private String endereco;
    private String cidade;

    // ── De onde acessou ──
    private String ip;
    private String regiao;
    private String pais;

    // ── Dispositivo ──
    @Column(length = 600)
    private String userAgent;

    // ── Quando ──
    private LocalDateTime dataHora;

    public RegistroAcesso() {
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getUsuarioNome() { return usuarioNome; }
    public void setUsuarioNome(String usuarioNome) { this.usuarioNome = usuarioNome; }

    public String getUsuarioEmail() { return usuarioEmail; }
    public void setUsuarioEmail(String usuarioEmail) { this.usuarioEmail = usuarioEmail; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public String getRegiao() { return regiao; }
    public void setRegiao(String regiao) { this.regiao = regiao; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}