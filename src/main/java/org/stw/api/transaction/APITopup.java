package org.stw.api.transaction;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.transaction.TransactionService;
import org.stw.models.Transaction;
import org.stw.services.transaction.TransactionServiceImpl;

public class APITopup implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final TransactionService transactionService;

    public APITopup() {
        this(new TransactionServiceImpl());
    }

    public APITopup(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            Transaction transaction = transactionService.topUpTransaction(APIHelper.string(body, "toWallet"),
                    Double.parseDouble(APIHelper.string(body, "value")));

            return APIHelper.response(201, transaction);
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
