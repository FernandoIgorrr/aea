package com.mnb.aea.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

public interface ArmazenamentoDeArquivos {
    /** Salva o arquivo e devolve a chave (nome) que será gravada no banco. */
    String salvar(MultipartFile arquivo) throws IOException;

    InputStream ler(String chave) throws IOException;

    void apagar(String chave) throws IOException;

    public static void validarPdf(MultipartFile arquivo) throws IOException {
        if (arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo vazio");
        }
        byte[] inicio = new byte[5];
        try (InputStream in = arquivo.getInputStream()) {
            if (in.read(inicio) < 5 || !new String(inicio, StandardCharsets.US_ASCII).equals("%PDF-")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O arquivo precisa ser um PDF");
            }
        }
    }
}
