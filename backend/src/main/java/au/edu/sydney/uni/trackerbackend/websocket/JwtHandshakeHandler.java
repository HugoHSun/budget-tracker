package au.edu.sydney.uni.trackerbackend.websocket;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import java.util.Map;
import java.security.Principal;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import au.edu.sydney.uni.trackerbackend.security.JwtService;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class JwtHandshakeHandler extends DefaultHandshakeHandler {

    private final JwtService jwtService;

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        System.out.println("Handshake URI = " + request.getURI());
        System.out.println("Headers = " + request.getHeaders());

        URI uri = request.getURI();
        String query = uri.getQuery();
        String token = null;

        if (query != null) {
            for (String param: query.split("&")) {
                String [] parts = param.split("=");
                if (parts.length == 2 && parts[0].equals("token")) {
                    token = parts[1];
                }
            }
        }

        if (token == null || !jwtService.validateAccess(token)) {
            return null;
        }
        long userId = jwtService.extractUserId(token);
        System.out.println("WS Handshake: assigning Principal userId=" + userId);
        return () -> String.valueOf(userId);
    }
}
