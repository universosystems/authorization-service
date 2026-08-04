package com.universosystems.authorization.shared.api.exceptions;

import com.universosystems.errorhandling.domain.exceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ErrorController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void keepsTheNotFoundContractFromTheSharedHandler() throws Exception {
        mockMvc.perform(get("/test-errors/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("App no encontrada"))
                .andExpect(jsonPath("$.path").value("/test-errors/not-found"))
                .andExpect(jsonPath("$.details").value(nullValue()));
    }

    @Test
    void keepsIllegalArgumentsAsBadRequest() throws Exception {
        mockMvc.perform(get("/test-errors/illegal-argument"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Argumento invalido"));
    }

    @Test
    void keepsDataIntegrityAsBadRequestWithThePublicMessage() throws Exception {
        mockMvc.perform(get("/test-errors/data-integrity"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("La solicitud viola una restriccion de datos"));
    }

    @RestController
    static class ErrorController {
        @GetMapping("/test-errors/not-found")
        void notFound() {
            throw new NotFoundException("App no encontrada");
        }

        @GetMapping("/test-errors/illegal-argument")
        void illegalArgument() {
            throw new IllegalArgumentException("Argumento invalido");
        }

        @GetMapping("/test-errors/data-integrity")
        void dataIntegrity() {
            throw new DataIntegrityViolationException("constraint");
        }
    }
}
