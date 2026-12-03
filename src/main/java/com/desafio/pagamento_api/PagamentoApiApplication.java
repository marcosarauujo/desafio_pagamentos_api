package com.desafio.pagamento_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PagamentoApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(PagamentoApiApplication.class, args);
	}

}
