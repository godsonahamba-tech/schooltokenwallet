package org.stw.api.transaction;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.transaction.TransactionService;
import org.stw.models.Constants;
import org.stw.models.Transaction;
import org.stw.services.transaction.TransactionServiceImpl;
import org.stw.services.user.UserServiceImpl;

public class APIGetTransaction implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final TransactionService transactionService;

    public APIGetTransaction() {
        this(new TransactionServiceImpl());
    }

    public APIGetTransaction(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            Transaction transaction = transactionService.getTransaction(APIHelper.string(body, "transactionId"));

            if(transaction != null && canViewTransaction(transaction, APIHelper.getRole(requestEvent), APIHelper.getUserId(requestEvent))) {
                return APIHelper.response(201, transaction);
            } else {
                return APIHelper.response(404, "transaction not found");
            }
        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }

    private boolean canViewTransaction (Transaction transaction, String role, String userId) {
        if (role.equals(Constants.UserRoles.Admin)) {
            return true;
        }
        if (transaction.getFromWallet().equals(userId) || transaction.getToWallet().equals(userId)) {
            return true;
        }
        return false;
    }
}
