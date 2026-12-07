import java.util.ArrayList;

/**
 * This class is responsible for storing Places in an ArrayList.
 * 
 * Bugs: none known
 * 
 * @author Vincent Ruzicka
 * @author Nicholas Spiroff
 *
 */
public class PlaceList {

	//create a new ArrayList of places
	private ArrayList<Place> places = new ArrayList<Place>();

	/**
	 * This method adds Places to the array list of Places
	 * 
	 * @param p the Place to add to the list
	 */
	public void addPlace(Place p) {
		//uses ArrayList method add
		places.add(p);
	}

	/**
	 * This method removes Places from the array list of Places
	 * 
	 * @param placeNum the number of the place to remove
	 */
	public void removePlace(int placeNum) {
		//uses the ArrayList method remove
		places.remove(placeNum - 1);
	}

	/**
	 * This method gets the place at a specific position in the ArrayList
	 * 
	 * @param placeNum the number of the place to get
	 * @return the place at the specified position in the ArrayList
	 */
	public Place getPlace(int placeNum) {
		//calls the get method of the ArrayList class
		return places.get(placeNum - 1);
	}

	/**
	 * This method determines if a new Place already exists in the ArrayList of
	 * places.
	 * 
	 * @param p the place to check if it exists or not
	 * @return A boolean value: true is returned if the equals method of the 
	 * place class returns true, and false is returned if otherwise.
	 */
	public boolean placeAlreadyExists(Place p) {
		for (Place currentPlace : places) {
			//calls equals method of Place class
			if (p.equals( currentPlace)) {
				return true;
			}
		}
		//if not true: return false
		return false;
	}

	/**
	 * This method determines the number of places in the ArrayList of places
	 * by calling the size method of the ArrayList class
	 * 
	 * @return the integer number of places in the places ArrayList
	 */
	public int getNumberOfPlaces() {
		return places.size();
	}

	/**
	 * ??
	 */
	public void sort() {
		places.sort(null);
	}
}