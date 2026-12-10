package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

final class HashesKe {
    private HashesKe() {}
    static String sha256(String texto) { return sha256(texto.getBytes(StandardCharsets.UTF_8)); }
    static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 indisponivel", e); }
    }
}
