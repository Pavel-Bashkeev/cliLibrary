package ru.bashkeev;

import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class LibraryApplication {
    public static void main(String[] args) {
        boolean                  isCliMode = isCliMode(args);
        SpringApplicationBuilder builder   = new SpringApplicationBuilder(LibraryApplication.class);

        if (isCliMode) {
            builder.web(WebApplicationType.NONE)
                    .bannerMode(Banner.Mode.OFF)
                    .profiles("cli")
                    .run(args);
        } else {
            builder.profiles("web")
                    .run(args);
        }
    }

    private static boolean isCliMode(String[] args) {
        if (args.length > 0 && "cli".equals(args[0])) {
            return true;
        }

        String profiles = System.getProperty("spring.profiles.active");
        if (profiles != null && profiles.contains("cli")) {
            return true;
        }

        String envProfiles = System.getenv("SPRING_PROFILES_ACTIVE");
        return envProfiles != null && envProfiles.contains("cli");
    }
}