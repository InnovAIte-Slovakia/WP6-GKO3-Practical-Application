package com.gratex.bl.controller;

import com.gratex.bl.config.EnvironmentProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.util.*;

@RestController
public class UiController {

    @Value("${security.ui.redirect.url:/ui/}")
    private String uiRedirect;

    @Value("${application.baseUrl:/}")
    private String baseUrl;

    @ResponseBody
    @GetMapping("/ui/")
    public void ui(HttpServletRequest req, HttpServletResponse res) throws Exception{
        res.sendRedirect("/sla"+uiRedirect);
    }

    @Autowired
    EnvironmentProperties environmentProperties;

    @ResponseBody
    @GetMapping("/app/ui-logout/")
    public void logout(HttpServletRequest req, HttpServletResponse res) throws Exception{

        Properties props = environmentProperties.properties("spring.security.oauth2.client.provider");
        for(Map.Entry<Object, Object> e : props.entrySet()){
            String key = String.valueOf(e.getKey());
            if(key.endsWith("jwk-set-uri") || key.endsWith("token-uri") || key.endsWith("authorization-uri") || key.endsWith("user-info-uri")){
                String val = String.valueOf(e.getValue());
                int si = val.indexOf('/', 9);
                if(si != -1) {
                    int rs = val.indexOf("/auth/realms/", si);
                    if(rs != -1) {
                        int re = val.indexOf("/protocol/openid-connect/", rs);
                        if(re != -1) {
                            String logoutUri = URLEncoder.encode(baseUrl+"/svc/logout", "UTF-8");

                            String uri = val.substring(0, si) + "/auth/realms/" + val.substring(rs + 14, re) + "/protocol/openid-connect/logout?redirect_uri="+logoutUri;
                            res.sendRedirect(uri);
                            return;
                        }
                    }
                }

            }
        }
        res.sendRedirect("/sla"+uiRedirect);
    }

}
