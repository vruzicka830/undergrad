import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * This class is responsible for creating Places along with the static and
 * instantiable methods for Places. It implements the Comparable interface so that
 * Places can be sorted by their distance from the current place.
 *
 * <p>Bugs: none known
 *
 * @author Vincent Ruzicka
 * @author Nicholas Spiroff
 */
public class Place implements Comparable<Place> {

	//each place has the same current place
	public static Place currentPlace;

	private String name, address;
	private double latitude, longitude;

	/**
	 * This is the constructor method for the Place class. Each time a new
	 * Place is created, the constructor initializes the instance fields of 
	 * the Place class according to what is contained by the parameters of
	 * the new Place.
	 * 
	 * @param name The name of the place
	 * @param address The address of the place
	 * @param lat The latitude of the place
	 * @param lon The longitude of the place
	 */
	public Place(String name, String address, double lat, double lon) {
		//initialize instance fields
		this.name = name;
		this.address = address;
		latitude = lat;
		longitude = lon;
	}

	/**
	 * This method determines if a Place is the same as another Place by using
	 * the equals method of the String class to see if the address and name of
	 * the Places are equal.
	 * 
	 * @param p A place to compare this place to
	 * @return A boolean value: true if the places are the same, false if they
	 * are not.
	 */
	public boolean equals(Place p) {
		//uses String class equals method to compare Strings of Places
		if (p.getName().equals(this.name)
				&& p.getAddress().equals(this.address)) {
			return true;
		} else {
			//if the Strings are not equal
			return false;
		}
	}
	/**
	 * This method creates a URL for a place with a specific format. 
	 * The beginning of each URL created is the same, then the rest is 
	 * dependent on certain characteristics of each Place.
	 * 
	 * @return The URL is returned in a String reference
	 */
	public String getURL() {
		//beginning of every URL is the same
		String url = "https://www.google.com/maps/place/";

		//initialize encodedAddress
		String encodedAddress = null;
		try {
			//utilize URLEncoder class for address portion of URL
			encodedAddress = URLEncoder.encode(address, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			//if UnsupportedEncodingException occurs
			e.printStackTrace();
		}
		//add on Place specific parts to the URL
		url += encodedAddress + "/@" + latitude + "," + longitude + ",17z/";

		return url;
	}

	/**
	 * This method calculates the distance between this Place and currentPlace.
	 * It utilizes the Geocoding class's distance method.
	 * 
	 * @return A double that is the distance between the two places.
	 */
	public double getDistance() {
		//define variable to  hold distance between the two places
		double dist;

		//initialize variables for latitude and longitude for currentPlace
		double latitude1 = currentPlace.getLatitude();
		double longitude1 = currentPlace.getLongitude();

		//initialize variables for latitude and longitude for this Place
		double latitude2 = this.getLatitude();
		double longitude2 = this.getLongitude();

		//calculate the distance using Geocoding method, distance
		dist = Geocoding.distance(latitude1, longitude1, latitude2, longitude2);
		return dist;
	}

	/**
	 * This method overrides the toString method of the Object class.
	 * 
	 * @return A String in a specific format containing the name, address,
	 * latitude, and longitude for this Place
	 */
	public String toString() {
		return name + ";" + address + ";" + latitude + ";" + longitude;
	}

	/**
	 * This is a mutator method that is used to set the name of this place.
	 * 
	 * @param name The name of this Place.
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * This is a mutator method that is used to set the address of this place.
	 * 
	 * @param address The address of this Place
	 */
	public void setAddress(String address) {
		this.address = address;
	}

	/**
	 * This is a mutator method that sets the latitude of this Place
	 * 
	 * @param latitude The latitude of this Place
	 */
	public void setLatitude(double latitude) {
		this.latitude = latitude;
	}

	/**
	 * This is a mutator method that sets the longitude of this Place.
	 * 
	 * @param longitude The longitude of this Place
	 */
	public void setLongitude(double longitude) {
		this.longitude = longitude;
	}

	/**
	 * This is an accessor method for the name of a this Place
	 * 
	 * @return the name of this Place
	 */
	public String getName() {
		return name;
	}

	/**
	 * This is an accessor method for the address of this Place
	 * 
	 * @return the address of this Place
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * This is an accessor method for the latitude of this Place
	 * 
	 * @return the latitude of this Place
	 */
	public double getLatitude() {
		return latitude;
	}

	/**
	 * This is an accessor method for the longitude of this Place
	 * 
	 * @return the longitude of this Place
	 */
	public double getLongitude() {
		return longitude;
	}

	/**
	 * This method is specified by the compareTo method in the Comparable 
	 * interface. It compares this Place with the parameter for ordering.
	 * If there is no current place, the places are ordered alphabetically.
	 * If there is a current place, the places are ordered according to
	 * distance from currentPlace.
	 * 
	 * @param p The place to compare this Place to
	 * @return return -1, 0 , or 1 depending on if the the specified place is 
	 * greater than, equal to, or less than this place. 
	 */
	public int compareTo(Place p) {
		if (currentPlace == null) {
			//higher in alphabet is +1, same is 0, lower in alphabet is -1
			return -1 * (p.getName().compareToIgnoreCase( this.getName()));
		}
		else {
			//further away is -1
			if ( p.getDistance() > this.getDistance()) {
				return -1;
			}
			//closer is +1
			else if ( p.getDistance() < this.getDistance()) {
				return 1;
			}
			//same distance is 0
			else {
				return 0;
			}
		}
	}
}
