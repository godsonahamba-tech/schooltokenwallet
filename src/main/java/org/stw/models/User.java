package org.stw.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@Getter
@Setter
@NoArgsConstructor
@DynamoDbBean
public class User {
    private String firstName;
    private String middleName;
    private String lastName;
    private String registrationNumber;
    private String passKey;
    private String email;
    private String phone;
    private String role;
    private Wallet wallet;
    private boolean active;

    @DynamoDbPartitionKey
    public String getRegistrationNumber() {
        return registrationNumber;
    }
}
