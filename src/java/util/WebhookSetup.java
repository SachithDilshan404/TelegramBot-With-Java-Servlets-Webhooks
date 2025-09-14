package util;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;
import java.io.BufferedReader;

/**
 *
 * @author Sachith Dilshan
 */
public class WebhookSetup {
    private static final String BOT_TOKEN = ConfigLoader.getTelegramBotToken(); 
    private static final String TELEGRAM_API_URL = "https://api.telegram.org/bot" + BOT_TOKEN + "/";
    private static final Gson gson = new Gson();
    
    public static void setWebhook(String webhookUrl) {
        try {
            URL url = new URL(TELEGRAM_API_URL + "setWebhook");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            // Create webhook payload using Gson
            WebhookPayload payload = new WebhookPayload(webhookUrl);
            String jsonPayload = gson.toJson(payload);
            
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            int responseCode = conn.getResponseCode();
            System.out.println("Webhook setup response code: " + responseCode);
            
            if (responseCode == 200) {
                System.out.println("Webhook successfully set to: " + webhookUrl);
            } else {
                System.err.println("Failed to set webhook. Response code: " + responseCode);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void deleteWebhook() {
        try {
            URL url = new URL(TELEGRAM_API_URL + "deleteWebhook");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            int responseCode = conn.getResponseCode();
            System.out.println("Delete webhook response code: " + responseCode);
            
            if (responseCode == 200) {
                System.out.println("Webhook successfully deleted");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void getWebhookInfo() {
        try {
            URL url = new URL(TELEGRAM_API_URL + "getWebhookInfo");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            int responseCode = conn.getResponseCode();
            System.out.println("Get webhook info response code: " + responseCode);
            
            if (responseCode == 200) {
                // Read the response
                StringBuilder response = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                }
                System.out.println("Current webhook info: " + response.toString());
            } else {
                System.err.println("Failed to get webhook info. Response code: " + responseCode);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Run this method ONCE after deploying your servlet
    public static void main(String[] args) {
        // Replace with your actual webhook URL
        String WEBHOOK_URL =  ConfigLoader.getwebhookurl();
        
        System.out.println("Setting up webhook...");
        setWebhook(WEBHOOK_URL);
        
        // Also get webhook info to verify it's configured correctly
        System.out.println("\nVerifying webhook configuration:");
        getWebhookInfo();
        
        // Uncomment below to delete webhook if needed
        // deleteWebhook();
    }
    
    // Inner class for webhook payload structure
    private static class WebhookPayload {
        private String url;
        
        public WebhookPayload(String url) {
            this.url = url;
        }
        
        // Getter (required for Gson serialization)
        public String getUrl() { return url; }
    }
}
