package org.stw.api;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.stw.utils.JwtUtil;

import java.util.Base64;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

public class APIHelper {
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public static JsonNode readBody(APIGatewayProxyRequestEvent request) {
        String raw = request.getBody();

        // Return an empty JSON object ({}) when the body is null or blank
        if (raw == null || raw.isBlank()) {
            return JSON.createObjectNode();
        }

        try {
            if (Boolean.TRUE.equals(request.getIsBase64Encoded())) {
                raw = new String(Base64.getDecoder().decode(raw), UTF_8);
            }

            // Check again in case the Base64-decoded payload was empty/whitespace
            if (raw.isBlank()) {
                return JSON.createObjectNode();
            }

            JsonNode body = JSON.readTree(raw);
            if (body != null && body.isObject()) {
                return body;
            }
        } catch (IllegalArgumentException | JsonProcessingException invalid) {
            throw new RuntimeException(invalid.getMessage(), invalid);
        }

        throw new RuntimeException("Request body must be a valid JSON object");
    }

    public static String string(JsonNode body, String field) {
        JsonNode value = body.path(field);
        if (!value.isTextual()) {
            throw new RuntimeException(field + " must be a string");
        }
        return value.textValue();
    }

    public static APIGatewayProxyResponseEvent response(int status, Object body) {
        try {
            return new APIGatewayProxyResponseEvent().withStatusCode(status)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(JSON.writeValueAsString(body));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize response", e);
        }
    }

    public static APIGatewayProxyResponseEvent failure(RuntimeException error, Context context) {

        if (context != null) {
            context.getLogger().log(error.getClass().getName() + ": " + error.getMessage());
        }
        return error(500, "INTERNAL_ERROR", "Unable to process the request");
    }

    public static APIGatewayProxyResponseEvent error(int status, String code, String message) {
        return response(status, Map.of("code", code, "message", message));
    }

    public static String getRole(APIGatewayProxyRequestEvent requestEvent) {
        Map<String, Object> authorizer = requestEvent.getRequestContext() != null
                ? requestEvent.getRequestContext().getAuthorizer()
                : null;
        String role = null;

        if (authorizer != null) {
            // 1. Check nested "claims" map (Cognito / HTTP API JWT Authorizer)
            if (authorizer.get("claims") instanceof Map<?, ?> claims) {
                Object roleClaim = claims.get("role");
                role = roleClaim != null ? roleClaim.toString() : null;
            }
            // 2. Check top-level authorizer context (Custom Lambda Authorizer)
            else if (authorizer.get("role") != null) {
                role = authorizer.get("role").toString();
            }
        }

        // 3. Fallback: Decode from Authorization header (works for sam local or unforwarded claims)
        if ((role == null || role.isEmpty()) && requestEvent.getHeaders() != null) {
            String authHeader = requestEvent.getHeaders().getOrDefault(
                    "Authorization", requestEvent.getHeaders().get("authorization")
            );
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                // Replace with your JWT utility method that extracts the "role" claim
                role = JwtUtil.extractClaim(token, "role");
            }
        }

        if (role == null || role.isEmpty()) {
            throw new IllegalArgumentException("Missing role claim in token");
        }
        return role;
    }


    public static String getUserId(APIGatewayProxyRequestEvent requestEvent) {
        Map<String, Object> authorizer = requestEvent.getRequestContext().getAuthorizer();
        String userId = authorizer != null ? (String) authorizer.get("userId") : null;

        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("Missing userId in token context");
        }
        return userId;
    }
}
