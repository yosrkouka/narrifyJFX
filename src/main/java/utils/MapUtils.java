package utils;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MapUtils {
    
    /**
     * Opens the default browser with OpenStreetMap showing the location
     * @param location The location to show on the map
     */
    public static void openLocationInMap(String location) {
        try {
            String encodedLocation = URLEncoder.encode(location, StandardCharsets.UTF_8.toString());
            String url = "https://www.openstreetmap.org/search?query=" + encodedLocation;
            
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (IOException | URISyntaxException e) {
            e.printStackTrace();
            // You might want to show an alert to the user here
        }
    }
} 