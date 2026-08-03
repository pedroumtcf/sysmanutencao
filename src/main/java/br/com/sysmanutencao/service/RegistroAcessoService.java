package br.com.sysmanutencao.service;

import br.com.sysmanutencao.model.RegistroAcesso;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.RegistroAcessoRepository;
import br.com.sysmanutencao.util.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RegistroAcessoService {

    private final RegistroAcessoRepository repository;
    private final GeoIpService geoIpService;

    public RegistroAcessoService(RegistroAcessoRepository repository,
                                 GeoIpService geoIpService) {
        this.repository   = repository;
        this.geoIpService = geoIpService;
    }

    /** Nunca lança exceção, para não interromper o login. */
    public void registrar(Usuario usuario, HttpServletRequest request) {
        try {
            RegistroAcesso reg = new RegistroAcesso();

            reg.setUsuarioId(usuario.getId());
            reg.setUsuarioNome(usuario.getNome());
            reg.setUsuarioEmail(usuario.getEmail());
            reg.setTipoUsuario(usuario.getTipoUsuario());
            reg.setTelefone(usuario.getTelefone());
            reg.setEndereco(usuario.getEndereco());
            reg.setCidade(usuario.getCidade());

            String ip = IpUtil.obterIp(request);
            reg.setIp(ip);

            String[] geo = geoIpService.resolver(ip);
            String regiao = geo[0];
            String pais   = geo[1];

            if (regiao == null || regiao.isBlank()) {
                regiao = (usuario.getCidade() != null && !usuario.getCidade().isBlank())
                        ? usuario.getCidade()
                        : "Não informada";
            }
            reg.setRegiao(regiao);
            reg.setPais(pais);

            String ua = request != null ? request.getHeader("User-Agent") : null;
            reg.setUserAgent(ua);

            repository.save(reg);

        } catch (Exception e) {
            System.err.println("Falha ao registrar acesso: " + e.getMessage());
        }
    }

    public List<RegistroAcesso> listarTodos() {
        return repository.findAllByOrderByDataHoraDesc();
    }
}