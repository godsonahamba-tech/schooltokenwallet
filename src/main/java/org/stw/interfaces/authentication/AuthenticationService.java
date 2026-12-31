package org.stw.interfaces.authentication;

import org.stw.models.Authentication;

import java.util.List;

public interface AuthenticationService {
    Authentication addAuthentication(Authentication authentication);
    Authentication getAuthentication(String registrationNumber);
    List<Authentication> getAuthentications();
    Authentication updateAuthentication(Authentication authentication);
}
