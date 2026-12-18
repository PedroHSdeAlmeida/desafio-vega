package com.example.demo.config;

import com.example.demo.entity.TipoIngrediente;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ArmazemConfig implements WebMvcConfigurer {
    @Bean
    Clock clock(@Value("${armazem.timezone}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, TipoIngrediente.class, TipoIngrediente::parse);
    }
}
