package org.stw.models;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Getter
@Setter
@DynamoDbBean
public class InProgress {
    private String walletId;
    private String transactionId;

    @DynamoDbPartitionKey
    public String getWalletId(){
        return walletId;
    }
}
