package ProductCatalog.example.ProductCatalog.Config;

import ProductCatalog.example.ProductCatalog.Client.AuthClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;
import ProductCatalog.example.ProductCatalog.DTO.UserDto;

import java.io.IOException;
import java.util.List;

@Component
public class TokenCheckFilter extends OncePerRequestFilter {

//    private final RestTemplate restTemplate;
    private final String authServiceBaseUrl;


    private AuthClient authClient;

    public TokenCheckFilter(@Value("${auth.service.url}") String authServiceBaseUrl, RestTemplate restTemplate,AuthClient authClient) {
        this.authServiceBaseUrl = authServiceBaseUrl;
//        this.restTemplate = restTemplate;
        this.authClient=authClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        System.out.println(authHeader);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authHeader.substring(7);
//            HttpHeaders headers = new HttpHeaders();
//            headers.setBearerAuth(token);

//            ResponseEntity<UserDto> authResponse = restTemplate.exchange(
//                    authServiceBaseUrl + "/user/validate",
//                    HttpMethod.GET,
//                    new HttpEntity<>(headers),
//                    UserDto.class
//            );
            UserDto user=authClient.getAuthUserDto(token);
//            System.out.println(authResponse);
//            UserDto user = authResponse.getBody();
            System.out.println("Mapped Email: " + user.getEmail() + " | Mapped Role: " + user.getRole());
            if (user != null) {
                List<SimpleGrantedAuthority> authorities =
                        List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (HttpClientErrorException e) {
            System.out.println(e.getMessage());
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired bearer token");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
