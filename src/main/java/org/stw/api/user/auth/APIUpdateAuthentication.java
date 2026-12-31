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
import org.stw.utils.Builder;

import java.util.List;

public class APIUpdateAuthentication implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final AuthenticationService authenticationService;

    public APIUpdateAuthentication() {
        this(new AuthenticationServiceImpl());
    }

    public APIUpdateAuthentication(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            if(body.hasNonNull("registrationNumber")) {
                String registrationNumber = APIHelper.string(body, "registrationNumber");
                Authentication authentication = Builder.buildActivationAuthentication(registrationNumber);
                authenticationService.updateAuthentication(authentication);
                return APIHelper.response(201, authentication);
            }
            return APIHelper.response(500, "Registration Number must be provided");
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
