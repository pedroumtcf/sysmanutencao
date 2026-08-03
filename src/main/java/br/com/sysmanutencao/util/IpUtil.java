package br.com.sysmanutencao.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Extrai o IP real do cliente, considerando proxies / load balancers.
 */
public final class IpUtil {

    private IpUtil() {}

    private static final String[] HEADERS = {
        "X-Forwarded-For",
        "X-Real-IP",
        "CF-Connecting-IP",
        "Proxy-Client-IP",
        "WL-Proxy-Client-IP"
    };

    public static String obterIp(HttpServletRequest request) {
        if (request == null) return "desconhecido";

        for (String header : HEADERS) {
            String valor = request.getHeader(header);
            if (valor != null && !valor.isBlank() && !"unknown".equalsIgnoreCase(valor)) {
                int virgula = valor.indexOf(',');
                return (virgula > 0 ? valor.substring(0, virgula) : valor).trim();
            }
        }

        String ip = request.getRemoteAddr();
        if (ip == null || ip.isBlank()) return "desconhecido";
        return ip;
    }

    public static boolean isLocal(String ip) {
        if (ip == null) return true;
        return ip.equals("127.0.0.1")
            || ip.equals("0:0:0:0:0:0:0:1")
            || ip.equals("::1")
            || ip.startsWith("192.168.")
            || ip.startsWith("10.")
            || ip.startsWith("172.16.");
    }
}