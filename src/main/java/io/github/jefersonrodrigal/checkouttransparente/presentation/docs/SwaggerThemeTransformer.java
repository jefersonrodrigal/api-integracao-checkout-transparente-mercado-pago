package io.github.jefersonrodrigal.checkouttransparente.presentation.docs;

import jakarta.servlet.http.HttpServletRequest;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.ui.SwaggerIndexPageTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.resource.ResourceTransformerChain;
import org.springframework.web.servlet.resource.TransformedResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Personaliza a página do Swagger UI: título da aba, idioma e a folha de estilo do tema
 * (static/swagger-theme.css). Mantém o comportamento padrão do springdoc (que também ajusta o
 * swagger-initializer.js com a configuração do application.yaml); por ser um bean deste tipo, substitui o padrão.
 */
@Component
public class SwaggerThemeTransformer extends SwaggerIndexPageTransformer {

    /** Com entidades HTML: a página é servida sem charset no Content-Type, então o título fica só em ASCII. */
    static final String PAGE_TITLE = "Mercado Pago API &middot; Documenta&ccedil;&atilde;o";
    /** Servido por static/swagger-theme.css na raiz da aplicação (o Swagger UI fica sob /api/v1/swagger-ui). */
    static final String THEME_PATH = "/swagger-theme.css";

    public SwaggerThemeTransformer(SwaggerUiConfigProperties swaggerUiConfig, SwaggerUiOAuthProperties swaggerUiOAuthProperties,
                                   SwaggerWelcomeCommon swaggerWelcomeCommon, ObjectMapperProvider objectMapperProvider) {
        super(swaggerUiConfig, swaggerUiOAuthProperties, swaggerWelcomeCommon, objectMapperProvider);
    }

    @Override
    public Resource transform(HttpServletRequest request, Resource resource, ResourceTransformerChain chain)
            throws IOException {
        Resource transformed = super.transform(request, resource, chain);
        if (!"index.html".equals(resource.getFilename())) {
            return transformed;
        }
        String html = transformed.getContentAsString(StandardCharsets.UTF_8);
        return new TransformedResource(resource, customize(html, request.getContextPath()).getBytes(StandardCharsets.UTF_8));
    }

    static String customize(String html, String contextPath) {
        String themeLink = "<link rel=\"stylesheet\" type=\"text/css\" href=\"" + contextPath + THEME_PATH + "\" />";
        return html
                .replaceFirst("<html lang=\"en\">", "<html lang=\"pt-BR\">")
                .replaceFirst("<title>[^<]*</title>", "<title>" + PAGE_TITLE + "</title>")
                .replaceFirst("</head>", "  " + themeLink + "\n  </head>");
    }
}
