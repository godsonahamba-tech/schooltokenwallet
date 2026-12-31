package org.stw.api.user.auth;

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

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public class APIActivateUser implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final UserService userService;
    private final AuthenticationService authenticationService;

    public APIActivateUser() {
        this(new UserServiceImpl(), new AuthenticationServiceImpl());
    }

    public APIActivateUser(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            Map<String, String> queryParams = requestEvent.getQueryStringParameters();
            if (queryParams != null && queryParams.containsKey("registrationNumber") &&  queryParams.containsKey("activationCode")) {
                String registrationNumber = queryParams.get("registrationNumber");
                String activationCode = queryParams.get("activationCode");
                User existingUser = userService.getUser(registrationNumber);
                if (existingUser == null) {
                    return APIHelper.response(404, "User with RegistrationNumber " + registrationNumber + " not found");
                } else {
                    Authentication auth = authenticationService.getAuthentication(registrationNumber);
                    boolean expired = Instant.now().isAfter(Instant.parse(auth.getExpiry()));
                    if (!expired && Objects.equals(activationCode, auth.getActivationCode())) {
                        existingUser.setActive(true);
                        User user = userService.updateUser(existingUser);
                        return APIHelper.response(201, user);
                    }
                    return APIHelper.response(410, "Request expired");
                }
            }
            return APIHelper.response(403, "Missing query strings");
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
