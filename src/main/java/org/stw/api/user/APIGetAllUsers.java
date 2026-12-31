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

import java.util.List;

public class APIGetAllUsers implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final UserService userService;

    public APIGetAllUsers() {
        this(new UserServiceImpl());
    }

    public APIGetAllUsers(UserService userService) {
        this.userService = userService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            List<User> users = userService.getAllUsers();

            return APIHelper.response(201, users);
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
