package com.agent;

import com.agent.tools.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AgentApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
    }

    @Bean
    CommandLineRunner registerTools(ToolRegistry registry,
                                    InvoiceLookupTool invoice,
                                    PoLookupTool po,
                                    PolicyLookupTool policy,
                                    DraftEmailTool email) {
        return args -> {
            registry.register(invoice);
            registry.register(po);
            registry.register(policy);
            registry.register(email);
        };
    }
}