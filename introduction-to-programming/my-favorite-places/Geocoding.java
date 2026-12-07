import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Replacement, written in 2026, for the Geocoding helper class that CS302
 * provided in 2016 and that did not survive. It keeps the same method names.
 *
 * The original looked addresses up with Google's geocoding service, which now
 * requires a paid account key. This version uses OpenStreetMap's free
 * Nominatim service instead, which asks for no more than one lookup per second.
 */
public class Geocoding {

	private static final String SEARCH_URL =
			"https://nominatim.openstreetmap.org/search?format=json&limit=1&q=";
	private static final double EARTH_RADIUS_MILES = 3958.8;

	/**
	 * Looks up an address and returns the service's answer as JSON text.
	 *
	 * @param address The address to look up.
	 * @return The JSON text describing the best match.
	 * @throws IOException If the service cannot be reached.
	 */
	public static String find(String address) throws IOException {
		URL url = URI.create(SEARCH_URL
				+ URLEncoder.encode(address, StandardCharsets.UTF_8)).toURL();
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestProperty("User-Agent", "MyFavoritePlaces-coursework/1.0");
		connection.setConnectTimeout(15000);
		connection.setReadTimeout(15000);
		try (InputStream in = connection.getInputStream()) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		} finally {
			connection.disconnect();
		}
	}

	/**
	 * Returns the distance in miles between two points on the earth's surface,
	 * measured along the surface (the haversine formula).
	 */
	public static double distance(double latitude1, double longitude1,
			double latitude2, double longitude2) {
		double dLat = Math.toRadians(latitude2 - latitude1);
		double dLon = Math.toRadians(longitude2 - longitude1);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
				+ Math.cos(Math.toRadians(latitude1)) * Math.cos(Math.toRadians(latitude2))
				* Math.sin(dLon / 2) * Math.sin(dLon / 2);
		return 2 * EARTH_RADIUS_MILES * Math.asin(Math.sqrt(a));
	}

	/**
	 * Opens a web address in the default browser.
	 *
	 * @param url The web address to open.
	 */
	public static void openBrowser(String url) throws IOException, URISyntaxException {
		if (Desktop.isDesktopSupported()
				&& Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
			Desktop.getDesktop().browse(new URI(url));
		} else {
			new ProcessBuilder("xdg-open", url).start();
		}
	}
}
