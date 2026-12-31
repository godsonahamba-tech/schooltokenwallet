package org.stw.api.user;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.user.UserService;
import org.stw.models.Constants;
import org.stw.models.User;
import org.stw.services.user.UserServiceImpl;

import java.util.Map;

public class APIGetUser implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final UserService userService;

    public APIGetUser() {
        this(new UserServiceImpl());
    }

    public APIGetUser(UserService userService) {
        this.userService = userService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            User user = null;
            JsonNode body = APIHelper.readBody(requestEvent);
            if(body.hasNonNull("registrationNumber") && APIHelper.getRole(requestEvent).equals(Constants.UserRoles.Admin)) {
                user = userService.getUser(APIHelper.string(body, "registrationNumber"));
            } else {
                user = userService.getUser(APIHelper.getUserId(requestEvent));
            }
            return APIHelper.response(201, user);
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
