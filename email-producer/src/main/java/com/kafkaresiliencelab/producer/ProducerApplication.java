package com.kafkaresiliencelab.producer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Ativa a rotina periodica de reenvio das pendencias.
public class ProducerApplication {
    public static void main(String[] args) { SpringApplication.run(ProducerApplication.class, args); }
}
