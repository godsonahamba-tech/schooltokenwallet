package org.stw.api.user;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.user.UserService;
import org.stw.models.User;
import org.stw.services.user.UserServiceImpl;

public class APIUpdateUser implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final UserService userService;

    public APIUpdateUser() {
        this(new UserServiceImpl());
    }

    public APIUpdateUser(UserService userService) {
        this.userService = userService;
    }
    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            String firstName = APIHelper.string(body, "firstName");
            String middleName = APIHelper.string(body, "middleName");
            String lastName = APIHelper.string(body, "lastName");
            String email = APIHelper.string(body, "email");
            String phone = APIHelper.string(body, "phone");
            String registrationNumber = APIHelper.string(body, "registrationNumber");
            String role = APIHelper.string(body, "role");
            User existingUser = userService.getUser(registrationNumber);
            if (existingUser == null) {
                return APIHelper.response(404, "User with RegistrationNumber " + registrationNumber + " not found");
            } else {
                existingUser.setFirstName(firstName);
                existingUser.setMiddleName(middleName);
                existingUser.setLastName(lastName);
                existingUser.setEmail(email);
                existingUser.setPhone(phone);
                existingUser.setRole(role);
                User user = userService.updateUser(existingUser);
                return APIHelper.response(201, user);
            }

        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
