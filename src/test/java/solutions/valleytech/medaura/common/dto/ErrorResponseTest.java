package solutions.valleytech.medaura.common.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorResponseTest {

    @Test
    @DisplayName("Four-arg constructor sets timestamp automatically")
    void fourArgConstructorSetsTimestamp() {
        ErrorResponse response = new ErrorResponse(404, "Not Found", "Resource missing", "/api/test");

        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Four-arg constructor maps all fields correctly")
    void fourArgConstructorMapsAllFields() {
        ErrorResponse response = new ErrorResponse(400, "Bad Request", "Validation failed", "/api/users");

        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getError()).isEqualTo("Bad Request");
        assertThat(response.getMessage()).isEqualTo("Validation failed");
        assertThat(response.getPath()).isEqualTo("/api/users");
    }
}
