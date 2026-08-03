package br.com.sysmanutencao.dto;

import br.com.sysmanutencao.model.Usuario;

public class UsuarioResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private String telefone;
    private String endereco;
    private String cidade;
    private String tipoUsuario;
    private String fotoPerfil;
    private Boolean bloqueado;

    public UsuarioResponseDTO() {}

    public UsuarioResponseDTO(Usuario usuario) {
        this.id = usuario.getId();
        this.nome = usuario.getNome();
        this.email = usuario.getEmail();
        this.telefone = usuario.getTelefone();
        this.endereco = usuario.getEndereco();
        this.cidade = usuario.getCidade();
        this.tipoUsuario = usuario.getTipoUsuario();
        this.fotoPerfil = usuario.getFotoPerfil();
        this.bloqueado = usuario.getBloqueado();
        // ✅ senha NÃO é incluída
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getEndereco() { return endereco; }
    public String getCidade() { return cidade; }
    public String getTipoUsuario() { return tipoUsuario; }
    public String getFotoPerfil() { return fotoPerfil; }
    public Boolean getBloqueado() { return bloqueado; }
}