package br.com.ucsal.monitoria.estruturaacademica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class MsEstruturaAcademicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsEstruturaAcademicaApplication.class, args);
    }
}
