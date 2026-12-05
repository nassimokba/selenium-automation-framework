package com.nassimokba.webdriver.bidi;

import lombok.Getter;

import java.time.Instant;

@Getter
public class NetworkError {
    private final Instant timestamp;
    private final String method;
    private final String url;
    private final long status;

    public NetworkError(Instant timestamp, String method, String url, long status) {
        this.timestamp = timestamp;
        this.method = method;
        this.url = url;
        this.status = status;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder()
                .append("Timestamp: ").append(timestamp).append(System.lineSeparator())
                .append("Method: ").append(method).append(System.lineSeparator())
                .append("URL: ").append(url).append(System.lineSeparator())
                .append("Status: ").append(status).append(System.lineSeparator());

        return sb.append("-".repeat(60)).toString();
    }
}