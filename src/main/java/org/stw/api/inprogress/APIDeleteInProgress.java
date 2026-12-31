package org.stw.api.inprogress;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.inprogress.InProgressService;
import org.stw.models.InProgress;
import org.stw.services.inprogress.InProgressServiceImpl;

public class APIDeleteInProgress implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final InProgressService inProgressService;

    public APIDeleteInProgress() {
        this(new InProgressServiceImpl());
    }

    public APIDeleteInProgress(InProgressService inProgressService) {
        this.inProgressService = inProgressService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            inProgressService.deleteInProgress(APIHelper.string(body, "walletId"));

            return APIHelper.response(201, true);
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
