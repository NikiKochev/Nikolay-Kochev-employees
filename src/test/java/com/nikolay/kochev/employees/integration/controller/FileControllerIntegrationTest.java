package com.nikolay.kochev.employees.integration.controller;

import com.nikolay.kochev.employees.integration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.nikolay.kochev.employees.config.RestApiRoutes.FILES;
import static org.assertj.core.api.Assertions.assertThat;

class FileControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String BASE_URL = FILES;

    @Test
    void shouldUploadFileSuccessfully() {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new NamedByteArrayResource(
                "employees.csv",
                ("emp_id,project_id,date_from,date_to\n" +
                        "143,12,2013-11-01,2014-01-05\n" +
                        "218,10,2012-05-16,NULL\n" +
                        "143,10,2009-01-01,2011-04-27")
                        .getBytes(StandardCharsets.UTF_8)
        ));

        HttpHeaders headers = getAuthHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        ResponseEntity<String> response = getRestClient()
                .post()
                .uri(BASE_URL + "/upload")
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .body(body)
                .exchange((request, clientResponse) -> {
                    String responseBody = clientResponse.bodyTo(String.class);
                    return ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .headers(clientResponse.getHeaders())
                            .body(responseBody);
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotBlank();
    }

    @Test
    void shouldReturnZeroWhenUploadedFileIsEmpty() {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new NamedByteArrayResource(
                "empty.csv",
                new byte[0]
        ));

        HttpHeaders headers = getAuthHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        ResponseEntity<String> response = getRestClient()
                .post()
                .uri(BASE_URL + "/upload")
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .body(body)
                .exchange((request, clientResponse) -> {
                    String responseBody = clientResponse.bodyTo(String.class);
                    return ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .headers(clientResponse.getHeaders())
                            .body(responseBody);
                });

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotBlank();
        assertThat(response.getBody()).contains("0");
    }

    @Test
    void shouldHandleInvalidFilePayloadGracefully() {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new NamedByteArrayResource(
                "invalid.txt",
                "this is not a csv payload".getBytes(StandardCharsets.UTF_8)
        ));

        HttpHeaders headers = getAuthHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        ResponseEntity<String> response = getRestClient()
                .post()
                .uri(BASE_URL + "/upload")
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .body(body)
                .exchange((request, clientResponse) -> {
                    String responseBody = clientResponse.bodyTo(String.class);
                    return ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .headers(clientResponse.getHeaders())
                            .body(responseBody);
                });

        assertThat(response.getStatusCode().is5xxServerError()).isFalse();

        assertThat(response.getStatusCode().is2xxSuccessful() || response.getStatusCode().is4xxClientError()).isTrue();
        assertThat(response.getBody()).isNotNull();
    }


    private static final class NamedByteArrayResource extends ByteArrayResource {
        private final String filename;

        private NamedByteArrayResource(String filename, byte[] byteArray) {
            super(byteArray);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
