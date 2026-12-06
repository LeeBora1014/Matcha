package com.example.matcha.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Iterator;

@Log4j2
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        log.info(request.getHeader("x-requested-with"));
        if ("XMLHttpRequest".equals(request.getHeader("x-requested-with"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            response.sendRedirect("/login/login");
        }
        /*else if( request.getHeader()){

        }*/
        else {
            log.info("로그 로그 ");


            Enumeration<String> stringEnumeration = request.getHeaderNames();
            Iterator<String> stringIterator = stringEnumeration.asIterator();
            stringIterator.forEachRemaining(s ->  log.info(s) );

            response.sendRedirect("/");
        }




    }



}
