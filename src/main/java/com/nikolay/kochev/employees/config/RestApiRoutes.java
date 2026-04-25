package com.nikolay.kochev.employees.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RestApiRoutes {

    public static final String VERSION = "/api/v1";

    public static final String AUTH = VERSION + "/auth";
    public static final String LOGIN = AUTH + "/login";

    public static final String PAIRS = VERSION + "/pairs";
    public static final String PAIRS_BEST = PAIRS + "/best";

    public static final String FILES = VERSION + "/files";
    public static final String FILES_UPLOAD = FILES + "/upload";

}
