package br.com.sysmanutencao.service;

import br.com.sysmanutencao.util.IpUtil;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Resolve a região/país a partir de um IP.
 * Desligado por padrão (app.geoip.enabled=false): usa a cidade do perfil.
 * Ligado: consulta o serviço gratuito ip-api.com (com timeout, nunca trava o login).
 */
@Service
public class GeoIpService {

    @Value("${app.geoip.enabled:false}")
    private boolean habilitado;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public String[] resolver(String ip) {
        if (!habilitado) return new String[]{null, null};
        if (ip == null || IpUtil.isLocal(ip)) return new String[]{"Local", "—"};

        try {
            String url = "http://ip-api.com/json/" + ip
                    + "?fields=status,country,regionName,city";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            if (body == null || !body.contains("\"status\":\"success\"")) {
                return new String[]{null, null};
            }

            String regionName = extrair(body, "regionName");
            String city       = extrair(body, "city");
            String country    = extrair(body, "country");

            String regiao = (city != null && regionName != null)
                    ? city + " / " + regionName
                    : (regionName != null ? regionName : city);

            return new String[]{regiao, country};

        } catch (Exception e) {
            return new String[]{null, null};
        }
    }

    private String extrair(String json, String chave) {
        String marcador = "\"" + chave + "\":\"";
        int i = json.indexOf(marcador);
        if (i < 0) return null;
        int inicio = i + marcador.length();
        int fim = json.indexOf('"', inicio);
        if (fim < 0) return null;
        return json.substring(inicio, fim);
    }
}