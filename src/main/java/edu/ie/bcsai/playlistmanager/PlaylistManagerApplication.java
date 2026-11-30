package edu.ie.bcsai.playlistmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the server. Starts Spring, the H2 database and the embedded Tomcat on port 8080.
 * @SpringBootApplication = configuration + auto-configuration + component scanning of this package
 * and all its sub-packages (song, playlist, common).
 */
@SpringBootApplication
public class PlaylistManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlaylistManagerApplication.class, args);
    }
}
