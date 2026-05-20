package solutions.valleytech.medaura.common.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.context.request.WebRequest;
import solutions.valleytech.medaura.common.dto.ErrorResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
        when(webRequest.getDescription(false)).thenReturn("uri=/api/test");
    }

    @Test
    @DisplayName("handleResourceNotFoundException returns 404 with correct message")
    void handleResourceNotFoundExceptionReturns404() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Patient", "id", 42L);

        ResponseEntity<ErrorResponse> response = handler.handleResourceNotFoundException(exception, webRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(404);
        assertThat(response.getBody().getMessage()).contains("Patient");
    }

    @Test
    @DisplayName("handleUnauthorizedException returns 401")
    void handleUnauthorizedExceptionReturns401() {
        UnauthorizedException exception = new UnauthorizedException("Token expired");

        ResponseEntity<ErrorResponse> response = handler.handleUnauthorizedException(exception, webRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(401);
        assertThat(response.getBody().getMessage()).isEqualTo("Token expired");
    }

    @Test
    @DisplayName("handleInvalidCredentialsException returns 401")
    void handleInvalidCredentialsExceptionReturns401() {
        InvalidCredentialsException exception = new InvalidCredentialsException("Bad password");

        ResponseEntity<ErrorResponse> response = handler.handleInvalidCredentialsException(exception, webRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Bad password");
    }

    @Test
    @DisplayName("handleAccessDeniedException returns 403 with fixed message")
    void handleAccessDeniedExceptionReturns403() {
        AccessDeniedException exception = new AccessDeniedException("Denied");

        ResponseEntity<ErrorResponse> response = handler.handleAccessDeniedException(exception, webRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(403);
        assertThat(response.getBody().getMessage()).isEqualTo("Access denied. Insufficient permissions.");
    }

    @Test
    @DisplayName("handleGlobalException returns 500 for unhandled exceptions")
    void handleGlobalExceptionReturns500() {
        Exception exception = new RuntimeException("Unexpected failure");

        ResponseEntity<ErrorResponse> response = handler.handleGlobalException(exception, webRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(500);
        assertThat(response.getBody().getMessage()).isEqualTo("Unexpected failure");
    }
}
