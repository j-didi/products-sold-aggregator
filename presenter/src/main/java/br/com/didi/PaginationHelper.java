package br.com.didi;

import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Base64;
import java.util.Map;

public class PaginationHelper {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String encodeToken(Map<String, AttributeValue> key) {
        if (key == null || key.isEmpty()) return null;
        try {
            byte[] bytes = mapper.writeValueAsBytes(key);
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            return null;
        }
    }

    public Map<String, AttributeValue> decodeToken(String token) {
        if (token == null || token.isEmpty()) return null;
        try {
            byte[] bytes = Base64.getDecoder().decode(token);
            return mapper.readValue(bytes, Map.class);
        } catch (Exception e) {
            return null;
        }
    }
}
