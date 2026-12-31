package org.stw.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@DynamoDbBean
public class Transaction {
    private String transactionId;
    private String transactionType;
    private String fromWallet;
    private String toWallet;
    private double value;
    private String status;
    private String transactionTime;

    @DynamoDbPartitionKey
    public String getTransactionId() {
        return transactionId;
    }
}
