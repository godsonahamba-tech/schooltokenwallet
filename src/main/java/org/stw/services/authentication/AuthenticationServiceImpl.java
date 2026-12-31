package org.stw.services.authentication;

import org.stw.infra.caching.DynamoDbCache;
import org.stw.interfaces.authentication.AuthenticationService;
import org.stw.interfaces.caching.DbCache;
import org.stw.models.Authentication;
import org.stw.models.Constants;

import java.util.List;

public class AuthenticationServiceImpl implements AuthenticationService {
    private final DbCache dto;
    private final String authenticationT;

    public AuthenticationServiceImpl(){
        dto = new DynamoDbCache();
        authenticationT = Constants.DynamoTables.Authentications;
    }
    @Override
    public Authentication addAuthentication(Authentication authentication) {
        dto.storeObjectWithUniquePk(Authentication.class, authenticationT, authentication, authentication.getRegistrationNumber());
        return authentication;
    }

    @Override
    public Authentication getAuthentication(String registrationNumber) {
        return dto.getObject(registrationNumber, authenticationT, Authentication.class);
    }

    @Override
    public List<Authentication> getAuthentications() {
        return dto.getAllObjects(authenticationT, Authentication.class);
    }

    @Override
    public Authentication updateAuthentication(Authentication authentication) {
        dto.updateObject(Authentication.class, authenticationT, authentication);
        return authentication;
    }
}
