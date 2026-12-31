package org.stw.api.user.auth;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.mindrot.jbcrypt.BCrypt;
import org.stw.api.APIHelper;
import org.stw.interfaces.user.UserService;
import org.stw.models.User;
import org.stw.services.user.UserServiceImpl;

public class APISetPassword implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final UserService userService;

    public APISetPassword() {
        this(new UserServiceImpl());
    }

    public APISetPassword(UserService userService) {
        this.userService = userService;
    }
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            String registrationNumber = APIHelper.string(body, "registrationNumber");
            String passKey = APIHelper.string(body, "passKey");
            User existingUser = userService.getUser(registrationNumber);
            if (existingUser == null || !existingUser.isActive()) {
                return APIHelper.response(404, "User with RegistrationNumber " + registrationNumber + " not found");
            } else {
                existingUser.setPassKey(BCrypt.hashpw(passKey, BCrypt.gensalt(10)));
                User user = userService.updateUser(existingUser);
                return APIHelper.response(201, user);
            }

        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
