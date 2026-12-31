package org.stw.api.transaction;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.stw.api.APIHelper;
import org.stw.interfaces.transaction.TransactionService;
import org.stw.models.Constants;
import org.stw.models.TransactionDetail;
import org.stw.services.transaction.TransactionServiceImpl;

import java.util.List;

public class APIGetTransactionDetails implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private final TransactionService transactionService;

    public APIGetTransactionDetails() {
        this(new TransactionServiceImpl());
    }

    public APIGetTransactionDetails(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        try {
            JsonNode body = APIHelper.readBody(requestEvent);
            String walletId = null;
            if(!APIHelper.getRole(requestEvent).equals(Constants.UserRoles.Admin)) {
                walletId = APIHelper.getUserId(requestEvent);
            } else {
                if(body.hasNonNull("walletId")) {
                    walletId = APIHelper.string(body, "walletId");
                } else {
                    walletId = APIHelper.getUserId(requestEvent);
                }
            }
            if(body.hasNonNull("transactionId")) {
                String transactionId = APIHelper.string(body, "transactionId");
                List<TransactionDetail> transactions = transactionService.getWalletTransactions(walletId, transactionId);
                return APIHelper.response(201, transactions);
            }
            List<TransactionDetail> transactions = transactionService.getWalletTransactions(walletId);
            return APIHelper.response(201, transactions);


        } catch (RuntimeException e) {
            return APIHelper.failure(e, context);
        }
    }
}
