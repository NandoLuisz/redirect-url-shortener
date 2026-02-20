package com.rocketseat.createUrlShortener;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.InputStream;
import java.util.Map;

public class Main implements RequestHandler<Map<String, Object>, Map<String, String>> {

    private final S3Client s3CLient = S3Client.builder().build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map<String, String> handleRequest(Map<String, Object> input, Context context) {
        String pathParameters = input.get("rawPath").toString();
        String shortUrlCode = pathParameters.replace("/", "");

        if(shortUrlCode.isEmpty()) {
            throw new IllegalArgumentException("Parameter shortUrlCode is null or empty");
        }

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket("url-shortener-nfl")
                .key(shortUrlCode + ".json")
                .build();

        InputStream inputStream;

        try{
            inputStream = s3CLient.getObject(getObjectRequest);
        }catch(Exception exception){
            throw new RuntimeException("Error fetting URL data from S3: " + exception.getMessage(), exception);
        }

        UrlData urlData = new UrlData();

        return Map.of();
    }
}