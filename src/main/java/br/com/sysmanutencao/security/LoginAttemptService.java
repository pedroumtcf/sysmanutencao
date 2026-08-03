package br.com.sysmanutencao.security;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controla tentativas de login para prevenir brute force.
 * Em produção com múltiplos servidores, substituir por Redis.
 */
@Service
public class LoginAttemptService {

    private static final int MAX_TENTATIVAS = 5;
    private static final long BLOQUEIO_SEGUNDOS = 300; // 5 minutos

    private static class Tentativa {
        int contador;
        Instant bloqueadoAte;

        Tentativa(int contador, Instant bloqueadoAte) {
            this.contador = contador;
            this.bloqueadoAte = bloqueadoAte;
        }
    }

    private final Map<String, Tentativa> tentativas = new ConcurrentHashMap<>();

    public boolean estaBloqueado(String email) {
        Tentativa t = tentativas.get(email);
        if (t == null) return false;
        if (t.bloqueadoAte != null && Instant.now().isBefore(t.bloqueadoAte)) {
            return true;
        }
        return false;
    }

    public void registrarFalha(String email) {
        Tentativa atual = tentativas.getOrDefault(email, new Tentativa(0, null));
        int novoContador = atual.contador + 1;

        if (novoContador >= MAX_TENTATIVAS) {
            tentativas.put(email, new Tentativa(novoContador,
                    Instant.now().plusSeconds(BLOQUEIO_SEGUNDOS)));
        } else {
            tentativas.put(email, new Tentativa(novoContador, null));
        }
    }

    public void registrarSucesso(String email) {
        tentativas.remove(email);
    }

    public int tentativasRestantes(String email) {
        Tentativa t = tentativas.get(email);
        if (t == null) return MAX_TENTATIVAS;
        return Math.max(0, MAX_TENTATIVAS - t.contador);
    }
}