import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Replacement, written in 2026, for the GeocodeResponse helper class that
 * CS302 provided in 2016. It reads the JSON text returned by Geocoding.find.
 */
public class GeocodeResponse {

	private static final Pattern LAT = Pattern.compile("\"lat\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern LON = Pattern.compile("\"lon\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern NAME =
			Pattern.compile("\"display_name\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

	/**
	 * Reads the first match from the lookup service's JSON text.
	 *
	 * @param json The JSON text from Geocoding.find, or null if the lookup failed.
	 * @return The address and coordinates found; if nothing was found, the
	 *         address reads "(address not found)" and both coordinates are 0.
	 */
	public static GResponse parse(String json) {
		if (json != null) {
			Matcher lat = LAT.matcher(json);
			Matcher lon = LON.matcher(json);
			Matcher name = NAME.matcher(json);
			if (lat.find() && lon.find() && name.find()) {
				String address = name.group(1).replace("\\\"", "\"").replace("\\/", "/")
						.replace("\\\\", "\\");
				return new GResponse(address, Double.parseDouble(lat.group(1)),
						Double.parseDouble(lon.group(1)));
			}
		}
		System.out.println("Address not found.");
		return new GResponse("(address not found)", 0.0, 0.0);
	}
}
