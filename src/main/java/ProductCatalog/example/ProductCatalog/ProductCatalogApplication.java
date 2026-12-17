package ProductCatalog.example.ProductCatalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.resilience.annotation.EnableResilientMethods;


@EnableResilientMethods
@SpringBootApplication
public class ProductCatalogApplication {
	public static void main(String[] args) {
		SpringApplication.run(ProductCatalogApplication.class, args);
	}

}
