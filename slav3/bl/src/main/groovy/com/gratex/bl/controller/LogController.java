package com.gratex.bl.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


import java.io.File;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.util.Map;

//@Controller
//@RequestMapping("/public/debug")
public class LogController {

//    @GetMapping("/stackTrace")
    public void stackTrace(HttpServletResponse res) throws Exception{
        try(PrintWriter w = res.getWriter()){
            for(Map.Entry<Thread, StackTraceElement[]>  e : Thread.getAllStackTraces().entrySet()){
                w.println(e.getKey().getName());
                for(StackTraceElement x : e.getValue()){
                    w.println("\t"+x.toString());
                }
                w.println();
            }
        }
    }

//    @GetMapping("/log")
    public void log(HttpServletResponse res) throws Exception{
        res.setCharacterEncoding("UTF-8");
        res.setHeader("Content-Type", "text/plain; charset=UTF-8");
        String uh = System.getProperty("user.home");
        if(uh != null){
            File f = new File(uh, "logs/bl.log");
            if(f.isFile()){
                try(FileInputStream in = new FileInputStream(f)) {
                    IOUtils.copy(in, res.getOutputStream());
                }
            }
        }
    }

}