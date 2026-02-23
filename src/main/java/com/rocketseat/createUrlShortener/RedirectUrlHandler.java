package com.rocketseat.createUrlShortener;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.InputStream;
import java.util.Map;

public class RedirectUrlHandler implements RequestHandler<Map<String, Object>, Map<String, Object>> {

    private final S3Client s3Client = S3Client.builder().build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map<String, Object> handleRequest(Map<String, Object> input, Context context) {

        String path = input.get("rawPath").toString();
        String shortUrlCode = path.replace("/", "");

        if (shortUrlCode.isEmpty()) {
            return Map.of(
                    "statusCode", 400,
                    "body", "Invalid short URL"
            );
        }

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket("url-shortener-storage-nfl")
                .key(shortUrlCode + ".json")
                .build();

        UrlData urlData;

        try (InputStream inputStream = s3Client.getObject(request)) {
            urlData = objectMapper.readValue(inputStream, UrlData.class);
        } catch (Exception e) {
            return Map.of(
                    "statusCode", 404,
                    "body", "URL not found"
            );
        }

        if (System.currentTimeMillis() > urlData.getExpirationTime()) {
            return Map.of(
                    "statusCode", 410,
                    "body", "Link expired"
            );
        }

        return Map.of(
                "statusCode", 302,
                "headers", Map.of(
                        "Location", urlData.getOriginalUrl()
                )
        );
    }
}