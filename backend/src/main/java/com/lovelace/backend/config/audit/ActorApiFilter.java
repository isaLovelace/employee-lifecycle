package com.lovelace.backend.config.audit;

import jakarta.servlet.*;

import java.io.IOException;

public class ActorApiFilter implements Filter {
    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {
        try {
            ActorContextHolder.setActor("USER");
            chain.doFilter(request, response);
        } finally {
            ActorContextHolder.clear();
        }
    }
}
