package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.beans.factory.annotation.Value;

@SpringBootApplication
public class Demo1Application {

    @Value("${server.port:8080}")
    private String port;

    public static void main(String[] args) {
        SpringApplication.run(Demo1Application.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String url = "http://localhost:" + port;
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                    🚀 СЕРВЕР ЗАПУЩЕН 🚀                   ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  URL: " + String.format("%-50s", url) + "║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  API Endpoints:                                            ║");
        System.out.println("║  • GET    " + String.format("%-50s", url + "/categories") + "║");
        System.out.println("║  • POST   " + String.format("%-50s", url + "/categories") + "║");
        System.out.println("║  • GET    " + String.format("%-50s", url + "/products") + "║");
        System.out.println("║  • POST   " + String.format("%-50s", url + "/products") + "║");
        System.out.println("║  • GET    " + String.format("%-50s", url + "/carts/{id}") + "║");
        System.out.println("║  • POST   " + String.format("%-50s", url + "/orders") + "║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("\n");
    }

}
