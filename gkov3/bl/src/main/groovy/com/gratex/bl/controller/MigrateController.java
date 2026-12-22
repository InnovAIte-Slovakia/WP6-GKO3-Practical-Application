package com.gratex.bl.controller;

import com.gratex.bl.interfaces.persistence.dms.DmsService;
import com.gratex.bl.interfaces.persistence.dms.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.OutputStream;
import java.util.Base64;
import java.util.Map;

@RestController
public class MigrateController {

    @Autowired
    private FileStorageService dms;

    @ResponseBody
    @PostMapping("/public/migrate/create/dms")
    public void create(@RequestBody Map f) throws Exception{
        dms.write(f.get("fileId").toString(), f.get("fileName").toString(), f.get("contentType").toString(), (OutputStream c) -> {
            var dt = Base64.getDecoder().decode(f.get("data").toString());
            try{
                c.write(dt);
            }catch(Exception e){
                throw new RuntimeException(e);
            }
        });
    }

}
