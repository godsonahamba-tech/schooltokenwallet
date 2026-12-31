package org.stw.api.auth;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.mindrot.jbcrypt.BCrypt;
import org.stw.api.APIHelper;
import org.stw.interfaces.authentication.AuthenticationService;
import org.stw.interfaces.user.UserService;
import org.stw.models.Authentication;
import org.stw.models.User;
import org.stw.services.authentication.AuthenticationServiceImpl;
import org.stw.services.user.UserServiceImpl;
import org.stw.utils.Builder;
import java.util.Map;

public class LoginHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    public LoginHandler() {
        this(new UserServiceImpl(), new AuthenticationServiceImpl());
    }

    public LoginHandler(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {

            JsonNode body = APIHelper.readBody(requestEvent);
            String registrationNumber = APIHelper.string(body, "registrationNumber");
            String passKey = APIHelper.string(body, "passKey");

            if (registrationNumber.isEmpty() || passKey.isEmpty()) {
                return APIHelper.response(400, Map.of("error", "Username and password are required"));
            }

            User user = userService.getUser(registrationNumber);

            // Replace plain equals with BCrypt.checkpw(password, storedHash) in production
            if (user == null || user.getPassKey() .isEmpty() || !BCrypt.checkpw(passKey, user.getPassKey())) {
                return APIHelper.response(401, Map.of("error", "Invalid registrationNumber or passKey"));
            }

            if (!user.isActive()) {
                return APIHelper.response(422, Map.of("error", "User is not active"));
            }
            Authentication authentication = Builder.buildLoginAuthentication(registrationNumber);
            authenticationService.updateAuthentication(authentication);

            return APIHelper.response(201, authentication);

        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}

