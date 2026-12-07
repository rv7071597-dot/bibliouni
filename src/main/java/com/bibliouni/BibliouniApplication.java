package com.bibliouni;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de BiblioUni: API REST para bibliotecas universitarias.
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@SpringBootApplication
public class BibliouniApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliouniApplication.class, args);
    }
}
