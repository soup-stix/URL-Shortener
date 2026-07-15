//package org.example.create.properties;
//
//import jakarta.annotation.PostConstruct;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//@Slf4j
//@Component
//public class DebugConfig {
//
//    @Value("${spring.data.mongodb.uri}")
//    private String mongoUri;
//
//    @PostConstruct
//    public void init() {
//        log.info("Mongo URI = {}", mongoUri);
//    }
//}