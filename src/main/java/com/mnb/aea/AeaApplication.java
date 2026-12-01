package com.mnb.aea;

import java.util.TimeZone;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class AeaApplication {

	@Value("${app.timezone:America/Recife}")
    private String appTimeZone;


    // Configura o fuso horário padrão da JVM ao iniciar a aplicação
    @PostConstruct
    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone(appTimeZone));
    }

	public static void main(String[] args) {
		SpringApplication.run(AeaApplication.class, args);

		
	}

}
