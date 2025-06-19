package ar.edu.itba.pf.statis.testsupport.util;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import no.nav.security.mock.oauth2.MockOAuth2Server;

@Component
public class TokenHelper {

    private final MockOAuth2Server mockOAuth2Server;

    @Autowired
    public TokenHelper(MockOAuth2Server mockOAuth2Server) {
        this.mockOAuth2Server = mockOAuth2Server;
    }

    public String issueIdToken(String sub, String email, boolean emailVerified) {
        return mockOAuth2Server
                .issueToken(
                        "default",
                        sub,
                        "client",
                        Map.of(
                                "email", email,
                                "email_verified", emailVerified))
                .serialize();
    }

    public String issueIdToken(String sub, String email) {
        return issueIdToken(sub, email, true);
    }

    public String issueAccessToken(String sub) {
        return mockOAuth2Server
                .issueToken(
                        "default",
                        sub,
                        "client")
                .serialize();
    }
}
