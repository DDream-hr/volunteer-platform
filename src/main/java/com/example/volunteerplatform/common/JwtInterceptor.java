package com.example.volunteerplatform.common;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // 1. 只拦正常请求。ERROR 转发（比如 500 错误页）和静态资源不拦，否则真错误会被盖成 401
        if (request.getDispatcherType() != DispatcherType.REQUEST) {
            return true;
        }
        // 2. 不是 Controller 方法（静态资源、404）直接放行
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }
        // 3. CORS 预检请求不带 token，必须放行，否则以后接前端全挂
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // 4. 白名单：类或方法上有 @Public
        if (method.hasMethodAnnotation(Public.class)
                || method.getBeanType().isAnnotationPresent(Public.class)) {
            return true;
        }

        // 5. 剩下的全部要求 Bearer token
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(response, "未登录");
        }
        try {
            UserContext.set(jwtUtil.parse(header.substring(7)));
            return true;
        } catch (Exception e) {
            return reject(response, "登录已过期，请重新登录");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();   // 线程复用必须清理，否则会串号
    }

    private boolean reject(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + msg + "\"}");
        return false;
    }
}