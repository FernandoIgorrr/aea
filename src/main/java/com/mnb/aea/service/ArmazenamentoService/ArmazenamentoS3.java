package com.mnb.aea.service.ArmazenamentoService;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.mnb.aea.utils.ArmazenamentoDeArquivos;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@ConditionalOnProperty(name = "armazenamento.tipo", havingValue = "s3")
public class ArmazenamentoS3 implements ArmazenamentoDeArquivos {

    private final S3Client s3;
    private final String bucket;

    public ArmazenamentoS3(S3Client s3, @Value("${rustfs.s3.bucket-name}") String bucket) {
        this.s3 = s3;
        this.bucket = bucket;
    }

    @Override
    public String salvar(MultipartFile arquivo) throws IOException {
        ArmazenamentoDeArquivos.validarPdf(arquivo); // reaproveite a validação da versão local (extraia para uma classe
                                                     // utilitária)

        String chave = UUID.randomUUID() + ".pdf";
        try (InputStream in = arquivo.getInputStream()) {
            s3.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(chave)
                            .contentType("application/pdf")
                            .build(),
                    RequestBody.fromInputStream(in, arquivo.getSize()));
        }
        return chave;
    }

    @Override
    public InputStream ler(String chave) throws IOException {
        try {
            return s3.getObject(GetObjectRequest.builder().bucket(bucket).key(chave).build());
        } catch (NoSuchKeyException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Arquivo não encontrado");
        }
    }

    @Override
    public void apagar(String chave) throws IOException {
        // delete no S3 é idempotente: não dá erro se o objeto não existe
        s3.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(chave).build());
    }
}