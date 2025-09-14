import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import util.ConfigLoader;

@WebServlet("/telegram-webhook")
public class TelegramBotServlet extends HttpServlet {
    
    private static final String BOT_TOKEN = ConfigLoader.getTelegramBotToken(); 
    private static final String TELEGRAM_API_URL = "https://api.telegram.org/bot" + BOT_TOKEN + "/";
    private final Gson gson = new Gson();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Read the incoming webhook data
        StringBuilder jsonString = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                jsonString.append(line);
            }
        }
        
        try {
            // Parse JSON using Gson
            JsonObject update = JsonParser.parseString(jsonString.toString()).getAsJsonObject();
            
            // Check if it's a message update
            if (update.has("message")) {
                JsonObject message = update.getAsJsonObject("message");
                
                long chatId = message.getAsJsonObject("chat").get("id").getAsLong();
                String text = message.has("text") ? message.get("text").getAsString() : "";
                String firstName = message.getAsJsonObject("from").has("first_name") 
                    ? message.getAsJsonObject("from").get("first_name").getAsString() : "User";
                
                // Process the message and send response
                processMessage(chatId, text, firstName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Respond with 200 OK to Telegram
        response.setStatus(HttpServletResponse.SC_OK);
    }
    
    private void processMessage(long chatId, String text, String firstName) {
        String responseText;
        
        // Simple command handling
        switch (text.toLowerCase()) {
            case "/start":
                responseText = "Hello " + firstName + "! Welcome to the bot. Type /help for available commands.";
                break;
            case "/help":
                responseText = "Available commands:\n/start - Start the bot\n/help - Show this help\n/time - Get current time\n/info - Bot information";
                break;
            case "/time":
                responseText = "Current time: " + new java.util.Date().toString();
                break;
            case "/info":
                responseText = "I'm a Telegram bot built with Java Servlets and Gson! 🤖";
                break;
            default:
                if (text.startsWith("/")) {
                    responseText = "Unknown command. Type /help to see available commands.";
                } else {
                    responseText = "You said: \"" + text + "\"\nI'm a simple echo bot! Try /help for commands.";
                }
        }
        
        sendMessage(chatId, responseText);
    }
    
    private void sendMessage(long chatId, String text) {
        try {
            URL url = new URL(TELEGRAM_API_URL + "sendMessage");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            // Create message object using Gson
            TelegramMessage telegramMessage = new TelegramMessage(chatId, text);
            String jsonPayload = gson.toJson(telegramMessage);
            
            // Send the request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            // Read response (optional, for debugging)
            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                System.err.println("Failed to send message. Response code: " + responseCode);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Optional: Health check endpoint
        response.setContentType("text/plain");
        response.getWriter().write("Telegram Bot Webhook is running!");
    }
    
    // Inner class for Telegram message structure
    private static class TelegramMessage {
        private long chat_id;
        private String text;
        
        public TelegramMessage(long chat_id, String text) {
            this.chat_id = chat_id;
            this.text = text;
        }
        
        // Getters (required for Gson serialization)
        public long getChat_id() { return chat_id; }
        public String getText() { return text; }
    }
}
