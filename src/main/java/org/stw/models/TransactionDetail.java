package org.stw.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@DynamoDbBean
public class TransactionDetail {
    private String transactionId;
    private String walletId;
    private String type;
    private double value;
    private double balance;
    private String transactionTime;

    @DynamoDbPartitionKey
    public String getWalletId(){
        return walletId;
    }

    @DynamoDbSortKey
    public String getTransactionId(){
        return transactionId;
    }

}
