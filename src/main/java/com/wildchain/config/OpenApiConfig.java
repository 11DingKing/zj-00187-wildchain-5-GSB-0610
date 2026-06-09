package com.wildchain.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI wildchainOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("破坏生物多样性犯罪链条式办案系统 API")
                        .description("用于管理破坏生物多样性犯罪案件的全链条办案系统，包括案件登记、物种管理、人员管理、犯罪链条可视化、量刑建议、生态赔偿跟踪及统计分析功能。")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("WildChain Development Team")
                                .email("dev@wildchain.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
