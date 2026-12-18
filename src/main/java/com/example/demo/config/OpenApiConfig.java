package com.example.demo.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API de Armazém de Ingredientes",
        version = "1.0",
        description = "Controle de estoque, capacidade dos compartimentos e histórico de entradas e saídas."))
public class OpenApiConfig {}
