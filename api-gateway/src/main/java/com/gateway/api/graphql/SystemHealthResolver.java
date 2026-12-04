
package com.gateway.api.graphql;

import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class SystemHealthResolver {

    @QueryMapping
    public Map<String, String> systemHealth() {

        return Map.of(
                "gatewayStatus", "UP",
                "modelRouterStatus", "UNKNOWN"
        );
    }
}
