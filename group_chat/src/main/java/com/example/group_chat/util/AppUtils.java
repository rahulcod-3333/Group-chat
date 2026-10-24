package com.example.group_chat.util;

import com.example.group_chat.user.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AppUtils { // final so noone can extends it
    private AppUtils(){

    }
    public static User getCurrentUsr(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if( authentication == null || !authentication.isAuthenticated() ||
            !(authentication.getPrincipal() instanceof User user)
        ){
            throw new IllegalStateException("no authenticated user is available");
        }
        return user;
    }
}
