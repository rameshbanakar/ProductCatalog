package ProductCatalog.example.ProductCatalog.Client;

import ProductCatalog.example.ProductCatalog.DTO.PitchReponseDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.List;


@Component
public class GroqClient {

    private RestClient restClient;

    public GroqClient(RestClient.Builder builder, @Value("${groq.service.url}") String url,@Value("${groq_api_key}") String apiKey){
        this.restClient=builder.baseUrl(url).defaultHeaders(headers->headers.setBearerAuth(apiKey)).build();
    }

    @RateLimiter(name = "groqRateLimiter",fallbackMethod = "rateLimiter")
    @CircuitBreaker(name = "groq",fallbackMethod ="fallbackMethodGroq" )
    public PitchReponseDto chat(Map<String,Object> body){
        return restClient.post().body(body).retrieve().body(PitchReponseDto.class);
    }

    // Must return PitchReponseDto and accept (Map<String, Object>, Throwable)
    private PitchReponseDto fallbackMethodGroq(Map<String, Object> body, Throwable t) {
        return buildFallbackDto("AI pitch service is temporarily unavailable. Please try again shortly.");
    }

    // Separate fallback for @RateLimiter (catches RequestNotPermitted)
    private PitchReponseDto rateLimiter(Map<String, Object> body, RequestNotPermitted ex) {
        return buildFallbackDto("Too many requests to AI service. Please slow down and try again.");
    }


    private PitchReponseDto buildFallbackDto(String fallbackText) {
        PitchReponseDto.Message message = new PitchReponseDto.Message();
        message.setContent(fallbackText);

        PitchReponseDto.Choice choice = new PitchReponseDto.Choice();
        choice.setMessage(message);

        PitchReponseDto dto = new PitchReponseDto();
        dto.setChoices(List.of(choice));
        return dto;
    }

}
