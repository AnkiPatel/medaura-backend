package solutions.valleytech.medaura.common.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("Single-arg constructor produces the given message")
    void singleArgConstructorProducesMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Entity not found");

        assertThat(exception.getMessage()).isEqualTo("Entity not found");
    }

    @Test
    @DisplayName("Three-arg constructor formats message as 'resource not found with field: value'")
    void threeArgConstructorFormatsMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Patient", "id", 42L);

        assertThat(exception.getMessage()).isEqualTo("Patient not found with id: 42");
    }
}
