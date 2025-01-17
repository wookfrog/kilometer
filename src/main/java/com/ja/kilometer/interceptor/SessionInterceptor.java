package com.ja.kilometer.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SessionInterceptor implements HandlerInterceptor{
    @Override
    public boolean preHandle(
        HttpServletRequest request,//request 객체에 session 들어있음
        HttpServletResponse response,
        Object handler)throws Exception {
            //controller실행전 필터 ex)로그인안하고 링크로 수정페이지
            if(request.getSession().getAttribute("parentUser") == null){
                response.sendRedirect("/moms/loginPage");
                return false;
            }

            // System.out.println("인터셉터 실행됨");
            //true 면 실행 
        return true;
    }

}

