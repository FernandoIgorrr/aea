package com.mnb.aea.config;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

@Configuration
@ConditionalOnProperty(name = "armazenamento.tipo", havingValue = "s3")
public class S3Config {

    @Bean
    public S3Client s3Client(
            @Value("${rustfs.s3.region}") String region,
            @Value("${rustfs.s3.endpoint:}") String endpoint,
            @Value("${rustfs.s3.access-key:}") String accessKey,
            @Value("${rustfs.s3.secret-key:}") String secretKey
    ) {
        S3ClientBuilder builder = S3Client.builder().region(Region.of(region));

        // Só preenchido no ambiente local (RustFS). Na AWS fica em branco.
        if (!endpoint.isBlank()) {
            builder.endpointOverride(URI.create(endpoint))
                   .forcePathStyle(true) // RustFS/MinIO usam http://host:9000/bucket/chave
                   .credentialsProvider(StaticCredentialsProvider.create(
                           AwsBasicCredentials.create(accessKey, secretKey)));
        }
        // Sem endpoint: usa a cadeia padrão da AWS (variáveis AWS_*, role da EC2/ECS etc.)
        return builder.build();
    }
}