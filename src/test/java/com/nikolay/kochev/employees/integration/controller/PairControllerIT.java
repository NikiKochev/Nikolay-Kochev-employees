package com.nikolay.kochev.employees.integration.controller;

import com.nikolay.kochev.employees.dto.pair.PairsResponse;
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

import static com.nikolay.kochev.employees.config.RestApiRoutes.FILES;
import static com.nikolay.kochev.employees.config.RestApiRoutes.PAIRS_BEST;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNull;

class PairControllerIT extends AbstractIntegrationTest {

    @Test
    void shouldReturnBestPairAfterImportingRecordsViaHttp() {
        ResponseEntity<String> uploadResponse = uploadCsv(
                "pairs.csv",
                "emp_id,project_id,date_from,date_to\n"
                        + "1,100,2020-01-01,2020-01-10\n"
                        + "2,100,2020-01-03,2020-01-08\n"
                        + "1,200,2020-02-01,2020-02-05\n"
                        + "3,200,2020-02-01,2020-02-03"
        );

        assertThat(uploadResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(uploadResponse.getBody()).contains("importedRecords");

        HttpHeaders headers = getAuthHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        ResponseEntity<PairsResponse> pairResponse = getRestClient()
                .get()
                .uri(PAIRS_BEST)
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .exchange((request, clientResponse) -> {
                    PairsResponse responseBody = clientResponse.bodyTo(PairsResponse.class);
                    return ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .headers(clientResponse.getHeaders())
                            .body(responseBody);
                });

        assertThat(pairResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        assertNotNull(pairResponse.getBody());
        assertEquals("100", pairResponse.getBody().getProjectId());
        String first = pairResponse.getBody().getFirstEmployeeId();
        String second = pairResponse.getBody().getSecondEmployeeId();
        assertTrue(("1".equals(first) && "2".equals(second)) || ("2".equals(first) && "1".equals(second)),
                "firstEmployeeId and secondEmployeeId should be '1' and '2' in any order");
        assertEquals(5, pairResponse.getBody().getDaysWorked());

    }

    @Test
    void shouldReturnEmptyObjectWhenNoRecordsAreImported() {
        HttpHeaders headers = getAuthHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        ResponseEntity<PairsResponse> pairResponse = getRestClient()
                .get()
                .uri(PAIRS_BEST)
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .exchange((request, clientResponse) -> {
                    PairsResponse responseBody = clientResponse.bodyTo(PairsResponse.class);
                    return ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .headers(clientResponse.getHeaders())
                            .body(responseBody);
                });

        assertThat(pairResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertNotNull(pairResponse.getBody());
        assertNull(pairResponse.getBody().getProjectId());
        assertNull(pairResponse.getBody().getFirstEmployeeId());
        assertNull(pairResponse.getBody().getSecondEmployeeId());
        assertEquals(0, pairResponse.getBody().getDaysWorked());
    }

    private ResponseEntity<String> uploadCsv(String fileName, String csvContent) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new NamedByteArrayResource(fileName, csvContent.getBytes(StandardCharsets.UTF_8)));

        HttpHeaders headers = getAuthHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        return getRestClient()
                .post()
                .uri(FILES + "/upload")
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .body(body)
                .exchange((request, clientResponse) -> {
                    String responseBody = clientResponse.bodyTo(String.class);
                    return ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .headers(clientResponse.getHeaders())
                            .body(responseBody);
                });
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
