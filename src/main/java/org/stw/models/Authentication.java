package org.stw.models;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Getter
@Setter
@DynamoDbBean
public class Authentication {
    private String registrationNumber;
    private String activationCode;
    private String sessionId;
    private String otp;
    private String expiry;

    @DynamoDbPartitionKey
    public String getRegistrationNumber(){
        return registrationNumber;
    }
}
