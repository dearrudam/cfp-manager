package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.control.InvalidCfpInputException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
class CfpRequestBodies {

    @Inject
    ObjectMapper mapper;

    <T> T read(String body, Class<T> type) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            return mapper.readerFor(type).with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).readValue(body);
        } catch (JsonProcessingException _) {
            throw new InvalidCfpInputException(SubmissionDeadlines.FIELD, "request body must be valid JSON");
        }
    }
}
