package org.stw.api.auth;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.authentication.AuthenticationService;
import org.stw.interfaces.user.UserService;
import org.stw.models.Authentication;
import org.stw.models.User;
import org.stw.services.authentication.AuthenticationServiceImpl;
import org.stw.services.user.UserServiceImpl;
import org.stw.utils.JwtUtil;

import java.time.Instant;
import java.util.Map;

public class VerifyCodeHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    public VerifyCodeHandler() {
        this(new UserServiceImpl(), new AuthenticationServiceImpl());
    }

    public VerifyCodeHandler(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            String registrationNumber = APIHelper.string(body, "registrationNumber");
            String code = APIHelper.string(body, "code").trim();
            String sessionId = APIHelper.string(body, "sessionId").trim();

            if (sessionId.isEmpty() || code.isEmpty()) {
                return APIHelper.response(400, Map.of("error", "sessionId and code are required"));
            }

            Authentication authentication = authenticationService.getAuthentication(registrationNumber);

            if (authentication == null) {
                return APIHelper.response(401, Map.of("error", "Authentication not found"));
            }

            if (authentication.getSessionId().isEmpty() || authentication.getOtp().isEmpty() || authentication.getExpiry().isEmpty()) {
                return APIHelper.response(404, Map.of("error", "Code, SessionId or Expiry not found"));
            }

            if (Instant.now().isAfter(Instant.parse(authentication.getExpiry())) ||
                    !sessionId.equals(authentication.getSessionId().trim()) || !code.equals(authentication.getOtp())) {
                return APIHelper.response(401, Map.of("error", "sessionId/code is invalid or expired"));
            }

            User user = userService.getUser(registrationNumber);
            String token = JwtUtil.generateToken(user.getRegistrationNumber(), user.getRole());

            return APIHelper.response(200, token);

        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}

