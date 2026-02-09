package com.bigbasket.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {

    @Autowired
    private JwtUtil jwtUtil;

    public Integer getUserIdFromRequest(
            HttpServletRequest request){

        String header =
                request.getHeader("Authorization");

        if(header == null ||
                !header.startsWith("Bearer ")){

            throw new RuntimeException("Token Missing");
        }

        String token = header.substring(7);

        return jwtUtil.extractUserId(token);
    }
}

