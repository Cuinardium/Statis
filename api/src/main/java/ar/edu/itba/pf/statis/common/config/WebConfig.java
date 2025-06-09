package ar.edu.itba.pf.statis.common.config;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserIdArgumentResolver;
import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserIdentityArgumentResolver;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final CurrentUserIdArgumentResolver currentUserIdArgumentResolver;
    private final CurrentUserIdentityArgumentResolver currentUserIdentityArgumentResolver;

    public WebConfig(
            CurrentUserIdArgumentResolver currentUserIdArgumentResolver,
            CurrentUserIdentityArgumentResolver currentUserIdentityArgumentResolver) {
        this.currentUserIdArgumentResolver = currentUserIdArgumentResolver;
        this.currentUserIdentityArgumentResolver = currentUserIdentityArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(currentUserIdArgumentResolver);
        resolvers.add(currentUserIdentityArgumentResolver);
    }
}
