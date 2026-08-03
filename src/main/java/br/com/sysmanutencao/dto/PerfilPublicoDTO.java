package br.com.sysmanutencao.dto;

import br.com.sysmanutencao.model.Chamado;
import br.com.sysmanutencao.model.PostTrabalho;
import br.com.sysmanutencao.model.Usuario;
import java.util.ArrayList;
import java.util.List;

/**
 * Perfil PÚBLICO de um usuário (visto por OUTRO usuário).
 *  - NUNCA expõe senha, telefone, endereço ou flag de bloqueio.
 *  - Se for "profissional", vêm os POSTS de trabalho publicados.
 *  - Se for "cliente", vêm os CHAMADOS abertos por ele.
 */
public class PerfilPublicoDTO {

    private Long id;
    private String nome;
    private String email;
    private String cidade;
    private String tipoUsuario;
    private String fotoPerfil;

    private int totalPublicacoes;

    private List<PostTrabalho> posts = new ArrayList<>();
    private List<Chamado> chamados = new ArrayList<>();

    public PerfilPublicoDTO() {}

    public PerfilPublicoDTO(Usuario usuario,
                            List<PostTrabalho> posts,
                            List<Chamado> chamados) {
        this.id          = usuario.getId();
        this.nome        = usuario.getNome();
        this.email       = usuario.getEmail();
        this.cidade      = usuario.getCidade();
        this.tipoUsuario = usuario.getTipoUsuario();
        this.fotoPerfil  = usuario.getFotoPerfil();

        this.posts    = (posts    != null) ? posts    : new ArrayList<>();
        this.chamados = (chamados != null) ? chamados : new ArrayList<>();

        this.totalPublicacoes = this.posts.size() + this.chamados.size();
    }

    public Long getId()                   { return id; }
    public String getNome()               { return nome; }
    public String getEmail()              { return email; }
    public String getCidade()             { return cidade; }
    public String getTipoUsuario()        { return tipoUsuario; }
    public String getFotoPerfil()         { return fotoPerfil; }
    public int getTotalPublicacoes()      { return totalPublicacoes; }
    public List<PostTrabalho> getPosts()  { return posts; }
    public List<Chamado> getChamados()    { return chamados; }
}