///////////////////////////////////////////////////////////////////////////////
//
// Title:     My Favorite Places
// Files:     MyFavoritePlaces.java, Place.java, PlaceList.java
// Course:    CS302 (Introduction to Programming), Spring 2016,
//            University of Wisconsin-Madison
//
// Authors:   Vincent Ruzicka and Nicholas Spiroff (pair programming)
// Note:      Geocoding.java, GeocodeResponse.java and GResponse.java replace
//            helper classes the course staff provided; they were rewritten
//            in 2026 because the originals no longer work.
//
///////////////////////////////////////////////////////////////////////////////

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URISyntaxException;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * This is the main class of the My Favorite Places program. It contains the
 * main method. This class is responsible for carrying out the functionality
 * of the program.
 *
 * Bugs: None known
 *
 * @author Vincent Ruzicka
 * @author Nicholas Spiroff
 */
public class MyFavoritePlaces {

	private static Scanner in = new Scanner(System.in);
	private static String userInput;
	private static boolean quit = false;
	private static PlaceList placeList = new PlaceList();

	/**
	 * This is the main method of the MyFavoritePlaces class.
	 * It is responsible for the functionality of the program, consolidating
	 * methods from other classes so that they may be implemented and places
	 * can be stored, looked up and shown on a map.
	 * 
	 * @param args A string array of bash arguments for the main method
	 */
	public static void main(String[] args) {
		do {
			//print menu to console
			System.out.print("My Favorite Places 2016"
					+ "\n--------------------------\n");

			//when no places stored
			if (placeList.getNumberOfPlaces() == 0) {
				System.out.print("No places loaded." 
						+ "\n--------------------------"
						+ "\nA)dd R)ead Q)uit : ");

				//wait for input to console
				//userInput is a String reference to data read in from
				//Scanner reference in
				userInput = in.nextLine().toLowerCase();

				if (userInput.equals("a")) {
					functionAdd();
				} 
				else if (userInput.equals("r")) {
					functionRead();
				} 
				else if (userInput.equals("q")) {
					functionQuit();
				}
				else {
					System.out.println();
				}
			} 
			else if (placeList.getNumberOfPlaces() > 0) {
				placeList.sort();
				
				//when there are places in the placeList, print this menu
				//to console
				System.out.print( listOfPlaces()
						+ "\n--------------------------"
						+ "\nA)dd S)how E)dit D)elete C)urrent "
						+ "R)ead W)rite Q)uit : ");

				//wait for input to console
				//userInput is a String reference to data read in from
				//Scanner reference in
				userInput = in.nextLine().toLowerCase();

				if (userInput.equals("a")) {
					functionAdd();
				} 
				else if (userInput.equals("s")) {
					functionShow();
				} 
				else if (userInput.equals("e")) {
					functionEdit();
				}
				else if (userInput.equals("d")) {
					functionDelete();
				}
				else if (userInput.equals("c")) {
					functionCurrent();
				}
				else if (userInput.equals("r")) {
					functionRead();
				}
				else if (userInput.equals("w")) {
					functionWrite();
				}
				else if (userInput.equals("q")) {
					functionQuit();
				}
				else {
					System.out.println();
				}
			}
		} while (!quit);

		//close Scanner reference to prevent resource leak
		in.close();
	}

	/**
	 * This method creates a file containing the places from placeList.
	 * It utilizes java.io.Printwriter along with java.io.File.
	 * It catches a FileNotFoundException in the event a file cannot be
	 * read. 
	 */
	private static void functionWrite() {
		
		//when user input is w 
		System.out.println("Current Files:");
		listCurrentPlaceFiles();

		System.out.print("Enter filename: ");
		//wait for user input
		//fileName contains reference to user input in Scanner reference in
		String fileName = in.nextLine();

		//placeFile is a reference to a File call fileName
		File placeFile = new File(fileName);
		try {
			//out: PrintWriter reference to write placeList to placeFile
			PrintWriter out = new PrintWriter(placeFile);
			for (int i = 1; i <= placeList.getNumberOfPlaces(); i++) {
				out.println( placeList.getPlace(i).toString() );
			}
			//close PrintWriter reference to prevent resource leak
			out.close(); //if a FileNotFoundException occurs
		} catch(FileNotFoundException e) {
			System.out.println("Could not write to file: " 
					+ placeFile.getName());			
		}
		System.out.println();
	}

