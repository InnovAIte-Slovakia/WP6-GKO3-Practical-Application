package com.gratex.bl.security;

import com.gratex.bl.context.LoginMapper;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class GkoLoginMapper implements LoginMapper, CoreAuthSuccessListener {

    @Override
    public String mapLogin(String login) {
        if (login != null && login.contains("@example.com")) {
            return login.replace("@example.com", "");
        }
        return login;
    }

    @Override
    public String getUserNameAttribute() {
        return "preferred_username";
    }

    @Override
    public void onApplicationEvent(Authentication event) {
    }

}