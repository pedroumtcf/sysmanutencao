package br.com.sysmanutencao.util;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;

/**
 * Valida imagens lendo os magic bytes reais do arquivo,
 * não confiando no Content-Type enviado pelo cliente.
 */
public class ImagemValidator {

    private ImagemValidator() {}

    /**
     * Lança RuntimeException se o arquivo não for uma imagem JPEG, PNG ou WebP válida.
     */
    public static void validar(MultipartFile arquivo) throws IOException {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RuntimeException("Arquivo de imagem vazio.");
        }

        if (arquivo.getSize() > 5L * 1024 * 1024) {
            throw new RuntimeException("Imagem excede o tamanho máximo de 5 MB.");
        }

        byte[] header = new byte[12];
        try (InputStream is = arquivo.getInputStream()) {
            int lidos = is.read(header);
            if (lidos < 4) {
                throw new RuntimeException("Arquivo inválido.");
            }
        }

        if (!isJpeg(header) && !isPng(header) && !isWebP(header)) {
            throw new RuntimeException("Formato não permitido. Use JPEG, PNG ou WebP.");
        }
    }

    // JPEG: FF D8 FF
    private static boolean isJpeg(byte[] h) {
        return (h[0] & 0xFF) == 0xFF
            && (h[1] & 0xFF) == 0xD8
            && (h[2] & 0xFF) == 0xFF;
    }

    // PNG: 89 50 4E 47 0D 0A 1A 0A
    private static boolean isPng(byte[] h) {
        return (h[0] & 0xFF) == 0x89
            && (h[1] & 0xFF) == 0x50
            && (h[2] & 0xFF) == 0x4E
            && (h[3] & 0xFF) == 0x47;
    }

    // WebP: 52 49 46 46 ?? ?? ?? ?? 57 45 42 50
    private static boolean isWebP(byte[] h) {
        return (h[0] & 0xFF) == 0x52   // R
            && (h[1] & 0xFF) == 0x49   // I
            && (h[2] & 0xFF) == 0x46   // F
            && (h[3] & 0xFF) == 0x46   // F
            && (h[8] & 0xFF) == 0x57   // W
            && (h[9] & 0xFF) == 0x45   // E
            && (h[10] & 0xFF) == 0x42  // B
            && (h[11] & 0xFF) == 0x50; // P
    }
}