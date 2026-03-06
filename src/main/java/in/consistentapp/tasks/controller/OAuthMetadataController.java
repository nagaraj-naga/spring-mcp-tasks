package in.consistentapp.tasks.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Exposes OAuth2 Protected Resource Metadata per RFC 9728
 * Required by Claude.ai and ChatGPT MCP connectors to discover
 * the authorization server and required scopes.
 */
@RestController
public class OAuthMetadataController {

    @GetMapping("/.well-known/oauth-protected-resource")
    public Map<String, Object> oauthProtectedResource() {
        return Map.of(
            "resource",                  "https://tasks.app.consistentapp.in",
            "authorization_servers",     new String[]{"https://auth.consistentapp.in"},
            "scopes_supported",          new String[]{"openid", "tasks:read", "tasks:write"},
            "bearer_methods_supported",  new String[]{"header"}
        );
    }
}
