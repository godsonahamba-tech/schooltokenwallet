package org.stw.api.auth;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayCustomAuthorizerEvent;
import com.amazonaws.services.lambda.runtime.events.IamPolicyResponse;
import io.jsonwebtoken.Claims;
import org.stw.utils.JwtUtil;

import java.util.Collections;
import java.util.Map;
import java.util.List;

public class JwtAuthorizerHandler implements RequestHandler<APIGatewayCustomAuthorizerEvent, IamPolicyResponse> {

    @Override
    public IamPolicyResponse handleRequest(APIGatewayCustomAuthorizerEvent event, Context context) {
        String authHeader = event.getAuthorizationToken(); // Format: "Bearer <token>"
        String methodArn = event.getMethodArn();

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return generatePolicy("anonymous", IamPolicyResponse.DENY, methodArn, null);
        }

        try {
            String token = authHeader.substring(7);
            Claims claims = JwtUtil.validateToken(token);
            String userId = claims.getSubject();
            String role = claims.get("role", String.class);

            // Enforce role rules by endpoint
            if (!isRoleAllowed(methodArn, role)) {
                context.getLogger().log("DENY: Role '" + role + "' is not permitted on " + methodArn);
                return generatePolicy("anonymous", IamPolicyResponse.DENY, methodArn, null);
            }

            Map<String, Object> ctx = Map.of("userId", userId);
            return generatePolicy(userId, IamPolicyResponse.ALLOW, methodArn, ctx);
        } catch (Exception e) {
            return generatePolicy("unauthorized", IamPolicyResponse.DENY, methodArn, null);
        }
    }

    private IamPolicyResponse generatePolicy(String principalId, String effect, String resource, Map<String, Object> context) {
        IamPolicyResponse.Statement statement = IamPolicyResponse.Statement.builder()
                .withAction("execute-api:Invoke")
                .withEffect(effect)
                .withResource(Collections.singletonList(resource))
                .build();

        IamPolicyResponse.PolicyDocument policyDoc = IamPolicyResponse.PolicyDocument.builder()
                .withVersion("2012-10-17")
                .withStatement(Collections.singletonList(statement))
                .build();

        return IamPolicyResponse.builder()
                .withPrincipalId(principalId)
                .withPolicyDocument(policyDoc)
                .withContext(context)
                .build();
    }

    private boolean isRoleAllowed(String methodArn, String role) {
        if (role == null) return false;
        if (methodArn.contains("/admin/")) {
            return role.equals("Admin");
        }
        return true;
    }
}

