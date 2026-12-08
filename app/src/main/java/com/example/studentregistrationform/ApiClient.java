
package com.example.studentregistrationform;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface ApiCallback {
        void onSuccess(String response);

        void onError(String error);
    }

    // GET request
    public static void get(String endpoint, ApiCallback callback) {

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(ApiConfig.BASE_URL + endpoint);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();

                InputStream inputStream =
                        responseCode >= 200 && responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                String response = readResponse(inputStream);

                if (responseCode >= 200 && responseCode < 300) {

                    mainHandler.post(() ->
                            callback.onSuccess(response)
                    );

                } else {

                    String error = "HTTP Error " + responseCode
                            + ": " + response;

                    mainHandler.post(() ->
                            callback.onError(error)
                    );
                }

            } catch (Exception e) {

                String error = e.getMessage() != null
                        ? e.getMessage()
                        : "Connection error.";

                mainHandler.post(() ->
                        callback.onError(error)
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // POST request for sending JSON data
    public static void post(
            String endpoint,
            JSONObject data,
            ApiCallback callback
    ) {

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(ApiConfig.BASE_URL + endpoint);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                byte[] requestData =
                        data.toString().getBytes(StandardCharsets.UTF_8);

                try (OutputStream outputStream =
                             connection.getOutputStream()) {

                    outputStream.write(requestData);
                    outputStream.flush();
                }

                int responseCode = connection.getResponseCode();

                InputStream inputStream =
                        responseCode >= 200 && responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                String response = readResponse(inputStream);

                if (responseCode >= 200 && responseCode < 300) {

                    mainHandler.post(() ->
                            callback.onSuccess(response)
                    );

                } else {

                    String error = "HTTP Error " + responseCode
                            + ": " + response;

                    mainHandler.post(() ->
                            callback.onError(error)
                    );
                }

            } catch (Exception e) {

                String error = e.getMessage() != null
                        ? e.getMessage()
                        : "Connection error.";

                mainHandler.post(() ->
                        callback.onError(error)
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // Read the response returned by PHP
    private static String readResponse(InputStream inputStream)
            throws Exception {

        if (inputStream == null) {
            return "";
        }

        StringBuilder response = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        return response.toString();
    }
}
