package com.dearrudam.user.boundary;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.util.Locale;

public class NormalizedEmailDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        var value = parser.getValueAsString();
        return value == null ? null : value.strip().toLowerCase(Locale.ROOT);
    }
}