	/**
	 * This method puts the reference to a place of the user's choosing into 
	 * the static currentPlace field of the Place class.
	 * It catches an InputMismatchException if the input is not an integer.
	 */
	private static void functionCurrent() {
		System.out.print("Enter number of place to be Current place: ");
		//initialize placeNum with sentinel value
		int placeNum = 0;
		try {
			placeNum = in.nextInt();
			in.nextLine();
		}
		//if InputMismatchException occurs, put input into a String so that it
		//can be printed to the console with a message
		catch (InputMismatchException e) {
			String entry = in.nextLine();
			System.out.println("Invalid value: " + entry + "\n");
			return;
		}

		//set current place to desired place in placeList
		Place.currentPlace = placeList.getPlace(placeNum);

		System.out.print( placeList.getPlace(placeNum).getName() 
				+ " set as Current place.");

		System.out.print("\nPress Enter to continue.");
		in.nextLine();
		System.out.println();
	}

	/**
	 * This method deletes a place from placeList according to the number of 
	 * the place. It catches an InputMismatchException.
	 */
	private static void functionDelete() {
		System.out.print("Enter number of place to Delete: ");
		//initialize placeNum with sentinel value
		int placeNum = 0;
		try {
			placeNum = in.nextInt();
			in.nextLine();
		}
		//if InputMismatchException occurs, put input into a String so that it
		//can be printed to the console with a message
		catch (InputMismatchException e) {
			String entry = in.nextLine();
			System.out.println("Invalid value: " + entry + "\n");
			return;
		}

		//delete place from PlaceList
		System.out.print( placeList.getPlace(placeNum).getName() 
				+ " deleted.");
		placeList.removePlace(placeNum);

		System.out.print("\nPress Enter to continue.");
		in.nextLine();
		System.out.println();
	}

	/**
	 * This method is called when the user wants to edit a place in placeList.
	 * Catches an InputMismatchException. It allows the user to re-set 
	 * latitude, longitude, address, etc for a place by calling mutator methods.
	 */
	private static void functionEdit() {
		System.out.print("Enter number of place to Edit: ");
		//initialize placeNum with sentinel value
		int placeNum = 0;
		try {
			placeNum = in.nextInt();
			in.nextLine();
		}
		//if InputMismatchException occurs, put input into a String so that it
		//can be printed to the console with a message
		catch (InputMismatchException e) {
			String entry = in.nextLine();
			System.out.println("Invalid value: " + entry + "\n");
			return;
		}

		//store reference to place user wants to edit in p
		Place p = placeList.getPlace(placeNum);

		//edit name of p
		System.out.print("Current name: " + p.getName() 
		+ "\nEnter a new name: ");
		p.setName( in.nextLine());

		//edit address of p, make a new GResponse new address as parameter
		System.out.print("Current address: " + p.getAddress()
		+ "\nEnter a new address: ");
		String newAddress = in.nextLine();
		GResponse gResponse = getGResponse(newAddress);

		//set address, latitude, longitude using GResponse methods
		p.setAddress( gResponse.getFormattedAddress());
		p.setLatitude( gResponse.getLatitude());
		p.setLongitude( gResponse.getLongitude());

		System.out.println();
	}

	/**
	 * This method shows the data associated with the place the user chooses,
	 * and also opens a browser at the URL associated with the place. This 
	 * method catches IOException, URISyntaxException, and
	 * InputMismatchException.
	 */
	private static void functionShow() {
		System.out.print("Enter number of place to Show: ");
		//initialize placeNum with sentinel value
		int placeNum = 0;
		try {
			placeNum = in.nextInt();
			in.nextLine();
		}
		//if InputMismatchException occurs, put input into a String so that it
		//can be printed to the console with a message
		catch (InputMismatchException e) {
			String entry = in.nextLine();
			System.out.println("Invalid value: " + entry + "\n");
			return;
		}
		
		//print all fields of the place
		Place p = placeList.getPlace(placeNum);
		System.out.print(p.getName() + "\n" + p.getAddress() + "\n"
				+ p.getLatitude() + "," + p.getLongitude() + "\n" +
				p.getURL() + "\nPress Enter to continue.");

		try {
			Geocoding.openBrowser( p.getURL()); //if IOException or
												//URISyntaxException occurs
		} catch (IOException | URISyntaxException e) {
			e.printStackTrace();
		}

		in.nextLine();
		System.out.println();
	}

