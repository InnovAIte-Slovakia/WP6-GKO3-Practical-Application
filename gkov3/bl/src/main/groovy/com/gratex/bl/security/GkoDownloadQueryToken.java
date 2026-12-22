package com.gratex.bl.security;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.gratex.bl.config.QueryTokenUrls;
import com.gratex.rqlAntlr.model.Perdicate;
import com.gratex.rqlAntlr.xpath.XRql;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.binary.Base32;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class GkoDownloadQueryToken implements QueryTokenUrls , InitializingBean {
    private static final Logger log = LoggerFactory.getLogger(GkoDownloadQueryToken.class);

    @Value("${query.token:}")
    private String queryToken;

    private static final Cache<UUID, String> cache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    public void put(UUID uuid, String token) {
        cache.put(uuid, token);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if(queryToken == null || queryToken.trim().isEmpty()){
            queryToken = RandomStringUtils.secureStrong().nextAlphanumeric(10);
        }
    }

    public SecretKeySpec keySpec() throws Exception {
        byte[] key = queryToken.getBytes(StandardCharsets.UTF_8);
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        key = sha.digest(key);
        key = Arrays.copyOf(key, 16);
        return new SecretKeySpec(key, "AES");
    }

    @Override
    public boolean match(HttpServletRequest request) {
        String q = request.getQueryString();
        if(q == null || q.trim().isEmpty()){
            return false;
        }
        String uri = request.getRequestURI();

        if(uri != null){
            if(uri.endsWith("/content") || uri.endsWith("/content/download")){
                return uri.contains("/dms/document/");
            }else if(uri.endsWith("/export/xlsx/") || uri.endsWith("/export/csv/")){
                return true;
            }
        }

        return false;
    }

    @Override
    public String token(String id) {
        if(id == null || id.isEmpty()){
            return null;
        }

        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec());

            if(id.endsWith("&continue")) {
                id = id.substring(0, id.length() - "&continue".length());
            }

            var traverse = new XRql(id).parse();
            if(traverse == null) return null;

            var b32 = Perdicate.valueOf(traverse, "eq", "token");
            if(b32 == null) return null;

            var t = Base64.getUrlDecoder().decode( b32.replace("~", "=") );
            var b = cipher.doFinal( t );

            var din = new DataInputStream(new ByteArrayInputStream(b));
            long time = din.readLong();
            if(System.currentTimeMillis() + (5 * 1000 * 60) < time ){
                throw new RuntimeException("Token expired");
            }

            long mb = din.readLong();
            long lb = din.readLong();

            var uuid = new UUID(mb, lb);

            var r = cache.getIfPresent(uuid);
            if (r == null){
                throw new RuntimeException("Token not found");
            }

            return r;
        }catch (Exception e){
            log.error("Error while decrypting token", e);
            return "";
        }
    }
}
