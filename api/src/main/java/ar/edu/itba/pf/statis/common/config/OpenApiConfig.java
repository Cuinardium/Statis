package ar.edu.itba.pf.statis.common.config;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@OpenAPIDefinition(info = @Info(title = "Statis Api", version = "v1"))
@SecurityScheme(
    name = "accessTokenAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "JWT access token issued by the auth server. Use this for standard API authentication."
)
@SecurityScheme(
    name = "idTokenAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "JWT ID token, used for initial user registration to verify identity and email."
)
@Configuration
public class OpenApiConfig {

    public static final List<String> SUPPORTED_MEDIA_TYPES = List.of("application/json", "application/yaml");

    private static void addSupportedMediaTypes(Content content, Schema<?> schema) {
        for (var mediaType : SUPPORTED_MEDIA_TYPES) {
            content.addMediaType(mediaType, new MediaType().schema(schema));
        }
    }

    @Bean
    public OpenApiCustomizer globalResponseCustomizer() {
        return openApi -> {
            for (var pathItem : openApi.getPaths().values()) {
                for (var operation : pathItem.readOperations()) {
                    ApiResponses responses = operation.getResponses();
                    if (!responses.containsKey("401")) {
                        responses.addApiResponse(
                                "401",
                                new ApiResponse().description("Unauthorized - JWT required"));
                    }
                }
            }
        };
    }

    @Bean
    public OpenApiCustomizer globalErrorResponsesCustomizer() {
        return openApi -> {
            Schema<?> errorSchema = new Schema<>().$ref("#/components/schemas/ErrorDto");

            for (var pathItem : openApi.getPaths().values()) {
                for (var operation : pathItem.readOperations()) {
                    ApiResponses responses = operation.getResponses();
                    for (var response : responses.entrySet()) {
                        if (response.getKey().startsWith("4") && !response.getKey().equals("401")) {
                            Content content = new Content();
                            addSupportedMediaTypes(content, errorSchema);
                            response.getValue().content(content);
                        }
                    }
                }
            }
        };
    }

    @Bean
    public OpenApiCustomizer errorDtoSchemaCustomizer() {
        return openApi -> {
            if (openApi.getComponents() != null
                    && openApi.getComponents().getSchemas() != null
                    && !openApi.getComponents().getSchemas().containsKey("ErrorDto")) {

                Schema<?> schema = ModelConverters.getInstance().read(ErrorDto.class).get("ErrorDto");
                openApi.getComponents().addSchemas("ErrorDto", schema);
            }
        };
    }

    @Bean
    public OpenApiCustomizer addJsonAndYamlIfWildcard() {
        return openApi -> {
            for (var pathItem : openApi.getPaths().values()) {
                for (var operation : pathItem.readOperations()) {
                    for (var response : operation.getResponses().values()) {
                        var content = response.getContent();
                        if (content != null && content.size() == 1 && content.containsKey("*/*")) {
                            var schema = content.get("*/*").getSchema();
                            content.remove("*/*");
                            addSupportedMediaTypes(content, schema);
                        }
                    }
                }
            }
        };
    }

    @Bean
    public OpenApiCustomizer addJsonAndYamlToRequestBody() {
        return openApi -> {
            for (var pathItem : openApi.getPaths().values()) {
                for (var operation : pathItem.readOperations()) {
                    var requestBody = operation.getRequestBody();
                    if (requestBody != null) {
                        var content = requestBody.getContent();
                        if (content != null) {
                            if (content.size() == 1 && content.containsKey("*/*")) {
                                var schema = content.get("*/*").getSchema();
                                content.remove("*/*");
                                addSupportedMediaTypes(content, schema);
                            } else {
                                for (var mediaType : SUPPORTED_MEDIA_TYPES) {
                                    if (content.containsKey("application/json")
                                            && !content.containsKey(mediaType)) {
                                        var schema = content.get("application/json").getSchema();
                                        content.addMediaType(
                                                mediaType, new MediaType().schema(schema));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        };
    }
}