	/**
	 * This method adds a Place to placeList, asking the user for the data
	 * to be stored in each field of the Place object including name and 
	 * address.
	 */
	private static void functionAdd() {
		System.out.print("Enter the name: ");
		//put the name of the place entered by the user contained in Scanner in
		//into a String reference.
		String name = in.nextLine();
		System.out.print("Enter the address: ");
		//put the address of the place entered by the user contained in Scanner
		// in into a String reference.
		String address = in.nextLine();
		System.out.println();

		//access the GResponse using the address, store in
		//gResponse reference variable.
		GResponse gResponse = getGResponse(address);

		//redefine the address using GResponse method, define lat and lon
		//according to GResponse
		address = gResponse.getFormattedAddress();
		double lat = gResponse.getLatitude();
		double lon = gResponse.getLongitude();

		//create a new place with specified data
		Place p = new Place(name, address, lat, lon);
		placeList.addPlace(p);
	}

	/**
	 * This method reads a file that is formatted in a specified way and 
	 * creates Places according to the contents of that file.
	 *  A FileNotFoundException occurs if the file cannot be read. This method
	 *  will not work if file is not in a specific format.
	 */
	private static void functionRead() {
		//show available files to read
		System.out.println("Available Files:");
		listCurrentPlaceFiles();

		System.out.print("Enter filename: ");
		//user enters a file name that is stored in a String reference
		String fileName = in.nextLine();
		//a new file is created with the String fileName as the file name
		File f = new File(fileName);

		try{
			//create new Scanner that reads files
			Scanner sc = new Scanner(f);
			//initialize fileString variable
			String fileString = "";

			do{
				//continuously add the contents of the file into fileString
				//variable line by line, adding a ';' after each line
				fileString += sc.nextLine() + ";";
			} while(sc.hasNextLine());

			//put the contents of fileSting into an array, and separate 
			//fileString into different elements of the array after each ';'
			String[] fileStringArray = fileString.split(";");

			//initialize fields of the Place based on the contents of the 
			//String array.
			for (int i = 0; i < fileStringArray.length; i += 4) {
				Place p = new Place(fileStringArray[i], fileStringArray[i+1], 
						Double.valueOf(fileStringArray[i+2]), 
						Double.valueOf(fileStringArray[i+3]));

				//if the place read from the file already exists
				if (placeList.placeAlreadyExists(p)) {
					System.out.println("Place " + p.getName() 
					+ " already in list.");
				}
				//otherwise add the Place to the placeList
				else {
					placeList.addPlace(p);
				}
			}
			//sc no longer reads input
			sc.close();
			System.out.println();
		}
		//if FileNotFoundException occurs
		catch(FileNotFoundException e){
			System.out.print("Unable to read from file: " + f.getName());
			System.out.println();
		}
	}

	/**
	 * This method terminates the program, setting the static boolean variable,
	 * quit to true. When quit = true, this causes the main method to stop 
	 * looping, terminating the program.
	 */
	private static void functionQuit() {
		//print goodbye message
		System.out.println("Thank you for using My Favorite Places 2016!");
		//change value of quit
		quit = true;
	}

	/**
	 * ???
	 */
	private static void listCurrentPlaceFiles() {
		File projDir = new File(".");
		String[] currentFiles = projDir.list();

		for ( int i = 0; i < currentFiles.length; i++) {
			if( currentFiles[i].contains(".mfp")) {
				System.out.println("\t" + currentFiles[i]);
			}
		}
		System.out.println();
	}

	/**
	 * This method puts the places in placeList into a String that is printed
	 * to the console.?
	 * 
	 * @return A String with the numbered places
	 */
	private static String listOfPlaces() {
		//initialize variable list
		String list = "";

		//If no currentPlace is set, just number the places
		if (Place.currentPlace == null) {
			for (int i = 1; i <= placeList.getNumberOfPlaces(); i++) {
				if (i == 1) {
					list += i + ") " + placeList.getPlace(i).getName();
				}
				else {
					list += "\n" + i + ") " + placeList.getPlace(i).getName();
				}
			}
		}
		//If a currentPlace is set, number the places and add the distance
		//from currentPlace to the String as well
		else {
			list += "distance from " + Place.currentPlace.getName();

			for (int i = 1; i <= placeList.getNumberOfPlaces(); i++) {
				//the distance from currentPlace
				String distance = 
						String.format("%.2f", placeList.getPlace(i).getDistance());	

				list += "\n" + i + ") " + placeList.getPlace(i).getName() 
						+ " (" + distance + " miles)";
			}
		}
		return list;
	}

	/**
	 * ??
	 * @param address A String containing the address of a Place
	 * @return A GResponse containing the 
	 */
	private static GResponse getGResponse( String address) {
		//initialize String
		String jsonResponse = null;
		try {
			jsonResponse = Geocoding.find(address);
		} catch (IOException e) {
			System.out.println("error");
		}

		GResponse gResponse = GeocodeResponse.parse( jsonResponse);
		return gResponse;
	}
}
