package io.github.jefersonrodrigal.checkouttransparente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CheckoutTransparenteApplication {

	public static void main(String[] args) {
		SpringApplication.run(CheckoutTransparenteApplication.class, args);
	}
}
