package ProductCatalog.example.ProductCatalog.Client;

import ProductCatalog.example.ProductCatalog.DTO.UserDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.resilience.annotation.Retryable;

@Component
public class AuthClient {
    private final RestClient restClient;

    public AuthClient(RestClient.Builder builder, @Value("${auth.service.url}") String authServiceUrl) {
        this.restClient = builder.baseUrl(authServiceUrl).build();
    }

    @Retryable(includes = HttpServerErrorException.class,maxRetries = 3,delay = 200,multiplier = 2,jitter = 10)
    public UserDto getAuthUserDto(String authorizationHeader) {
        return this.restClient.get()
                .uri("/auth/validate")
                .header("Authorization", authorizationHeader)
                .retrieve()
                .body(UserDto.class);
    }
}
