package com.gratex.bl.security;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.binary.Base32;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Base64;
import java.util.Map;

@RestController
public class GkoQueryTokenController {

    @Autowired
    GkoDownloadQueryToken gkoDownloadQueryToken;

    @ResponseBody
    @GetMapping("/token/generate/")
    public Map<String, String> generate(HttpServletRequest request) throws Exception{
        long time = System.currentTimeMillis();
        var uuid = java.util.UUID.randomUUID();

        var auth = request.getHeader("authorization");
        if(auth == null){
            throw new Exception("Authorization header is missing");
        }

        String jwt = auth.split(" ")[1];

        gkoDownloadQueryToken.put(uuid, jwt);

        var out = new ByteArrayOutputStream();
        try(DataOutputStream o = new DataOutputStream(out)) {
            o.writeLong(time);
            o.writeLong(uuid.getMostSignificantBits());
            o.writeLong(uuid.getLeastSignificantBits());
        }
        var a = out.toByteArray();

        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, gkoDownloadQueryToken.keySpec());

        var b = cipher.doFinal(a);

        var token = Base64.getUrlEncoder().encodeToString(b);
        return Map.of("token", token.replace("=", "~"));
    }

}
