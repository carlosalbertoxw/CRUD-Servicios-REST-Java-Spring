package com.carlosalbertoxw.notes.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** Pruebas unitarias del identificador por peticion (cabecera y MDC de los logs). */
class RequestIdFilterTest {

    private final RequestIdFilter filter = new RequestIdFilter();

    @Test
    void publishesTheSameIdInTheHeaderAndInTheLogContext() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> duringRequest = new AtomicReference<>();

        filter.doFilter(
                new MockHttpServletRequest("GET", "/api/notes"),
                response,
                (req, res) -> duringRequest.set(MDC.get(RequestIdFilter.MDC_KEY)));

        assertThat(response.getHeader(RequestIdFilter.HEADER_NAME)).isNotBlank().isEqualTo(duringRequest.get());
        assertThat(MDC.get(RequestIdFilter.MDC_KEY)).as("se limpia al terminar").isNull();
    }

    @Test
    void ignoresTheIdSentByTheClient() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/notes");
        request.addHeader(RequestIdFilter.HEADER_NAME, "valor-del-cliente");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {});

        assertThat(response.getHeader(RequestIdFilter.HEADER_NAME)).isNotEqualTo("valor-del-cliente");
    }

    @Test
    void eachRequestGetsADifferentId() throws Exception {
        MockHttpServletResponse first = new MockHttpServletResponse();
        MockHttpServletResponse second = new MockHttpServletResponse();

        filter.doFilter(new MockHttpServletRequest(), first, (req, res) -> {});
        filter.doFilter(new MockHttpServletRequest(), second, (req, res) -> {});

        assertThat(first.getHeader(RequestIdFilter.HEADER_NAME))
                .isNotEqualTo(second.getHeader(RequestIdFilter.HEADER_NAME));
    }
}
