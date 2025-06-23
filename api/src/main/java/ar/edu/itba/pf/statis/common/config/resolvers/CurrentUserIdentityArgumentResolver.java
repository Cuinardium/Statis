package ar.edu.itba.pf.statis.common.config.resolvers;


import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import ar.edu.itba.pf.statis.user.dto.UserIdentity;
import ar.edu.itba.pf.statis.user.exception.InvalidIdTokenException;
import ar.edu.itba.pf.statis.user.exception.UserNotVerifiedException;

@Component
public class CurrentUserIdentityArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUserIdentity.class)
               && parameter.getParameterType().equals(UserIdentity.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        Authentication authentication = (Authentication) webRequest.getUserPrincipal();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new InvalidIdTokenException();
        }

        String sub = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        Boolean emailVerified = jwt.getClaim("email_verified");

        if (sub == null || sub.isBlank() || email == null || email.isBlank() || emailVerified == null) {
            throw new InvalidIdTokenException();
        }

        // if (!emailVerified) {
        //     throw new UserNotVerifiedException(email);
        // }

        return new UserIdentity(sub, email);
    }
}
