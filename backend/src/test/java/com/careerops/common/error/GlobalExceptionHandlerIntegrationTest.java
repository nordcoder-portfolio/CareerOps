package com.careerops.common.error;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.careerops.CareerOpsApplication;
import com.careerops.common.web.RequestIdFilter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Testcontainers
@SpringBootTest(classes = CareerOpsApplication.class)
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerIntegrationTest.TestBeans.class)
@ActiveProfiles("test")
class GlobalExceptionHandlerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:17-alpine"));

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsValidationErrorWithFieldDetailsAndRequestId() throws Exception {
        mockMvc.perform(post("/test/errors/validation")
                        .with(user("tester"))
                        .with(csrf())
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string(RequestIdFilter.REQUEST_ID_HEADER, "request-123"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.path").value("/test/errors/validation"))
                .andExpect(jsonPath("$.requestId").value("request-123"))
                .andExpect(jsonPath("$.fields", hasSize(1)))
                .andExpect(jsonPath("$.fields[0].field").value("name"));
    }

    @Test
    void mapsNotFoundExceptionToApiError() throws Exception {
        mockMvc.perform(get("/test/errors/not-found")
                        .with(user("tester"))
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Company was not found"))
                .andExpect(jsonPath("$.requestId").value("request-404"));
    }

    @Test
    void mapsConflictExceptionToApiError() throws Exception {
        mockMvc.perform(get("/test/errors/conflict")
                        .with(user("tester"))
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-409"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Entity already exists"))
                .andExpect(jsonPath("$.requestId").value("request-409"));
    }

    @Test
    void mapsAccessDeniedExceptionToApiError() throws Exception {
        mockMvc.perform(get("/test/errors/forbidden")
                        .with(user("tester"))
                        .header(RequestIdFilter.REQUEST_ID_HEADER, "request-403"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message").value("Access is denied"))
                .andExpect(jsonPath("$.requestId").value("request-403"));
    }

    @Test
    void mapsUnexpectedExceptionWithoutLeakingStackTrace() throws Exception {
        mockMvc.perform(get("/test/errors/internal")
                        .with(user("tester")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Unexpected error occurred"))
                .andExpect(jsonPath("$.requestId").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/test/errors/internal"));
    }

    @TestConfiguration
    static class TestBeans {

        @Bean
        TestErrorController testErrorController() {
            return new TestErrorController();
        }
    }

    @RestController
    @RequestMapping("/test/errors")
    static class TestErrorController {

        @PostMapping("/validation")
        void validation(@Valid @RequestBody ValidationRequest request) {
        }

        @GetMapping("/not-found")
        void notFound() {
            throw new NotFoundException("Company was not found");
        }

        @GetMapping("/conflict")
        void conflict() {
            throw new ConflictException("Entity already exists");
        }

        @GetMapping("/forbidden")
        void forbidden() {
            throw new AccessDeniedException("Denied");
        }

        @GetMapping("/internal")
        void internal() {
            throw new IllegalStateException("This message must not leak");
        }
    }

    record ValidationRequest(@NotBlank String name) {
    }
}
