package my.com.heitech.health_app_raj.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {

    @Bean
    public ToolCallbackProvider healthAppToolProvider(PatientMcpTools patientMcpTools,
                                                      UserMcpTools userMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(patientMcpTools, userMcpTools)
                .build();
    }
}
