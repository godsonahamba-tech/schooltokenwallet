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

import java.util.List;

public class APIGetInProgress implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final InProgressService inProgressService;

    public APIGetInProgress() {
        this(new InProgressServiceImpl());
    }

    public APIGetInProgress(InProgressService inProgressService) {
        this.inProgressService = inProgressService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            if (body.hasNonNull("walletId")) {
                String walletId = APIHelper.string(body, "walletId");
                InProgress inProgress = inProgressService.getInProgress(walletId);
                return APIHelper.response(201, inProgress);
            }
            List<InProgress> inProgress = inProgressService.getAllInProgress();
            return APIHelper.response(201, inProgress);

        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
