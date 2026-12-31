package org.stw.models;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Getter
@Setter
@DynamoDbBean
public class Wallet {
    private String walletId;
    private double balance;
    private double availableBalance;
}
