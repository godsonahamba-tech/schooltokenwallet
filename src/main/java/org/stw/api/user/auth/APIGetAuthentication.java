package org.stw.api.user.auth;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.authentication.AuthenticationService;
import org.stw.models.Authentication;
import org.stw.services.authentication.AuthenticationServiceImpl;

import java.util.List;

public class APIGetAuthentication implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final AuthenticationService authenticationService;

    public APIGetAuthentication() {
        this(new AuthenticationServiceImpl());
    }

    public APIGetAuthentication(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            if(body.hasNonNull("registrationNumber")) {
                String registrationNumber = APIHelper.string(body, "registrationNumber");
                Authentication authentication = authenticationService.getAuthentication(registrationNumber);
                return APIHelper.response(201, authentication);
            }


            List<Authentication> authentications = authenticationService.getAuthentications();

            return APIHelper.response(201, authentications);
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }

}
