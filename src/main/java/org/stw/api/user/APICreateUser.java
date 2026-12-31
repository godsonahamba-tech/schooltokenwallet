package org.stw.api.user;


import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import org.stw.api.APIHelper;
import org.stw.interfaces.authentication.AuthenticationService;
import org.stw.interfaces.user.UserService;
import org.stw.models.Authentication;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.models.User;
import org.stw.services.authentication.AuthenticationServiceImpl;
import org.stw.services.user.UserServiceImpl;
import org.stw.utils.Builder;

public class APICreateUser implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    public APICreateUser() {
        this(new UserServiceImpl(), new AuthenticationServiceImpl());
    }

    public APICreateUser(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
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
            if (userService.getUser(registrationNumber) != null) {
                return APIHelper.response(409, userService.getUser(registrationNumber));
            } else {
                User newUser = Builder.buildUser(firstName, middleName, lastName, registrationNumber,
                        email, phone, role);
                User user = userService.addNewUser(newUser);
                //Adds activation code to be sent out to user.
                Authentication authentication = Builder.buildActivationAuthentication(user.getRegistrationNumber());
                authenticationService.addAuthentication(authentication);

                return APIHelper.response(201, user);
            }

        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
