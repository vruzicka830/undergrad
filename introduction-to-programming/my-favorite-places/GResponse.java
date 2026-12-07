/**
 * Replacement, written in 2026, for the GResponse helper class that CS302
 * provided in 2016. It holds the result of looking up one address.
 */
public class GResponse {

	private final String formattedAddress;
	private final double latitude;
	private final double longitude;

	public GResponse(String formattedAddress, double latitude, double longitude) {
		this.formattedAddress = formattedAddress;
		this.latitude = latitude;
		this.longitude = longitude;
	}

	/** @return The full address as the lookup service writes it. */
	public String getFormattedAddress() {
		return formattedAddress;
	}

	/** @return The latitude in degrees. */
	public double getLatitude() {
		return latitude;
	}

	/** @return The longitude in degrees. */
	public double getLongitude() {
		return longitude;
	}
}
